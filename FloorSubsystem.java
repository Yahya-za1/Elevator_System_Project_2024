import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.time.LocalTime;

/**
 * FloorSubsystem is the class for the floor subsystem thread
 * It is responsible for reading the input
 */
public class FloorSubsystem implements Runnable {
    private DatagramPacket sendPacket;
    private DatagramSocket sendSocket;
    private String filePath;
    private Timer timer = null;
    public List<Event> events = new ArrayList<Event>(10);

    public FloorSubsystem(String path) {
        try {
            sendSocket = new DatagramSocket();
        } catch (SocketException se) {
            se.printStackTrace();
            System.exit(1);
        }

        filePath = path;
    }

    /**
     * Convert a time string to a long.
     *
     * @param time String representation of the time.
     * @return The time in milliseconds
     */
    private long parseTime(String time) {
        String[] components = time.split("[:.]");
        return Integer.parseInt(components[0]) * 3600000 + Integer.parseInt(components[1]) * 60000 + Integer.parseInt(components[2]) * 1000 + Integer.parseInt(components[3]);
    }

    /**
     * Send done signal to the scheduler.
     */
    private void sendDone() {
        String s = "floorDone";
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
        File file = new File(filePath);

        ArrayList<String> lines = new ArrayList<>();

        // Read the events from the input file
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine() && events.size()<10) {
                String line = scanner.nextLine();
                byte[] msg;
                long eventTime = parseTime(line.split(" ")[0]);

                // Initialize timer with first event time
                if (timer == null) {
                    timer = new Timer(eventTime);
                    String s = "timer " + Long.toString(eventTime);
                    msg = s.getBytes();

                    // Send the initial time to the scheduler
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

                long waitTime = eventTime - timer.getElapsedTime();
                // Wait for event time
                if (waitTime > 0) {
                    try {
                        Thread.sleep(waitTime);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                msg = line.getBytes();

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
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        sendDone();
    }

    public static void main(String[] args) {
        FloorSubsystem floor = new FloorSubsystem("src/TestInput.txt");
        Thread floorThread = new Thread(floor);
        floorThread.start();
    }
}
