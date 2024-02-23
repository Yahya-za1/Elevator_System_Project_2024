import java.time.LocalTime;

/**
 * The inputted events are stored as Event
 */
public class Event {

    LocalTime time;
    int requestFloor;
    int destinationFloor;

    public Event(LocalTime time, int requestFloor, int destinationFloor){
        this.time = time;
        this.requestFloor = requestFloor;
        this.destinationFloor = destinationFloor;
    }

    public String toString(){
        return "Time: " + this.time.toString() + ", Request Floor: " + this.requestFloor + ", Destination Floor: " + destinationFloor;
    }


}
