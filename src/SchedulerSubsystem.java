import java.io.IOException;
import java.net.*;
import java.time.LocalTime;
import java.util.*;

/**
 * SchedulerSubsystem is the class for the scheduler subsystem thread.
 * It coordinates the movement of multiple elevators, deciding which elevator is optimal for a given request.
 */
public class SchedulerSubsystem extends Thread {
    private ArrayList<Queue<Integer>> destinations;
    private ArrayList<Integer> ports; 
    private ArrayList<ElevatorState> elevatorStates; 
    private DatagramPacket sendPacket, receivePacket;
    private DatagramSocket sendSocket, receiveSocket;

    // Elevator state information
    private class ElevatorState {
        int currentFloor;
        boolean movingUp;

        ElevatorState(int currentFloor, boolean movingUp) {
            this.currentFloor = currentFloor;
            this.movingUp = movingUp;
        }
    }

    public SchedulerSubsystem(int numElevators) {
        destinations = new ArrayList<>();
        ports = new ArrayList<>();
        elevatorStates = new ArrayList<>();

        int port = 5001;
        for (int i = 0; i < numElevators; i++) {
            destinations.add(new ArrayDeque<>());
            ports.add(port++);
            elevatorStates.add(new ElevatorState(1, false)); // Assume all elevators start at floor 1, not moving
        }
        try {
            sendSocket = new DatagramSocket();
            receiveSocket = new DatagramSocket(5000);
        } catch (SocketException se) {
            se.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Selects the best elevator to handle a new request based on current state and request details.
     */
    private int selectElevator(int requestFloor, boolean goingUp) {
        int selectedElevator = -1;
        int minDistance = Integer.MAX_VALUE;
    
        for (int i = 0; i < elevatorStates.size(); i++) {
            ElevatorState state = elevatorStates.get(i);
            int distance = Math.abs(state.currentFloor - requestFloor);
    
            // Check if elevator is idle or moving towards the request
            boolean isMovingTowardsRequest = (goingUp && state.movingUp && state.currentFloor <= requestFloor) ||
                                              (!goingUp && !state.movingUp && state.currentFloor >= requestFloor);
    
            if (isMovingTowardsRequest && distance < minDistance) {
                selectedElevator = i;
                minDistance = distance;
            }
        }
    
        // If no moving elevator is suitable, choose the closest idle elevator
        if (selectedElevator == -1) {
            for (int i = 0; i < elevatorStates.size(); i++) {
                ElevatorState state = elevatorStates.get(i);
                int distance = Math.abs(state.currentFloor - requestFloor);
    
                if (distance < minDistance) {
                    selectedElevator = i;
                    minDistance = distance;
                }
            }
        }
    
        return selectedElevator;
    }
    

    private void handleFloorRequest(String eventString) {
        // Parsing the floor request
        String[] components = eventString.split(" ");
        int requestFloor = Integer.parseInt(components[1]);
        boolean goingUp = components[2].equals("Up");
        String direction = goingUp ? "Up" : "Down";
        int destinationFloor = Integer.parseInt(components[3]);
        String time = UpTimer.getTimeString();

        // Select the best elevator for this request
        int selectedElevator = selectElevator(requestFloor, goingUp);

        if (selectedElevator == -1) {
            System.out.println("No suitable elevator found for the request at floor " + requestFloor);
            return;
        }

        // Construct and send the detailed message to the selected elevator
        String detailedMessage = String.format("%s %d %s %d", time, requestFloor, direction, destinationFloor);
        byte[] msg = detailedMessage.getBytes();
        try {
            sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), ports.get(selectedElevator));
            sendSocket.send(sendPacket);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
        System.out.println("Scheduler: Sending request to Elevator " + selectedElevator + " for floor " + requestFloor + " with details: " + detailedMessage);
    }

    private void handleElevatorUpdate(String response) {
      
        String[] components = response.split(",");
        int elevatorId = Integer.parseInt(components[0]);
        int currentFloor = Integer.parseInt(components[1]);
        boolean movingUp = components[2].equals("UP");

       
        ElevatorState state = elevatorStates.get(elevatorId);
        state.currentFloor = currentFloor;
        state.movingUp = movingUp;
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

            String received = new String(data, 0, receivePacket.getLength());
            if (received.contains(":")) { 
                handleFloorRequest(received);
            } else {
                handleElevatorUpdate(received);
            }
        }
    }
}
