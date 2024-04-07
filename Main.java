public class Main {
    public static void main(String[] args) {
        int numElevators = 4;
        SchedulerSubsystem scheduler = new SchedulerSubsystem(numElevators);
        FloorSubsystem floor = new FloorSubsystem("src/TestInput.txt");

        int port = 5001;
        for (int i = 0; i < numElevators; i++) {
            ElevatorSubsystem elevator = new ElevatorSubsystem(i, port++);
            Thread elevatorThread = new Thread(elevator);
            elevatorThread.start();
        }

        Thread floorThread = new Thread(floor);
        Thread schedulerThread = new Thread(scheduler);

        schedulerThread.start();
        floorThread.start();
    }
}
