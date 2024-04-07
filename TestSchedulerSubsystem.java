import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

public class TestSchedulerSubsystem {
    @Test
    public void testSchedulerInitialState() {
        // Create a SchedulerSubsystem instance
        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
        // Check initial state
        assertEquals(SchedulerSubsystem.SchedulerState.IDLE, scheduler.getSchedulerState());
    }
}
