/**
 * SchedulerSubsystem is the class for the scheduler subsystem thread
 * It contains the synchronized methods and communicates between the floor and elevator subsystems
 */
public class SchedulerSubsystem extends Thread {
    private Event floorRequest;
    private Event elevatorResponse;

    /**
     * Send a floor request to the scheduler
     *
     * @param request - The request
     */
    public synchronized void sendFloorRequest(Event request) {
        this.floorRequest = request;
        System.out.println("FloorSubsystem sent request to Scheduler: " + request.toString());
        notify(); // Notify the scheduler that a new request is available
    }

    /**
     * Return response from the elevator subsystem
     *
     * @return elevator response
     */
    public synchronized Event receiveFloorResponse() {
        while (elevatorResponse == null) {
            try {
                wait(); // Wait for elevator response
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        Event response = elevatorResponse;
        elevatorResponse = null;
        return response;
    }

    /**
     * Send an elevator response to the scheduler
     *
     * @param response - The response
     */
    public synchronized void sendElevatorResponse(Event response) {
        this.elevatorResponse = response;
        System.out.println("ElevatorSubsystem sent response to Scheduler: " + response.toString());
        notify(); // Notify the floor subsystem that a response is available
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
