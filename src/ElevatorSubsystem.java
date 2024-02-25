/**
 * ElevatorSubsystem is the class for the elevator subsystem thread
 */
public class ElevatorSubsystem implements Runnable {
    private SchedulerSubsystem scheduler;
    private int currentFloor;
    private int targetFloor;

    public enum ElevatorState {
        IDLE,
        DOORS_OPEN,
        DOORS_CLOSED,
        MOVING
    }

    private ElevatorState state;

    public int getCurrentFloor() { return currentFloor; }
    public int getTargetFloor() { return targetFloor; }
    public void setCurrentFloor(int currentFloor) { this.currentFloor = currentFloor; }
    public void setTargetFloor(int targetFloor) { this.targetFloor = targetFloor; }
    public ElevatorState getElevatorState() { return state; }

    public ElevatorSubsystem(SchedulerSubsystem scheduler) {
        this.scheduler = scheduler;
        currentFloor = 1;
        targetFloor = 0;
        state = ElevatorState.IDLE;
    }

    /**
     * Move the elevator to the target floor
     */
    public void moveToDestination() {
        if (currentFloor != targetFloor) {
            System.out.println("Elevator moving from floor " + currentFloor + " to floor " + targetFloor);
            state = ElevatorState.MOVING;

            // Equation for time between floors
            int distance =  Math.abs(currentFloor - targetFloor);
            int timeBetweenFloors = 10828+2096*(distance-1);
            System.out.println("Elevator will arrive in: " + timeBetweenFloors/1000 + " seconds");
            try {
                Thread.sleep(timeBetweenFloors);
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.exit(1);
            }

            currentFloor = targetFloor;
            System.out.println("Elevator has arrived at floor " + currentFloor);
        }
    }

    /**
     * Open and close the doors
     */
    public void openDoors() {
        // Open the doors
        System.out.println("Elevator doors opening now");
        try {
            Thread.sleep(5136);
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }
        state = ElevatorState.DOORS_OPEN;

        // Close the doors
        System.out.println("Elevator doors closing now");
        try {
            Thread.sleep(5136);
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }
        state = ElevatorState.DOORS_CLOSED;
    }

    @Override
    public void run() {
        while (true) {
            Event request = scheduler.receiveElevatorRequest();
            // Move to the request floor
            targetFloor = request.requestFloor;
            moveToDestination();
            openDoors();

            // Move to the destination floor
            targetFloor = request.destinationFloor;
            moveToDestination();
            openDoors();

            // Send the response to the scheduler
            scheduler.sendElevatorResponse(currentFloor);
            state = ElevatorState.IDLE;
        }
    }
}
