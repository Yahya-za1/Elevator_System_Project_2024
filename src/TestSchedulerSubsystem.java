import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

public class TestSchedulerSubsystem {
    private TestUdpServer udpServer;

    @BeforeEach
    public void setUp() throws Exception {
        udpServer = new TestUdpServer(5000); 
        udpServer.start();
    }

    @AfterEach
    public void tearDown() throws Exception {
        udpServer.terminate();
    }

    @Test
    public void testSchedulerInitialState() {
        // Create a SchedulerSubsystem instance
        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
        // Check initial state
        assertEquals(SchedulerSubsystem.SchedulerState.IDLE, scheduler.getSchedulerState());
    }

    @Test
    public void testSchedulerStateTransition() throws InterruptedException {
        // Create a SchedulerSubsystem instance
        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
        
        // Send a floor request
        Event event = new Event(LocalTime.now(), 1, "UP", 2);
        scheduler.sendFloorRequest(event);

        // Check state after sending a request
        assertEquals(SchedulerSubsystem.SchedulerState.PROCESSING, scheduler.getSchedulerState());

        // This delay is to ensure that the UDP server has enough time to receive the message
        Thread.sleep(1000); // Adjust time based on environment

        // Send and receive the elevator response
        scheduler.sendElevatorResponse(2);
        scheduler.receiveFloorResponse();

         // Check state after receiving the response
        assertEquals(SchedulerSubsystem.SchedulerState.IDLE, scheduler.getSchedulerState());

        // Verify UDP server received the message
        assertFalse(udpServer.messages.isEmpty());
    }
}
