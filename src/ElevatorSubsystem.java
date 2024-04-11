import java.io.IOException;
import java.net.*;

/**
 * ElevatorSubsystem is the class for the elevator subsystem.
 * It simulates the behavior of an elevator moving between floors and communicates its state back to the Scheduler.
 */
public class ElevatorSubsystem implements Runnable {
    private int id;
    private int port;
    private int currentFloor;
    private int targetFloor;
    public int boarding;
    private int exiting;
    private int totality;
    private Timer timer;
    private int moves = 0;
    private boolean stuck = false;
    private boolean doorStuck = false;

    final int timeBetweenFloors = 10000;

    final int doorOCtime = 3000;

    final int boardTime = 5000;
    final int transientFaultTime = 20000;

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
    //setter and getter for doorStuck and stuck
    public void setDoorStuck(boolean doorStuck) { this.doorStuck = doorStuck; }
    public boolean getDoorStuck() { return doorStuck; }
    public void setStuck(boolean stuck) { this.stuck = stuck; }
    public boolean getStuck() { return stuck; }
    public ElevatorSubsystem(int id, int port) {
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
        updateView();
    }

    /**
     * Move the elevator to the target floor.
     *
     * @return 0 if the elevator reaches the destination successfully, 1 otherwise (hard fault).
     */
    public int moveToDestination() {
        if (currentFloor != targetFloor) {
            System.out.println("Elevator " + id + " moving from floor " + currentFloor + " to floor " + targetFloor + " [" + timer.getTimeString() + "]");
            state = ElevatorState.MOVING;
            moves = moves + 1;
            updateView();
            int direction = Integer.signum(targetFloor - currentFloor);
            int distance = Math.abs(currentFloor - targetFloor);
            for (int i = 0; i < distance; i++) {
                try {
                    Thread.sleep(timeBetweenFloors);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    System.exit(1);
                }

                currentFloor += direction;

                System.out.println("Elevator " + id + " has arrived at floor " + currentFloor + " [" + timer.getTimeString() + "]");
            }

            if (stuck) {
                System.out.println("Elevator " + id + " Stuck [" + timer.getTimeString() + "]");
                sendStuckResponse();
                return 1;
            }
        }
        return 0;
    }

    /**
     * Open and close the doors.
     */
    public void openDoors() {
        // Open the doors
        System.out.println("Elevator " + id + " doors opening now" + " [" + timer.getTimeString() + "]");
        try {
            Thread.sleep(doorOCtime);
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }
        if (doorStuck) {
            System.out.println("Elevator " + id + " doors stuck, retrying to open door will take 20 seconds [" + timer.getTimeString() + "]");
            try {
                Thread.sleep(transientFaultTime);
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.exit(1);
            }
            doorStuck = false;
        }
        state = ElevatorState.DOORS_OPEN;
        updateView();
        // Wait for passengers to exit
        if (exiting > 0) {
            System.out.println("Elevator " + id + " waiting for " + exiting + " passengers to exit" + " [" + timer.getTimeString() + "]");
            try {
                Thread.sleep(boardTime*exiting);
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.exit(1);
            }
        }

        // Wait for passengers to board
        if (boarding > 0) {
            System.out.println("Elevator " + id + " waiting for " + boarding + " passengers to board" + " [" + timer.getTimeString() + "]");
            try {
                Thread.sleep(boardTime*boarding);
            } catch (InterruptedException e) {
                e.printStackTrace();
                System.exit(1);
            }
        }

        // Close the doors
        System.out.println("Elevator " + id + " doors closing now" + " [" + timer.getTimeString() + "]");
        try {
            Thread.sleep(doorOCtime);
        } catch (InterruptedException e) {
            e.printStackTrace();
            System.exit(1);
        }

        System.out.println("Elevator " + id + " doors closed [" + timer.getTimeString() + "]");
        state = ElevatorState.DOORS_CLOSED;
        updateView();
    }

    /**
     * Send response to the scheduler indicating the elevator had a hard fault.
     */
    public void sendStuckResponse() {
        String s = Integer.toString(id) + " stuck " + moves;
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

    /**
     * Send a response indicating successful completion of the request to the scheduler.
     */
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

    /**
     * Close the send and receive sockets
     */
    public void closeSockets() {
        sendSocket.close();
        receiveSocket.close();
    }

    /**
     * Send the total number of moves that the elevator has taken to the scheduler.
     */
    private void sendMoves() {
        String s = Integer.toString(moves);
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

    public void setupTimer()
    {
        timer = new Timer(System.currentTimeMillis());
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

            // Check for done signal
            if (received.equals("done")) {
                sendMoves();
                return;
            }

            // Initialize timer
            if (received.contains("timer")) {
                timer = new Timer(Long.parseLong(received.split(" ")[1]));
                continue;
            }

            String[] components = received.split(" ");
            targetFloor = Integer.parseInt(components[0]);
            boarding = Integer.parseInt(components[1]);
            exiting = Integer.parseInt(components[2]);

            // Check for stuck in request
            if (components.length >= 4) {
                totality = Integer.parseInt(components[4]);
                if (components[3].equals("doorStuck")) {
                    doorStuck = true;
                } else if (components[3].equals("stuck")) {
                    stuck = true;
                }
            }

            System.out.println("Elevator " + id + " Received request for floor " + targetFloor + " [" + timer.getTimeString() + "]");

            // Move to the request floor
            if (moveToDestination() == 1) {
                // Return if stuck
                return;
            }
            openDoors();
            state = ElevatorState.IDLE;
            updateView();
            // Send the response to the scheduler
            sendElevatorResponse();
        }
    }

        public void updateView()
    {
        String message = id + "," + currentFloor + "," + targetFloor+","+state+","+(stuck?" ELEVATOR STUCK" : (doorStuck?" DOORS STUCK" : " NEGATIVE"))+","+totality;
        byte[] msg = message.getBytes();

        try {
            sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), 4999); // View's port
            sendSocket.send(sendPacket);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        int numElevators = 4;

        int port = 5001;
        for (int i = 0; i < numElevators; i++) {
            ElevatorSubsystem elevator = new ElevatorSubsystem(i, port++);
            Thread elevatorThread = new Thread(elevator);
            elevatorThread.start();
        }
    }
}
