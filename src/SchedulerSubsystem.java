import java.io.IOException;
import java.net.*;
import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Queue;

/**
 * SchedulerSubsystem is the class for the scheduler subsystem thread
 * It contains the synchronized methods and communicates between the floor and elevator subsystems
 */
public class SchedulerSubsystem extends Thread {
    private Event floorRequest;
    private int elevatorResponse;
    private ArrayList<Queue<Integer>> destinations;
    private ArrayList<Integer> ports;
    private DatagramPacket sendPacket, receivePacket;
    private DatagramSocket sendSocket, receiveSocket;

    // Define states for the scheduler subsystem
    public enum SchedulerState {
        IDLE,
        PROCESSING
    }
    private SchedulerState state;

    public SchedulerState getSchedulerState() { return state; }

    public SchedulerSubsystem(int numElevators) {
        destinations = new ArrayList<>();
        ports = new ArrayList<>();

        int port = 5001;
        for (int i = 0; i < numElevators; i++) {
            destinations.add(new ArrayDeque<>());
            ports.add(port++);
        }
        state = SchedulerState.IDLE; // Initialize the scheduler state
        try {
            sendSocket = new DatagramSocket();
            receiveSocket = new DatagramSocket(5000);
        } catch (SocketException se) {
            se.printStackTrace();
            System.exit(1);
        }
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

    private void handleFloorRequest(String eventString) {
        String[] components = eventString.split(" ");

        LocalTime time = LocalTime.parse(components[0]);
        int requestFloor = Integer.parseInt(components[1]);
        String direction = components[2];
        int destinationFloor = Integer.parseInt(components[3]);

        // TODO: coordinate the movement of elevators
        destinations.get(0).add(requestFloor);
        destinations.get(0).add(destinationFloor);

        String s = Integer.toString(requestFloor);
        byte[] msg = s.getBytes();

        try {
            sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), ports.get(0));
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

    private void handleElevatorResponse(String response) {
        int id = Integer.parseInt(response);

        if (!destinations.get(id).isEmpty()) {
            destinations.get(id).remove();
        }

        if (destinations.get(id).isEmpty()) {
            return;
        }

        String s = Integer.toString(destinations.get(id).peek());
        byte[] msg = s.getBytes();

        try {
            sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), ports.get(id));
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
    public void run(){
        while(true){
            byte[] data = new byte[100];
            receivePacket = new DatagramPacket(data, data.length);
            System.out.println("Scheduler: Waiting for Packet.");

            // Receive the packet
            try {
                receiveSocket.receive(receivePacket);
            } catch (IOException e) {
                e.printStackTrace();
                System.exit(1);
            }

            int len = receivePacket.getLength();
            String received = new String(data, 0, len);

            // Handle floor request
            if (len >= 2 && received.charAt(2) == ':'){
                System.out.println("Scheduler: Request received.");
                handleFloorRequest(received);
            }
            // Handle elevator request
            else {
                System.out.println("Scheduler: Elevator response received.");
                handleElevatorResponse(received);
            }
        }
    }
}
