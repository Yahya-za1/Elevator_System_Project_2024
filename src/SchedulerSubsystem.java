public class SchedulerSubsystem extends Thread {
    private Event floorRequest;
    private Event elevatorResponse;

    public synchronized void sendFloorRequest(Event request) {
        this.floorRequest = request;
        System.out.println("FloorSubsystem sent request to Scheduler: " + request.toString());
        notify(); // Notify the scheduler that a new request is available
    }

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

    public synchronized void sendElevatorResponse(Event response) {
        this.elevatorResponse = response;
        System.out.println("ElevatorSubsystem sent response to Scheduler: " + response.toString());
        notify(); // Notify the floor subsystem that a response is available
    }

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
