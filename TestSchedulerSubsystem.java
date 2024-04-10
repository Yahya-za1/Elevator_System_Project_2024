import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

public class TestSchedulerSubsystem {
    static SchedulerSubsystem scheduler;
    @BeforeAll
    public static void setup()
    {
        scheduler = new SchedulerSubsystem(2);
    }
    @Test
    public void testSchedulerInitialState() {
        // Create a SchedulerSubsystem instance

        // Check initial state
        assertEquals(SchedulerSubsystem.SchedulerState.IDLE, scheduler.getSchedulerState());
    }

    @Test
    public void testElevatorSelection()
    {
        assertEquals(0 , scheduler.getSelectedElevator(1, 19, 0));
        assertEquals(1 , scheduler.getSelectedElevator(8, 12, 0));
        assertEquals(0 , scheduler.getSelectedElevator(16, 12, 1));
    }

}
