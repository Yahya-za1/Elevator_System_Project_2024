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
    private static int moves;
    private boolean stuck = false;
    private boolean doorStuck = false;

    final int timeBetweenFloors = 10000;

    final int doorOCtime = 3000;

    final int boardTime = 5000;

    final int maxPassengers = 5;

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
    public int moveToDestination() {
        if (currentFloor != targetFloor) {
            System.out.println("Elevator " + id + " moving from floor " + currentFloor + " to floor " + targetFloor + " [" + Timer.getTimeString() + "]");
            state = ElevatorState.MOVING;
            moves = moves + 1;

            int distance = Math.abs(currentFloor - targetFloor);
            try {
                Thread.sleep(timeBetweenFloors);
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.exit(1);
            }

            if (stuck) {
                System.out.println("Elevator " + id + " Stuck [" + Timer.getTimeString() + "]");
                sendStuckResponse();
                return 1;
            }

            currentFloor = targetFloor;
            System.out.println("Elevator " + id + " has arrived at floor " + currentFloor + " [" + Timer.getTimeString() + "]");
        }
        return 0;
    }

    /**
     * Open and close the doors
     */
    public void openDoors() {
        // Open the doors
        System.out.println("Elevator " + id + " doors opening now" + " [" + Timer.getTimeString() + "]");
        try {
            Thread.sleep(doorOCtime);
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }
        state = ElevatorState.DOORS_OPEN;

        // Close the doors
        System.out.println("Elevator " + id + " doors closing now" + " [" + Timer.getTimeString() + "]");
        try {
            Thread.sleep(doorOCtime);
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }

        if (doorStuck) {
            System.out.println("Elevator " + id + " doors stuck, retrying close [" + Timer.getTimeString() + "]");
            try {
                Thread.sleep(doorOCtime);
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.exit(1);
            }
            doorStuck = false;
        }

        System.out.println("Elevator " + id + " doors closed [" + Timer.getTimeString() + "]");
        state = ElevatorState.DOORS_CLOSED;
    }

    public void sendStuckResponse() {
        String s = Integer.toString(id) + " stuck";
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

    public void sendElevatorResponse() {
        String s = Integer.toString(id);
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

    public void closeSockets() {
        sendSocket.close();
        receiveSocket.close();
    }

    public static void printMoves(){
        System.out.println("Total Number of Movements: " + moves);
    }

    @Override
    public void run() {
        while (true) {
            byte[] data = new byte[100];
            receivePacket = new DatagramPacket(data, data.length);

            // Receive the packet
            try {
                receiveSocket.receive(receivePacket);
            } catch (IOException e) {
                e.printStackTrace();
                System.exit(1);
            }

            int len = receivePacket.getLength();
            String received = new String(data, 0, len);
            String[] components = received.split(" ");
            targetFloor = Integer.parseInt(components[0]);

            // Check for stuck in request
            if (components.length >= 2) {
                if (components[1].equals("doorStuck")) {
                    doorStuck = true;
                } else if (components[1].equals("stuck")) {
                    stuck = true;
                }
            }

            System.out.println("Elevator " + id + " Received request for floor " + targetFloor + " [" + Timer.getTimeString() + "]");

            // Move to the request floor
            if (moveToDestination() == 1) {
                // Return if stuck
                return;
            }
            openDoors();
            state = ElevatorState.IDLE;

            // Send the response to the scheduler
            sendElevatorResponse();
        }
    }
}
