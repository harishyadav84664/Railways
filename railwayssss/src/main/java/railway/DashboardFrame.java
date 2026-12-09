package railway;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DashboardFrame extends JFrame {
	private final User user;
	private final RailwayService service=new RailwayService();
	private final DefaultTableModel trains=new DefaultTableModel(new String[]{"Train No","Train Name","Source","Destination","Total Seats","Available","Fare"},0){
		public boolean isCellEditable(int r,int c){return false;}};
		private final DefaultTableModel bookings=new DefaultTableModel(new String[]{"PNR","Username","Passenger","Train No","Seats","Total Fare","Status","Booked At"},0){
			public boolean isCellEditable(int r,int c){return false;}};
			private final JTable trainTable=new JTable(trains),bookingTable=new JTable(bookings);
			private final JTextField search=new JTextField(18);

			public DashboardFrame(User user){
				this.user=user;setTitle("Railway Reservation System - "+user.getRole());setDefaultCloseOperation(EXIT_ON_CLOSE);
				setSize(1050,640);setLocationRelativeTo(null);
				JPanel root=new JPanel(new BorderLayout(10,10));root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
				JLabel title=new JLabel("Railway Reservation System     |     "+user.getUsername()+" ("+user.getRole()+")");
				title.setFont(new Font("SansSerif",Font.BOLD,20));title.setForeground(new Color(25,65,110));root.add(title,BorderLayout.NORTH);
				JTabbedPane tabs=new JTabbedPane();tabs.addTab("Trains",trainPanel());tabs.addTab(user.isAdmin()?"All Bookings":"My Bookings",bookingPanel());
				if(user.isAdmin())tabs.addTab("Reports",reportPanel());root.add(tabs,BorderLayout.CENTER);
				JButton logout=new JButton("Logout");logout.addActionListener(e->{dispose();new LoginFrame().setVisible(true);});
				JPanel bottom=new JPanel(new BorderLayout());bottom.add(new JLabel("Signed in as "+user.getUsername()),BorderLayout.WEST);bottom.add(logout,BorderLayout.EAST);
				root.add(bottom,BorderLayout.SOUTH);setContentPane(root);refreshTrains();refreshBookings();
			}

			private JPanel trainPanel(){
				JPanel p=new JPanel(new BorderLayout(8,8));JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
				top.add(new JLabel("Search"));top.add(search);JButton find=new JButton("Search"),all=new JButton("Show All");
				find.addActionListener(e->refreshTrains());all.addActionListener(e->{search.setText("");refreshTrains();});top.add(find);top.add(all);p.add(top,BorderLayout.NORTH);
				p.add(new JScrollPane(trainTable),BorderLayout.CENTER);JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
				if(user.isAdmin()){JButton add=new JButton("Add Train"),del=new JButton("Delete Selected Train");add.addActionListener(e->addTrain());del.addActionListener(e->deleteTrain());actions.add(add);actions.add(del);}
				else{JButton book=new JButton("Book Ticket"),cancel=new JButton("Cancel by PNR");book.addActionListener(e->book());cancel.addActionListener(e->cancelByInput());actions.add(book);actions.add(cancel);}
				p.add(actions,BorderLayout.SOUTH);return p;
			}

			private JPanel bookingPanel(){
				JPanel p=new JPanel(new BorderLayout(8,8));p.add(new JScrollPane(bookingTable),BorderLayout.CENTER);
				JPanel a=new JPanel();JButton refresh=new JButton("Refresh");refresh.addActionListener(e->refreshBookings());a.add(refresh);
				if(user.isAdmin()){JButton cancel=new JButton("Cancel Selected");cancel.addActionListener(e->{int row=bookingTable.getSelectedRow();if(row<0){msg("Select a booking.");return;}cancelBooking(((Number)bookings.getValueAt(row,0)).longValue());});a.add(cancel);}
				p.add(a,BorderLayout.SOUTH);return p;
			}

			private JPanel reportPanel(){
				JPanel p=new JPanel(new BorderLayout());JTextArea area=new JTextArea();area.setEditable(false);area.setFont(new Font("Monospaced",Font.PLAIN,17));
				JButton generate=new JButton("Generate Report");generate.addActionListener(e->{try{int[] a=service.reportCounts();area.setText(
						"RAILWAY RESERVATION REPORT\\n----------------------------\\nRegistered users : "+a[0]+"\\nTotal trains     : "+a[1]+
						"\\nTotal bookings   : "+a[2]+"\\nActive bookings  : "+a[3]+"\\nCancelled        : "+(a[2]-a[3]));}catch(Exception ex){error(ex);}});
				p.add(generate,BorderLayout.NORTH);p.add(new JScrollPane(area),BorderLayout.CENTER);return p;
			}

			private void refreshTrains(){try{trains.setRowCount(0);List<Train> list=service.getTrains(search.getText());
			for(Train t:list)trains.addRow(new Object[]{t.getTrainNumber(),t.getTrainName(),t.getSource(),t.getDestination(),t.getTotalSeats(),t.getAvailableSeats(),t.getFare()});
			}catch(Exception e){error(e);}}

			private void refreshBookings(){try{bookings.setRowCount(0);for(Booking b:service.getBookings(user.getUsername(),user.isAdmin()))
				bookings.addRow(new Object[]{b.getPnr(),b.getUsername(),b.getPassengerName(),b.getTrainNumber(),b.getSeats(),b.getTotalFare(),b.getStatus(),b.getBookedAt()});
			}catch(Exception e){error(e);}}

			private void addTrain(){
				JTextField no=new JTextField(),name=new JTextField(),from=new JTextField(),to=new JTextField(),seats=new JTextField(),fare=new JTextField();
				Object[] form={"Train number",no,"Train name",name,"Source",from,"Destination",to,"Total seats",seats,"Fare",fare};
				if(JOptionPane.showConfirmDialog(this,form,"Add Train",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
				try{int n=Integer.parseInt(no.getText().trim()),s=Integer.parseInt(seats.getText().trim());double f=Double.parseDouble(fare.getText().trim());
				service.addTrain(new Train(n,name.getText().trim(),from.getText().trim(),to.getText().trim(),s,s,f));msg("Train added.");refreshTrains();
				}catch(Exception e){error(e);}
			}

			private void deleteTrain(){int row=trainTable.getSelectedRow();if(row<0){msg("Select a train.");return;}
			int no=((Number)trains.getValueAt(row,0)).intValue();if(JOptionPane.showConfirmDialog(this,"Delete train "+no+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
				try{service.deleteTrain(no);msg("Train deleted.");refreshTrains();}catch(Exception e){error(e);}
			}

			private void book(){int row=trainTable.getSelectedRow();if(row<0){msg("Select a train first.");return;}
			int no=((Number)trains.getValueAt(row,0)).intValue();JTextField passenger=new JTextField(),seats=new JTextField("1");
			Object[] form={"Passenger name",passenger,"Number of seats",seats};
			if(JOptionPane.showConfirmDialog(this,form,"Book Ticket",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
			try{long pnr=service.bookTicket(user.getUsername(),passenger.getText(),no,Integer.parseInt(seats.getText().trim()));
			msg("Ticket confirmed! PNR: "+pnr);refreshTrains();refreshBookings();}catch(Exception e){error(e);}
			}

			private void cancelByInput(){String v=JOptionPane.showInputDialog(this,"Enter PNR");if(v==null)return;
			try{cancelBooking(Long.parseLong(v.trim()));}catch(Exception e){error(e);}
			}

			private void cancelBooking(long pnr){if(JOptionPane.showConfirmDialog(this,"Cancel PNR "+pnr+"?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
			try{service.cancelBooking(pnr,user.getUsername(),user.isAdmin());msg("Booking cancelled and seats restored.");refreshTrains();refreshBookings();}
			catch(Exception e){error(e);}
			}
			private void msg(String s){JOptionPane.showMessageDialog(this,s);}
			private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Operation failed",JOptionPane.ERROR_MESSAGE);}
}
