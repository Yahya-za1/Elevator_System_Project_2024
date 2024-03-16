public class Main {
    public static void main(String[] args) { 
        SchedulerSubsystem scheduler = new SchedulerSubsystem();
        FloorSubsystem floor = new FloorSubsystem(scheduler,"src/TestInput.txt");
        ElevatorSubsystem elevator = new ElevatorSubsystem(scheduler);

        Thread floorThread = new Thread(floor);
        Thread elevatorThread = new Thread(elevator);
        Thread schedulerThread = new Thread(scheduler);

        schedulerThread.start();
        floorThread.start();
        elevatorThread.start();

    }
}
