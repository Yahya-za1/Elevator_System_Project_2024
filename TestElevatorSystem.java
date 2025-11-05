import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

import static org.junit.Assert.*;

public class TestElevatorSystem {

    public SchedulerSubsystem scheduler;
    public String testFile ;
    File file;
    FloorSubsystem floor;

    ElevatorSubsystem elevator;
    @Before
    public void setup()
    {
        scheduler = new SchedulerSubsystem();
        floor = new FloorSubsystem(scheduler, "TestInput.txt");
        elevator = new ElevatorSubsystem(scheduler);
        testFile = "TestInput.txt";
        file = new File(testFile);
    }
    @Test
    public void testInput()
    {
       
        Scanner scanner = null;
        try {
            scanner = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        String test = scanner.nextLine();
        assertEquals(test, floor.events.get(0).toString());
        test = scanner.nextLine();
        assertEquals(test, floor.events.get(1).toString());
        test = scanner.nextLine();
        assertEquals(test, floor.events.get(2).toString());
        test = scanner.nextLine();
        assertEquals(test, floor.events.get(3).toString());
        test = scanner.nextLine();
        assertEquals(test, floor.events.get(4).toString());

    };

    @Test
    public void testCommunication()
    {
        new Thread(floor).start();
        new Thread(elevator).start();
        scheduler.start();

        Event e1 = new Event("5:29, Floor 1, Up");


        floor.events.add(e1);

        assertEquals(e1, scheduler.receiveFloorResponse());

        Event response1 = new Event("Elevator processing request: " + e1.toString());

        scheduler.sendElevatorResponse(response1);

         assertEquals(response1, floor.getEvent());

    }
}
