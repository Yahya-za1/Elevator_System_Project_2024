import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DoorStuckTest {
    private ElevatorSubsystem elevator;

    @BeforeEach
    void setUp() {
        // Initialize the elevator subsystem. Assuming id 0 and port 5001 for simplicity.
        elevator = new ElevatorSubsystem(0, 5001);
        // Simulate the elevator setup if necessary (e.g., setting initial conditions).
    }

    @Test
    void testDoorStuck() {
        // Simulate the doorStuck condition.
        elevator.setupTimer();
        elevator.setCurrentFloor(3);
        elevator.setTargetFloor(3);
        elevator.setDoorStuck(true);
        

        // Attempt to open doors, which should handle the doorStuck scenario after a timeout.
        elevator.openDoors();
       
        
      
        assertFalse(elevator.getDoorStuck(), "Elevator should have handled doorStuck condition.");
        
        // Further assertions could include checking the state transition or the log output for confirmation.
        assertEquals(ElevatorSubsystem.ElevatorState.DOORS_CLOSED, elevator.getElevatorState(), "Elevator doors should be closed now.");
    }
}