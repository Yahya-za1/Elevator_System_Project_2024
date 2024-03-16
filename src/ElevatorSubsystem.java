import java.io.IOException;
import java.net.*;

/**
 * ElevatorSubsystem is the class for the elevator subsystem thread
 */
public class ElevatorSubsystem implements Runnable {
    private int id;
    private int port;
    private SchedulerSubsystem scheduler;
    private int currentFloor;
    private int targetFloor;

    public enum ElevatorState {
        IDLE,
        DOORS_OPEN,
        DOORS_CLOSED,
        MOVING
    }

    private DatagramPacket sendPacket, receivePacket;
    private DatagramSocket sendSocket, receiveSocket;

    private ElevatorState state;

    public int getCurrentFloor() { return currentFloor; }
    public int getTargetFloor() { return targetFloor; }
    public void setCurrentFloor(int currentFloor) { this.currentFloor = currentFloor; }
    public void setTargetFloor(int targetFloor) { this.targetFloor = targetFloor; }
    public ElevatorState getElevatorState() { return state; }

    public ElevatorSubsystem(SchedulerSubsystem scheduler, int id, int port) {
        this.scheduler = scheduler;
        this.id = id;
        this.port = port;
        currentFloor = 1;
        targetFloor = 0;
        state = ElevatorState.IDLE;

        try {
            sendSocket = new DatagramSocket();
            receiveSocket = new DatagramSocket(port);
        } catch (SocketException se) {
            se.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Move the elevator to the target floor
     */
    public void moveToDestination() {
        if (currentFloor != targetFloor) {
            System.out.println("Elevator" + id + " moving from floor " + currentFloor + " to floor " + targetFloor);
            state = ElevatorState.MOVING;

            // Equation for time between floors
            int distance =  Math.abs(currentFloor - targetFloor);
            int timeBetweenFloors = 10828+2096*(distance-1);
            System.out.println("Elevator" + id + " will arrive in: " + timeBetweenFloors/1000 + " seconds");
            try {
                Thread.sleep(timeBetweenFloors);
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.exit(1);
            }

            currentFloor = targetFloor;
            System.out.println("Elevator" + id + " has arrived at floor " + currentFloor);
        }
    }

    /**
     * Open and close the doors
     */
    public void openDoors() {
        // Open the doors
        System.out.println("Elevator" + id + " doors opening now");
        try {
            Thread.sleep(5136);
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }
        state = ElevatorState.DOORS_OPEN;

        // Close the doors
        System.out.println("Elevator" + id + " doors closing now");
        try {
            Thread.sleep(5136);
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }
        state = ElevatorState.DOORS_CLOSED;
    }

    public void sendElevatorResponse(){
        String s = Integer.toString(0);
        byte[] msg = s.getBytes();

        try {
            sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), 5000);
        } catch (UnknownHostException e) {
            e.printStackTrace();
            System.exit(1);
        }

        try {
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
            System.out.println("Elevator" + id + ": Waiting for Packet.");

            // Receive the packet
            try {
                receiveSocket.receive(receivePacket);
            } catch (IOException e) {
                e.printStackTrace();
                System.exit(1);
            }
            System.out.println("Elevator" + id + ": Request received.");

            int len = receivePacket.getLength();
            String received = new String(data, 0, len);
            targetFloor = Integer.parseInt(received);

            // Move to the request floor
            moveToDestination();
            openDoors();
            state = ElevatorState.IDLE;

            // Send the response to the scheduler
            sendElevatorResponse();
        }
    }
}
