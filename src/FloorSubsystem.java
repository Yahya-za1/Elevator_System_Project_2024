import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalTime;

/**
 * FloorSubsystem is the class for the floor subsystem thread
 * It is responsible for reading the input
 */
public class FloorSubsystem implements Runnable {
    private SchedulerSubsystem scheduler;

    public List<Event> events = new ArrayList<Event>(10);

    public FloorSubsystem(SchedulerSubsystem scheduler, String path) {

        this.scheduler = scheduler;
        String filePath = path;
        File file = new File(filePath);

        ArrayList<String> lines = new ArrayList<>();

        // Read the events from the input file
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine() && events.size()<10) {
                String line = scanner.nextLine();
                Event newEv = parseEvent(line);
                events.add(newEv);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

    }

    /**
     * Parse a string representing an event and store it in floorEvents
     */
    private Event parseEvent(String eventString) {
        String[] components = eventString.split(" ");

        LocalTime time = LocalTime.parse(components[0]);
        int requestFloor = Integer.parseInt(components[1]);
        String direction = components[2];
        int destinationFloor = Integer.parseInt(components[3]);

        // Add the event to the floorEvents for the request floor
        return new Event(time, requestFloor, destinationFloor);
    }

    /**
     * Return the next event and remove it from the queue
     *
     * @return event
     */
    public Event getEvent(){
       if(!events.isEmpty()){
           return events.remove(0);
       }
       else{
           return null;
       }

    }


    @Override
    public void run() {

        Event ev = getEvent();

        while (ev!=null) {
            scheduler.sendFloorRequest(ev);

            int response = scheduler.receiveFloorResponse();
            // Simulate displaying response or processing
            System.out.println("Floor Received response from scheduler: elevator arrived at floor " + response);

            try {
                Thread.sleep(1000); // Simulate time passing
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            ev = getEvent();
        }
        System.out.println("Finished all events from floor");
    }
}
