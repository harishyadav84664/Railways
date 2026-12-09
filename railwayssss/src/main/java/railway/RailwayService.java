package railway;

import java.sql.*;
import java.util.*;

public class RailwayService {
    public User login(String username, String password) throws Exception {
        String q="SELECT username,role FROM users WHERE username=? AND password_hash=?";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(q)){
            p.setString(1,username.trim()); p.setString(2,PasswordUtil.hash(password));
            try(ResultSet r=p.executeQuery()){return r.next()?new User(r.getString(1),r.getString(2)):null;}
        }
    }

    public void register(String username,String password) throws Exception {
        if(username==null || username.trim().length()<3 || password==null || password.length()<6)
            throw new IllegalArgumentException("Username must have 3+ characters and password 6+ characters.");
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(
            "INSERT INTO users(username,password_hash,role) VALUES(?,?,'USER')")){
            p.setString(1,username.trim()); p.setString(2,PasswordUtil.hash(password)); p.executeUpdate();
        } catch(SQLIntegrityConstraintViolationException e){throw new IllegalArgumentException("Username already exists.");}
    }

    public List<Train> getTrains(String search) throws Exception {
        List<Train> list=new ArrayList<>();
        String q="SELECT * FROM trains WHERE CAST(train_number AS CHAR) LIKE ? OR train_name LIKE ? OR source LIKE ? OR destination LIKE ? ORDER BY train_number";
        String term="%"+(search==null?"":search.trim())+"%";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(q)){
            for(int i=1;i<=4;i++)p.setString(i,term);
            try(ResultSet r=p.executeQuery()){while(r.next())list.add(new Train(r.getInt("train_number"),r.getString("train_name"),r.getString("source"),r.getString("destination"),r.getInt("total_seats"),r.getInt("available_seats"),r.getDouble("fare")));}
        } return list;
    }

    public void addTrain(Train t) throws Exception {
        if(t.getTrainNumber()<=0 || t.getTrainName().isBlank() || t.getSource().isBlank() || t.getDestination().isBlank() || t.getTotalSeats()<=0 || t.getFare()<=0)
            throw new IllegalArgumentException("Enter valid train details.");
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(
            "INSERT INTO trains VALUES(?,?,?,?,?,?,?)")){
            p.setInt(1,t.getTrainNumber());p.setString(2,t.getTrainName());p.setString(3,t.getSource());p.setString(4,t.getDestination());
            p.setInt(5,t.getTotalSeats());p.setInt(6,t.getTotalSeats());p.setDouble(7,t.getFare());p.executeUpdate();
        } catch(SQLIntegrityConstraintViolationException e){throw new IllegalArgumentException("Train number already exists.");}
    }

    public void deleteTrain(int no) throws Exception {
        try(Connection c=DBConnection.getConnection()){
            try(PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM bookings WHERE train_number=?")){
                p.setInt(1,no);try(ResultSet r=p.executeQuery()){r.next();if(r.getInt(1)>0)throw new IllegalArgumentException("Cannot delete a train with booking history.");}
            }
            try(PreparedStatement p=c.prepareStatement("DELETE FROM trains WHERE train_number=?")){
                p.setInt(1,no);if(p.executeUpdate()==0)throw new IllegalArgumentException("Train not found.");
            }
        }
    }

    public long bookTicket(String username,String passenger,int trainNo,int seats) throws Exception {
        if(passenger==null || passenger.isBlank() || seats<=0)throw new IllegalArgumentException("Enter passenger name and valid seats.");
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                int available; double fare;
                try(PreparedStatement p=c.prepareStatement("SELECT available_seats,fare FROM trains WHERE train_number=? FOR UPDATE")){
                    p.setInt(1,trainNo);try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalArgumentException("Train not found.");available=r.getInt(1);fare=r.getDouble(2);}
                }
                if(available<seats)throw new IllegalArgumentException("Not enough seats available.");
                try(PreparedStatement p=c.prepareStatement("UPDATE trains SET available_seats=available_seats-? WHERE train_number=?")){
                    p.setInt(1,seats);p.setInt(2,trainNo);p.executeUpdate();
                }
                long pnr;
                try(PreparedStatement p=c.prepareStatement("INSERT INTO bookings(username,passenger_name,train_number,seats,total_fare,status) VALUES(?,?,?,?,?,'CONFIRMED')",Statement.RETURN_GENERATED_KEYS)){
                    p.setString(1,username);p.setString(2,passenger.trim());p.setInt(3,trainNo);p.setInt(4,seats);p.setDouble(5,fare*seats);p.executeUpdate();
                    try(ResultSet k=p.getGeneratedKeys()){k.next();pnr=k.getLong(1);}
                }
                c.commit();return pnr;
            }catch(Exception e){c.rollback();throw e;}finally{c.setAutoCommit(true);}
        }
    }

    public void cancelBooking(long pnr,String username,boolean admin) throws Exception {
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                String q="SELECT train_number,seats,status FROM bookings WHERE pnr=?"+(admin?"":" AND username=?")+" FOR UPDATE";
                int train,seats;
                try(PreparedStatement p=c.prepareStatement(q)){p.setLong(1,pnr);if(!admin)p.setString(2,username);
                    try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalArgumentException("Booking not found.");if(!"CONFIRMED".equals(r.getString("status")))throw new IllegalArgumentException("Booking already cancelled.");train=r.getInt(1);seats=r.getInt(2);}}
                try(PreparedStatement p=c.prepareStatement("UPDATE bookings SET status='CANCELLED' WHERE pnr=?")){p.setLong(1,pnr);p.executeUpdate();}
                try(PreparedStatement p=c.prepareStatement("UPDATE trains SET available_seats=available_seats+? WHERE train_number=?")){p.setInt(1,seats);p.setInt(2,train);p.executeUpdate();}
                c.commit();
            }catch(Exception e){c.rollback();throw e;}finally{c.setAutoCommit(true);}
        }
    }

    public List<Booking> getBookings(String username,boolean admin) throws Exception {
        List<Booking> list=new ArrayList<>();
        String q="SELECT * FROM bookings "+(admin?"":"WHERE username=? ")+"ORDER BY booked_at DESC";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(q)){
            if(!admin)p.setString(1,username);
            try(ResultSet r=p.executeQuery()){while(r.next()){Timestamp t=r.getTimestamp("booked_at");
                list.add(new Booking(r.getLong("pnr"),r.getString("username"),r.getString("passenger_name"),r.getInt("train_number"),r.getInt("seats"),r.getDouble("total_fare"),r.getString("status"),t==null?null:t.toLocalDateTime()));}}
        }return list;
    }

    public int[] reportCounts() throws Exception {
        try(Connection c=DBConnection.getConnection();Statement s=c.createStatement()){
            int[] a=new int[4];String[] q={"SELECT COUNT(*) FROM users WHERE role='USER'","SELECT COUNT(*) FROM trains","SELECT COUNT(*) FROM bookings","SELECT COUNT(*) FROM bookings WHERE status='CONFIRMED'"};
            for(int i=0;i<q.length;i++)try(ResultSet r=s.executeQuery(q[i])){r.next();a[i]=r.getInt(1);}return a;
        }
    }
}
