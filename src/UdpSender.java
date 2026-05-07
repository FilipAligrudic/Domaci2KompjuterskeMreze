import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;

public class UdpSender {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5001;
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) {
        int messageCount = 5;
        if (args.length > 0) {
            messageCount = Integer.parseInt(args[0]);
        }

        int sentCount = 0;
        int ackCount = 0;
        boolean acknowledgementsOk = true;

        System.out.println("UDP Sender šalje na " + HOST + ":" + PORT);

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(1000);
            InetAddress receiverAddress = InetAddress.getByName(HOST);

            for (int i = 1; i <= messageCount; i++) {
                String message = "UDP-" + i;
                byte[] messageBytes = message.getBytes();

                DatagramPacket packet = new DatagramPacket(
                        messageBytes,
                        messageBytes.length,
                        receiverAddress,
                        PORT
                );

                socket.send(packet);
                sentCount++;
                System.out.println("Poslato: " + message);

                try {
                    byte[] buffer = new byte[BUFFER_SIZE];
                    DatagramPacket ackPacket = new DatagramPacket(buffer, buffer.length);
                    socket.receive(ackPacket);

                    String ack = new String(ackPacket.getData(), 0, ackPacket.getLength());
                    System.out.println("Odgovor receivera: " + ack);

                    if (("ACK-" + message).equals(ack)) {
                        ackCount++;
                    } else {
                        acknowledgementsOk = false;
                    }
                } catch (SocketTimeoutException e) {
                    acknowledgementsOk = false;
                    System.out.println("Nije stigao ACK za: " + message);
                }
            }

            System.out.println("\n--- UDP Sender statistika ---");
            System.out.println("Poslatih poruka: " + sentCount);
            System.out.println("Primljenih ACK odgovora: " + ackCount);
            System.out.println("ACK odgovori ispravni: " + (acknowledgementsOk ? "DA" : "NE"));

        } catch (Exception e) {
            System.out.println("Greška na UDP senderu: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
