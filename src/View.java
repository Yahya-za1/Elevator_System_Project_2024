import javax.swing.*;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

public class View {

    private DatagramPacket receivePacket;
    private DatagramSocket receiveSocket;
    static JFrame frame;

    JTextArea info[];
    View()
    {
        try {
            receiveSocket = new DatagramSocket(4999);
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
    }

    public void GUI(int elevators)
    {
        frame = new JFrame("Concierge Monitor");
        frame.setLayout(new GridLayout(1, elevators));

        info = new JTextArea[elevators];

        for (int i = 0; i < elevators; i++) {
            JPanel panel = new JPanel();
            panel.setBorder(BorderFactory.createLineBorder(Color.black));
            JLabel header = new JLabel("Elevator " + (i+1), SwingConstants.CENTER);
            panel.add(header);

            info[i] = new JTextArea("");
            panel.add(info[i]);

            frame.add(panel);


        }

        frame.setSize(700,250);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    public static void main(String[] args)
    {
        View view = new View();
        String str = view.receive();
        String data[] = str.split(",");
        int elevators = Integer.parseInt(data[0]);
        view.GUI(elevators);
        view.updateInfo();
    }


    public void updateInfo() {
        while(true)
        {
            String str = receive();
            String data[] = str.split(",");
            int i = Integer.parseInt(data[0]);

            info[i].setText("\nCapacity: 5\nNumber of Passengers: "+data[5]+"\nCurrent Floor:"+data[1]+"\nTarget Floor:"+data[2]+"\n\nSTATUS:"+data[3]+"\n\nFAULTS:"+data[4]);
            if(data[4].equalsIgnoreCase(" DOORS STUCK")) {
                info[i].setBackground(Color.ORANGE);
            }
            else if (data[4].equalsIgnoreCase(" ELEVATOR STUCK")) {
                info[i].setBackground(Color.RED);
            }
            else
                info[i].setBackground(Color.WHITE);
        }
    }

    public String receive()
    {
        byte[] data = new byte[100];
        receivePacket = new DatagramPacket(data, data.length);
        try {
            receiveSocket.receive(receivePacket);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
        return new String(data, 0, receivePacket.getLength());
    }

}
