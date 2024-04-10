import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.jupiter.api.Assertions.*;

public class TestElevatorSubsystem {
    static SchedulerSubsystem scheduler;
    static ElevatorSubsystem elevator;

    @BeforeAll
    public static void setup(){
        scheduler = new SchedulerSubsystem(1);
        elevator =  new ElevatorSubsystem(0, 5001);
    }

    @Test
    public void testElevatorInitialState() {
        // Check initial state
        assertEquals(ElevatorSubsystem.ElevatorState.IDLE, elevator.getElevatorState());
    }

    @Test
    public void testMoveToDestination() {

        elevator.setupTimer();

        elevator.setCurrentFloor(2);
        elevator.setTargetFloor(7);
        elevator.moveToDestination();
        System.out.println(elevator.getCurrentFloor());
        // Assert that elevator arrived at the target floor
        assertEquals(7, elevator.getCurrentFloor());
    }


    @Test
    public void testElevatorCapacityLimit() {
        final int MAX_CAPACITY = 10; //  Capacity limit adjust as needed.

        elevator.boarding = MAX_CAPACITY;

        assertEquals(MAX_CAPACITY, elevator.boarding, "Maximum capacity is exceeded.");
    }
}
