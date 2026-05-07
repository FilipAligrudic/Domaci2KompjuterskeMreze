import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UdpReceiver {
    private static final int PORT = 5001;
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) {
        int expectedMessages = 5;
        if (args.length > 0) {
            expectedMessages = Integer.parseInt(args[0]);
        }

        int receivedCount = 0;
        int expectedSequence = 1;
        boolean orderOk = true;

        System.out.println("UDP Receiver pokrenut na portu " + PORT);
        System.out.println("Očekujem poruka: " + expectedMessages);

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] buffer = new byte[BUFFER_SIZE];

            while (receivedCount < expectedMessages) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String message = new String(packet.getData(), 0, packet.getLength());
                receivedCount++;

                System.out.println("Primljeno od "
                        + packet.getAddress().getHostAddress()
                        + ":" + packet.getPort()
                        + " -> " + message);

                int sequence = extractSequenceNumber(message, "UDP-");
                if (sequence != expectedSequence) {
                    orderOk = false;
                }
                expectedSequence++;

                String ack = "ACK-" + message;
                byte[] ackBytes = ack.getBytes();

                InetAddress senderAddress = packet.getAddress();
                int senderPort = packet.getPort();

                DatagramPacket ackPacket = new DatagramPacket(
                        ackBytes,
                        ackBytes.length,
                        senderAddress,
                        senderPort
                );

                socket.send(ackPacket);
            }

            System.out.println("\n--- UDP Receiver statistika ---");
            System.out.println("Primljenih poruka: " + receivedCount);
            System.out.println("Redosljed poruka ispravan: " + (orderOk ? "DA" : "NE"));

        } catch (Exception e) {
            System.out.println("Greška na UDP receiveru: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static int extractSequenceNumber(String message, String prefix) {
        try {
            if (message.startsWith(prefix)) {
                return Integer.parseInt(message.substring(prefix.length()));
            }
        } catch (NumberFormatException ignored) {
        }
        return -1;
    }
}
