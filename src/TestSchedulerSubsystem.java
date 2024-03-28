//import org.junit.jupiter.api.Test;
//import java.time.LocalTime;
//import static org.junit.jupiter.api.Assertions.*;
//
//public class TestSchedulerSubsystem {
//
//    @Test
//    public void testSchedulerInitialState() {
//        // Create a SchedulerSubsystem instance
//        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
//
//        // Check initial state
//        assertEquals(SchedulerSubsystem.SchedulerState.IDLE, scheduler.getSchedulerState());
//    }
//
//    @Test
//    public void testSchedulerStateTransition() {
//        // Create a SchedulerSubsystem instance
//        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
//
//        // Send a floor request
//        Event event = new Event(LocalTime.now(), 1, 2);
//        scheduler.sendFloorRequest(event);
//
//        // Check state after sending a request
//        assertEquals(SchedulerSubsystem.SchedulerState.PROCESSING, scheduler.getSchedulerState());
//
//        // Send and receive the elevator response
//        scheduler.sendElevatorResponse(2);
//        scheduler.receiveFloorResponse();
//
//        // Check state after receiving the response
//        assertEquals(SchedulerSubsystem.SchedulerState.IDLE, scheduler.getSchedulerState());
//    }
//}