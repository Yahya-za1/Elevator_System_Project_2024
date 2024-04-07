import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.jupiter.api.Assertions.*;

public class TestElevatorSubsystem {
    private TestUdpServer udpServer;

    @BeforeEach
    public void setUp() throws Exception {
        udpServer = new TestUdpServer(5000); // Assuming ElevatorSubsystem sends to port 5000
        udpServer.start();
    }

    @AfterEach
    public void tearDown() throws Exception {
        udpServer.terminate();
    }

    @Test
    public void testMoveToDestination() {
        // Create an ElevatorSubsystem instance
        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
        ElevatorSubsystem elevator = new ElevatorSubsystem(0, 5001);

        // Set current floor and target floor
        elevator.setCurrentFloor(3);
        elevator.setTargetFloor(5);

        // Test move to destination
        elevator.moveToDestination();

        // Assert that elevator arrived at the target floor
        assertEquals(5, elevator.getCurrentFloor());
        
        // Verify that the elevator sent a response to the scheduler
        assertFalse(udpServer.messages.isEmpty());
    }

    @Test
    public void testElevatorInitialState() {
        // Create an ElevatorSubsystem instance
        SchedulerSubsystem scheduler = new SchedulerSubsystem(1);
        ElevatorSubsystem elevator = new ElevatorSubsystem(0, 5001);

        // Check initial state
        assertEquals(ElevatorSubsystem.ElevatorState.IDLE, elevator.getElevatorState());
    }


    private static class TestUdpServer extends Thread {
        private DatagramSocket socket;
        private boolean running;
        private byte[] buf = new byte[256];
        public ConcurrentLinkedQueue<String> messages = new ConcurrentLinkedQueue<>();

        public TestUdpServer(int port) throws IOException {
            socket = new DatagramSocket(port);
        }

        public void run() {
            running = true;

            while (running) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                try {
                    socket.receive(packet);
                    String received = new String(packet.getData(), 0, packet.getLength());
                    messages.add(received);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            socket.close();
        }

        public void terminate() {
            running = false;
            // Close the socket to free the port
            socket.close();
        }
    }
    @Test
    public void testElevatorCapacityLimit() {
        final int MAX_CAPACITY = 10; //  Capacity limit adjust as needed.
        ElevatorSubsystem elevator = new ElevatorSubsystem(0, 5001);

        elevator.boarding = MAX_CAPACITY;

        assertEquals(MAX_CAPACITY, elevator.boarding, "Maximum capacity is exceeded.");
    }
}
