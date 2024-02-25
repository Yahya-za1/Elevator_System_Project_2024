import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestSchedulerSubsystem {

    @Test
    public void testSchedulerInitialState() {
        // Create a SchedulerSubsystem instance
        SchedulerSubsystem scheduler = new SchedulerSubsystem();

        // Check initial state
        assertEquals(SchedulerSubsystem.SchedulerState.IDLE, scheduler.getSchedulerState());
    }
}