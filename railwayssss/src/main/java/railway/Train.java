package railway;
public class Train {
    private final int trainNumber, totalSeats, availableSeats;
    private final String trainName, source, destination;
    private final double fare;
    public Train(int no, String name, String from, String to, int total, int available, double fare) {
        this.trainNumber=no; this.trainName=name; this.source=from; this.destination=to;
        this.totalSeats=total; this.availableSeats=available; this.fare=fare;
    }
    public int getTrainNumber(){return trainNumber;}
    public int getTotalSeats(){return totalSeats;}
    public int getAvailableSeats(){return availableSeats;}
    public String getTrainName(){return trainName;}
    public String getSource(){return source;}
    public String getDestination(){return destination;}
    public double getFare(){return fare;}
}
