import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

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
                Event newEv = new Event(line);
                events.add(newEv);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }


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

            Event response = scheduler.receiveFloorResponse();
            // Simulate displaying response or processing
            System.out.println("Received response from scheduler: " + response);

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
