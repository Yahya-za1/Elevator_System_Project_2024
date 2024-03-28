//import org.junit.jupiter.api.Test;
//import static org.junit.jupiter.api.Assertions.*;
//
//public class TestElevatorSubsystem {
//    @Test
//    public void testMoveToDestination() {
//        // Create an ElevatorSubsystem instance
//        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
//        ElevatorSubsystem elevator = new ElevatorSubsystem(scheduler, 0, 5001);
//
//        // Set current floor and target floor
//        elevator.setCurrentFloor(3);
//        elevator.setTargetFloor(5);
//
//        // Test move to destination
//        elevator.moveToDestination();
//
//        // Assert that elevator arrived at the target floor
//        assertEquals(5, elevator.getCurrentFloor());
//    }
//
//    @Test
//    public void testElevatorInitialState() {
//        // Create an ElevatorSubsystem instance
//        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
//        ElevatorSubsystem elevator = new ElevatorSubsystem(scheduler, 0, 5001);
//
//        // Check initial state
//        assertEquals(ElevatorSubsystem.ElevatorState.IDLE, elevator.getElevatorState());
//    }
//
//    @Test
//    public void testElevatorStateTransition() {
//        // Create an ElevatorSubsystem instance
//        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
//        ElevatorSubsystem elevator = new ElevatorSubsystem(scheduler, 0, 5001);
//
//        // Set current floor and target floor
//        elevator.setCurrentFloor(3);
//        elevator.setTargetFloor(5);
//
//        // Move to destination
//        elevator.moveToDestination();
//
//        // Check state after moving
//        assertEquals(ElevatorSubsystem.ElevatorState.MOVING, elevator.getElevatorState());
//
//        // Open and close doors
//        elevator.openDoors();
//
//        // Check state after opening and closing doors
//        assertEquals(ElevatorSubsystem.ElevatorState.DOORS_CLOSED, elevator.getElevatorState());
//    }
//}