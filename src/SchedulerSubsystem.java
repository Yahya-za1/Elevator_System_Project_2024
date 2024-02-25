import java.util.ArrayList;

/**
 * SchedulerSubsystem is the class for the scheduler subsystem thread
 * It contains the synchronized methods and communicates between the floor and elevator subsystems
 */
public class SchedulerSubsystem extends Thread {
    private Event floorRequest;
    private int elevatorResponse;

    // Define states for the scheduler subsystem
    public enum SchedulerState {
        IDLE,
        PROCESSING
    }
    private SchedulerState state;

    public SchedulerState getSchedulerState() { return state; }

    public SchedulerSubsystem() {
        state = SchedulerState.IDLE; // Initialize the scheduler state
    }

    /**
     * Send a floor request to the scheduler
     *
     * @param request - The request
     */
    public synchronized void sendFloorRequest(Event request) {
        state = SchedulerState.PROCESSING;
        this.floorRequest = request;
        System.out.println("FloorSubsystem sent request to Scheduler: " + request.toString());
        notifyAll(); // Notify the elevator that a new request is available
    }

    /**
     * Return response from the elevator subsystem
     *
     * @return elevator response
     */
    public synchronized int receiveFloorResponse() {
        while (elevatorResponse == 0) {
            try {
                wait(); // Wait for elevator response
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        int response = elevatorResponse;
        elevatorResponse = 0;
        return response;
    }

    /**
     * Send an elevator response to the scheduler
     *
     * @param response - The floor the elevator arrived at
     */
    public synchronized void sendElevatorResponse(int response) {
        state = SchedulerState.IDLE;
        this.elevatorResponse = response;
        System.out.println("ElevatorSubsystem sent response to Scheduler: Arrived at floor " + response);
        notifyAll(); // Notify the floor subsystem that a response is available
    }

    /**
     * Return request from the floor subsystem
     *
     * @return floor request
     */
    public synchronized Event receiveElevatorRequest() {
        while (floorRequest == null) {
            try {
                wait(); // Wait for floor request
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        Event request = floorRequest;
        floorRequest = null; // Reset the floor request
        return request;
    }

    @Override
    public void run(){
        while(true){

        }
    }

}
