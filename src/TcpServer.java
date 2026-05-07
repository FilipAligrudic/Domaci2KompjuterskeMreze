import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TcpServer {
    private static final int PORT = 5000;

    public static void main(String[] args) {
        int receivedCount = 0;
        int expectedSequence = 1;
        boolean orderOk = true;

        System.out.println("TCP Server pokrenut na portu " + PORT);
        System.out.println("Čekam klijenta...");

        try (
            ServerSocket serverSocket = new ServerSocket(PORT);
            Socket clientSocket = serverSocket.accept();
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            System.out.println("Klijent povezan: " + clientSocket.getInetAddress());

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("END")) {
                    out.println("ACK-END");
                    break;
                }

                receivedCount++;
                System.out.println("Primljeno: " + message);

                int sequence = extractSequenceNumber(message, "TCP-");
                if (sequence != expectedSequence) {
                    orderOk = false;
                }
                expectedSequence++;

                out.println("ACK-" + message);
            }

            System.out.println("\n--- TCP Server statistika ---");
            System.out.println("Primljenih poruka: " + receivedCount);
            System.out.println("Redosljed poruka ispravan: " + (orderOk ? "DA" : "NE"));

        } catch (Exception e) {
            System.out.println("Greška na TCP serveru: " + e.getMessage());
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
