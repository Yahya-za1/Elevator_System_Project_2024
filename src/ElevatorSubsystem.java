import java.io.IOException;
import java.net.*;

/**
 * ElevatorSubsystem is the class for the elevator subsystem thread.
 * It simulates the behavior of an elevator moving between floors and communicates its state back to the Scheduler.
 */
public class ElevatorSubsystem implements Runnable {
    private int id;
    private int port;
    private SchedulerSubsystem scheduler;
    private int currentFloor;
    private int targetFloor;
    private boolean movingUp;

    public enum ElevatorState {
        IDLE,
        DOORS_OPEN,
        DOORS_CLOSED,
        MOVING_UP,
        MOVING_DOWN
    }

    private DatagramPacket sendPacket, receivePacket;
    private DatagramSocket sendSocket, receiveSocket;

    private ElevatorState state;

    public ElevatorSubsystem(SchedulerSubsystem scheduler, int id, int port) {
        this.scheduler = scheduler;
        this.id = id;
        this.port = port;
        this.currentFloor = 1; // Assume all elevators start at floor 1
        this.targetFloor = 0;
        this.state = ElevatorState.IDLE;
        this.movingUp = false;

        try {
            sendSocket = new DatagramSocket();
            receiveSocket = new DatagramSocket(port);
        } catch (SocketException se) {
            se.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Move the elevator to the target floor and send its new state to the Scheduler.
     */
    public void moveToDestination() {
        if (currentFloor != targetFloor) {
            System.out.println("Elevator " + id + " moving from floor " + currentFloor + " to floor " + targetFloor + " [" + UpTimer.getTimeString() + "]");

            movingUp = currentFloor < targetFloor;
            state = movingUp ? ElevatorState.MOVING_UP : ElevatorState.MOVING_DOWN;

            // Simulate the time it takes to move between floors
            try {
                Thread.sleep((Math.abs(currentFloor - targetFloor) * 2096 + 10828));
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.exit(1);
            }

            currentFloor = targetFloor;
            state = ElevatorState.IDLE;
            System.out.println("Elevator " + id + " has arrived at floor " + currentFloor + " [" + UpTimer.getTimeString() + "]");
            sendElevatorStateUpdate();
        }
    }

    /**
     * Simulate opening and then closing the elevator doors.
     */
    public void openAndCloseDoors() {
        System.out.println("Elevator " + id + " doors opening." + " [" + UpTimer.getTimeString() + "]");
        state = ElevatorState.DOORS_OPEN;
        try {
            Thread.sleep(5136); // Simulate door opening time
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }

        System.out.println("Elevator " + id + " doors closing." + " [" + UpTimer.getTimeString() + "]");
        state = ElevatorState.DOORS_CLOSED;
        try {
            Thread.sleep(5136); // Simulate door closing time
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Sends an update to the Scheduler about the elevator's current floor and whether it's moving up or down.
     */
    public void sendElevatorStateUpdate() {
        String message = id + "," + currentFloor + "," + (movingUp ? "UP" : "DOWN");
        byte[] msg = message.getBytes();

        try {
            sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), 5000); // Scheduler's port
            sendSocket.send(sendPacket);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    @Override
public void run() {
    while (true) {
        byte[] data = new byte[100];
        receivePacket = new DatagramPacket(data, data.length);
        try {
            receiveSocket.receive(receivePacket);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }

        String receivedString = new String(data, 0, receivePacket.getLength());
        System.out.println("Elevator " + id + " received request: " + receivedString); 

       
        String[] messageComponents = receivedString.split(" ");
        if (messageComponents.length >= 4) {
            try {
              
                this.targetFloor = Integer.parseInt(messageComponents[1].trim());
            } catch (NumberFormatException e) {
                System.err.println("Error parsing target floor from message: " + receivedString);
                continue; 
            }
        } else {
            System.err.println("Received message does not have the expected number of components: " + receivedString);
            continue;
        }

        moveToDestination();
        openAndCloseDoors();

        if (messageComponents.length >= 4) {
            try {

                this.targetFloor = Integer.parseInt(messageComponents[3].trim());
            } catch (NumberFormatException e) {
                System.err.println("Error parsing target floor from message: " + receivedString);
                continue;
            }
        } else {
            System.err.println("Received message does not have the expected number of components: " + receivedString);
            continue;
        }

        moveToDestination();
        openAndCloseDoors();
        sendElevatorStateUpdate();
    }
}

}
