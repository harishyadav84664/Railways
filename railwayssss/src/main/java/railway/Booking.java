package railway;
import java.time.LocalDateTime;
public class Booking {
    private final long pnr;
    private final String username, passengerName, status;
    private final int trainNumber, seats;
    private final double totalFare;
    private final LocalDateTime bookedAt;
    public Booking(long pnr,String user,String passenger,int train,int seats,double fare,String status,LocalDateTime at) {
        this.pnr=pnr; this.username=user; this.passengerName=passenger; this.trainNumber=train;
        this.seats=seats; this.totalFare=fare; this.status=status; this.bookedAt=at;
    }
    public long getPnr(){return pnr;} public String getUsername(){return username;}
    public String getPassengerName(){return passengerName;} public int getTrainNumber(){return trainNumber;}
    public int getSeats(){return seats;} public double getTotalFare(){return totalFare;}
    public String getStatus(){return status;} public LocalDateTime getBookedAt(){return bookedAt;}
}
