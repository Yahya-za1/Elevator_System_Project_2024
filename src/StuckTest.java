import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StuckTest {
    private ElevatorSubsystem elevator;

    @BeforeEach
    void setUp() {
        // Initialize the elevator subsystem. Assuming id 0 and port 5001 for simplicity.
        elevator = new ElevatorSubsystem(0, 5001);
        elevator.setupTimer();
        elevator.setCurrentFloor(0);
        elevator.setTargetFloor(3);
        // Set up initial conditions as needed.
    }

    @Test
    void testElevatorStuck() {
     
        elevator.setStuck(true);

        assertEquals(elevator.getCurrentFloor(), 0, "before moving");
        int moveResult = elevator.moveToDestination();
        
        // Assuming a return value of 1 indicates a failure due to being stuck.
        assertEquals(1, moveResult, "Correct result when stuck");
        
    }
}