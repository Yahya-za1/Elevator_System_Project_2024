/**
 * ElevatorSubsystem is the class for the elevator subsystem thread
 */
public class ElevatorSubsystem implements Runnable {
    private SchedulerSubsystem scheduler;

    public ElevatorSubsystem(SchedulerSubsystem scheduler) {
        this.scheduler = scheduler;
    }

    @Override
    public void run() {
        while (true) {
            Event request = scheduler.receiveElevatorRequest();
            // Simulate elevator processing
            Event response = new Event("Elevator processing request: " + request.toString());
            scheduler.sendElevatorResponse(response);
        }
    }
}
