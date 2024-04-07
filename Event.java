import java.time.LocalTime;

/**
 * An event represents an elevator arriving at a floor and the passengers boarding/exiting
 */
public class Event {

    int boarding;
    int exiting;
    int total;

    public Event(int boarding, int exiting, int total){
        this.boarding = boarding;
        this.exiting = exiting;
        this.total = total;
    }

    public void boardPassenger() {
        this.boarding++;
        this.total++;
    }

    public void exitPassenger() {
        this.exiting++;
        this.total--;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getBoarding() { return boarding; }
    public int getExiting() { return exiting; }
    public int getTotal() {
        return total;
    }
}
