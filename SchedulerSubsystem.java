import java.io.IOException;
import java.net.*;
import java.util.ArrayList;

/**
 * SchedulerSubsystem is the class for the scheduler subsystem
 * It coordinates the movement of multiple elevators, deciding which elevator is optimal for a given request.
 */
public class SchedulerSubsystem extends Thread {
    private ArrayList<ArrayList<Integer>> destinations;
    private ArrayList<ArrayList<Event>> passengers;
    private ArrayList<ArrayList<Integer>> faults;
    private ArrayList<Integer> disabled;
    private ArrayList<Integer> ports;
    private DatagramPacket sendPacket, receivePacket;
    private DatagramSocket sendSocket, receiveSocket;
    private Timer timer;
    private boolean floorDone = false;
    private int moves = 0;
    final int maxPassengers = 5;

    // Define states for the scheduler subsystem
    public enum SchedulerState {
        IDLE,
        PROCESSING
    }
    private SchedulerState state;

    public SchedulerState getSchedulerState() { return state; }

    public SchedulerSubsystem(int numElevators) {
        destinations = new ArrayList<>();
        passengers = new ArrayList<>();
        faults = new ArrayList<>();
        disabled = new ArrayList<>();
        ports = new ArrayList<>();

        int port = 5001;
        for (int i = 0; i < numElevators; i++) {
            destinations.add(new ArrayList<>());
            passengers.add(new ArrayList<>());
            faults.add(new ArrayList<>());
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
        updateView(numElevators);
    }

    /**
     * Handles a message received from the floor.
     *
     * @param eventString The message received from the floor.
     */
    private void handleFloorRequest(String eventString) {
        if (eventString.equals("floorDone")) {
            floorDone = true;
            return;
        }

        System.out.println("Scheduler: Received request from floor [" + eventString + "]");

        String[] components = eventString.split(" ");

        int requestFloor = Integer.parseInt(components[1]);
        String direction = components[2];
        int destinationFloor = Integer.parseInt(components[3]);
        int fault = 0;
        if (components.length >= 5) {
            if (components[4].equals("stuck")) {
                fault = -2;
            } else if (components[4].equals("doorStuck")) {
                fault = -1;
            }
        }
        String time = timer.getTimeString();

        int selectedElevator = selectElevator(requestFloor, destinationFloor, fault);

        if (destinations.get(selectedElevator).size() == 2) {
            String passengersString = " 1 0";
            String s = Integer.toString(requestFloor) + passengersString;
            byte[] msg = s.getBytes();

            try {
                sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), ports.get(selectedElevator));
            } catch (UnknownHostException e) {
                e.printStackTrace();
                System.exit(1);
            }

            System.out.println("Scheduler: Sending request to Elevator " + selectedElevator + " for floor " + requestFloor + " [" + timer.getTimeString() + "]");

            try {
                sendSocket.send(sendPacket);
            } catch (IOException e) {
                e.printStackTrace();
                System.exit(1);
            }
        }
    }

    /**
     * Handles a message received from the floor.
     *
     * @return true if destinations is empty, false otherwise.
     */
    private boolean isDestinationsEmpty() {
        for (int i = 0; i < destinations.size(); i++) {
            if (!destinations.get(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Send done signal to the elevators.
     */
    private void sendDone() {
        String s = "done";
        byte[] msg = s.getBytes();

        for (int i = 0; i < destinations.size(); i++) {
            if (disabled.contains(i)) {
                continue;
            }

            try {
                sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), ports.get(i));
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

            moves += Integer.parseInt(received);
        }
    }

    /**
     * Print the total moves and elapsed time.
     */
    private void printMetrics() {
        System.out.println("Total Moves: " + moves);
        timer.printElapsedTime();
    }

    /**
     * Handles a response received from the elevator.
     *
     * @param response The message received from the elevator.
     */
    private void handleElevatorResponse(String response) {
        String[] components = response.split(" ");
        int id = Integer.parseInt(components[0]);

        // Disable the elevator if it is stuck
        if (components.length > 1 && components[1].equals("stuck")) {
            System.out.println("Scheduler: Disabled elevator "+ id +" [" + timer.getTimeString() + "]");
            disabled.add(id);
            moves += Integer.parseInt(components[2]);
            reassignDestinations(id);
            return;
        }

        if (!destinations.get(id).isEmpty()) {
            destinations.get(id).remove(0);
            passengers.get(id).remove(0);
            faults.get(id).remove(0);
        }

        if (destinations.get(id).isEmpty()) {
            if (floorDone && isDestinationsEmpty()) {
                // System is done
                sendDone();
                printMetrics();
            }
            return;
        }

        // Send stuck to elevator to simulate being stuck
        String stuckString = "";
        if (faults.get(id).get(0) == -1) {
            stuckString = "doorStuck";
        } else if (faults.get(id).get(0) == -2) {
            stuckString = "stuck";
        }

        int boarding = passengers.get(id).get(0).getBoarding();
        int exiting = passengers.get(id).get(0).getExiting();
        int totality = passengers.get(id).get(0).getTotal();
        String s = Integer.toString(destinations.get(id).get(0)) + " " + boarding + " " + exiting + " " + stuckString + " "+totality;
        byte[] msg = s.getBytes();

        System.out.println("Scheduler: Sending request to Elevator " + id + " for floor " + destinations.get(id).get(0) + " [" + timer.getTimeString() + "]");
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

    /**
     * Assigns the request and destination floors to an elevator.
     *
     * @param requestFloor The request floor.
     * @param destinationFloor The destination floor.
     * @return The selected elevator
     */
    private int selectElevator(int requestFloor, int destinationFloor, int fault){
        int elevator = 0;
        int requests = -1;
        int index;
        int requestDirection = Integer.signum(requestFloor - destinationFloor);
        int elevatorDirection;

        // Check if an elevator is already scheduled to service the request floor and can then service the destination
        for (int i = 0; i < destinations.size(); i++){
            index = destinations.get(i).lastIndexOf(requestFloor);

            // This elevator does not service the request floor
            if (index <= 0) {
                continue;
            }

            if (index >= destinations.get(i).size()-1) {
                // Check that the passengers will not exceed the limit
                if (passengers.get(i).get(index).getTotal() < maxPassengers) {
                    passengers.get(i).get(index).boardPassenger();

                    // Add the destination floor
                    destinations.get(i).add(destinationFloor);
                    passengers.get(i).add(new Event(0,1,0));
                    faults.get(i).add(fault);
                    return i;
                }
            } else {
                elevatorDirection = Integer.signum(destinations.get(i).get(index) - destinations.get(i).get(index+1));

                // Check that the elevator direction after the request floor matches the request direction
                if (requestDirection == elevatorDirection) {
                    // Check that the passengers will not exceed the limit
                    if (passengers.get(i).get(index).getTotal() < maxPassengers) {
                        passengers.get(i).get(index).boardPassenger();

                        for (int j = index+1; j < destinations.get(i).size(); j++) {
                            if (destinations.get(i).get(j) == destinationFloor) {
                                passengers.get(i).get(j).exitPassenger();

                                if (fault != 0) {
                                    faults.get(i).set(j, fault);
                                }

                                return i;
                            }

                            if (requestDirection != Integer.signum(destinations.get(i).get(j-1) - destinations.get(i).get(j))) {
                                destinations.get(i).add(j, destinationFloor);
                                passengers.get(i).add(j, new Event(0,1,0));
                                faults.get(i).add(fault);
                                return i;
                            }
                        }

                        // Add the destination floor
                        destinations.get(i).add(destinationFloor);
                        passengers.get(i).add(new Event(0,1,0));
                        faults.get(i).add(fault);
                        return i;
                    }
                }
            }
        }

        // Add the requests to elevator with the least destinations.
        for (int i = 0; i < destinations.size(); i++){
            if (requests == -1 || destinations.get(i).size() < requests) {
                requests = destinations.get(i).size();
                elevator = i;
            }
        }

        destinations.get(elevator).add(requestFloor);
        passengers.get(elevator).add(new Event(1,0,1));
        faults.get(elevator).add(0);

        destinations.get(elevator).add(destinationFloor);
        passengers.get(elevator).add(new Event(0,1,0));
        faults.get(elevator).add(fault);

        return elevator;
    }

    /**
     * Reassign the remaining destination assigned to an elevator.
     *
     * @param id The id of the elevator that is having its destination reassigned.
     */
    private void reassignDestinations(int id) {
        ArrayList<Integer> stuckDestinations = destinations.get(id);
        ArrayList<Integer> stuckFaults = faults.get(id);
        ArrayList<Event> stuckPassengers = passengers.get(id);

        for (int i = 0; i < stuckDestinations.size(); i++) {
            if (passengers.get(id).get(0).getBoarding() == 0) {
                stuckDestinations.remove(0);
                stuckPassengers.remove(0);
                stuckFaults.remove(0);
            } else {
                break;
            }
        }

        // Clear the destinations for the stuck elevators
        destinations.get(id).clear();
        passengers.get(id).clear();
        faults.get(id).clear();

        // Add request and destination floors to new elevator
        int newElevator = (id + 1) % destinations.size();
        destinations.get(newElevator).addAll(stuckDestinations);
        passengers.get(newElevator).addAll(stuckPassengers);

        for (int i = 0; i < stuckFaults.size(); i++) {
            faults.get(newElevator).add(0);
        }
    }

    /**
     * Initialize the scheduler timer and send the initial time to the elevators.
     *
     * @param initialTime The time of the first request.
     */
    private void initializeTimers(long initialTime) {
        timer = new Timer(initialTime);
        String s = "timer " + Long.toString(initialTime);
        byte[] msg = s.getBytes();

        for (int i = 0; i < destinations.size(); i++) {
            try {
                sendPacket = new DatagramPacket(msg, msg.length, InetAddress.getLocalHost(), ports.get(i));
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
    }

    /**
     * Close the send and receive sockets
     */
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
            if (received.equals("floorDone") || len >= 2 && received.charAt(2) == ':'){
                handleFloorRequest(received);
            }
            // Initialize the timer
            else if (received.contains("timer")) {
                initializeTimers(Long.parseLong(received.split(" ")[1]));
            }
            // Handle elevator request
            else {
                handleElevatorResponse(received);
            }
        }
    }

    public void updateView(int num)
    {
        String message = num+"";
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
        SchedulerSubsystem scheduler = new SchedulerSubsystem(numElevators);
        Thread schedulerThread = new Thread(scheduler);
        schedulerThread.start();
    }
}
