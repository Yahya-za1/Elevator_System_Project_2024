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
    private ArrayList<Integer> disabled;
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
        disabled = new ArrayList<>();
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

    private void handleFloorRequest(String eventString) {
        System.out.println("Scheduler: Received request from floor [" + eventString + "]");

        String[] components = eventString.split(" ");

        int requestFloor = Integer.parseInt(components[1]);
        String direction = components[2];
        int destinationFloor = Integer.parseInt(components[3]);
        int stuck = 0;
        if (components.length >= 5) {
            if (components[4].equals("stuck")) {
                stuck = -2;
            } else if (components[4].equals("doorStuck")) {
                stuck = -1;
            }
        }
        String time = Timer.getTimeString();

        int selectedElevator = selectElevator(requestFloor);

        destinations.get(selectedElevator).add(requestFloor);
        // Stuck is stored with the destinations
        // Elevator will get stuck while moving to the destination floor
        if (stuck != 0) {
            destinations.get(selectedElevator).add(stuck);
        }
        destinations.get(selectedElevator).add(destinationFloor);

        String s = Integer.toString(requestFloor);
        byte[] msg = s.getBytes();

        try {
            sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), ports.get(selectedElevator));
        } catch (UnknownHostException e) {
            e.printStackTrace();
            System.exit(1);
        }

        System.out.println("Scheduler: Sending request to Elevator " + selectedElevator + " for floor " + requestFloor + " [" + Timer.getTimeString() + "]");

        try {
            sendSocket.send(sendPacket);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private void handleElevatorResponse(String response) {
        String[] components = response.split(" ");
        int id = Integer.parseInt(components[0]);

        // Disable the elevator if it is stuck
        if (components.length > 1 && components[1].equals("stuck")) {
            System.out.println("Scheduler: Disabled elevator "+ id +" [" + Timer.getTimeString() + "]");
            disabled.add(id);
            reassignDestinations(id);
            return;
        }

        if (!destinations.get(id).isEmpty()) {
            destinations.get(id).remove();
        }

        if (destinations.get(id).isEmpty()) {
            return;
        }

        // Send stuck to elevator to simulate being stuck
        String stuckString = "";
        if (destinations.get(id).peek() == -1) {
            stuckString = " doorStuck";
            destinations.get(id).remove();
        } else if (destinations.get(id).peek() == -2) {
            stuckString = " stuck";
            destinations.get(id).remove();
        }

        String s = Integer.toString(destinations.get(id).peek()) + stuckString;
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

    private int selectElevator(int requestFloor){
        int elevator = 0;
        int requests = -1;

        for (int i = 0; i < destinations.size(); i++){
            if (requests == -1 || destinations.get(i).size() < requests) {
                requests = destinations.get(i).size();
                elevator = i;
            }
        }

        return elevator;
    }

    // Reassign the remaining destination assigned to an elevator
    private void reassignDestinations(int id) {
        Queue<Integer> stuckDestinations = destinations.get(id);
        stuckDestinations.remove(); // This one was already serviced

        // Destinations stores request and destination pairs
        for (int i = 0; i < stuckDestinations.size(); i+=2) {
            int elevator = selectElevator(stuckDestinations.peek());
            // Add request and destination floors to new elevator
            destinations.get(elevator).add(stuckDestinations.poll());
            destinations.get(elevator).add(stuckDestinations.poll());
        }
    }

    public void closeSockets() {
        sendSocket.close();
        receiveSocket.close();
    }

    @Override
    public void run(){
        while(true){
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

            // Handle floor request
            if (len >= 2 && received.charAt(2) == ':'){
                handleFloorRequest(received);
            }
            // Handle elevator request
            else {
                handleElevatorResponse(received);
            }
        }
    }
}
