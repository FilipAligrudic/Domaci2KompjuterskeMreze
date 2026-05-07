import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


public class TcpClient {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5000;

    public static void main(String[] args) {
        int messageCount = 5;
        if (args.length > 0) {
            messageCount = Integer.parseInt(args[0]);
        }

        int sentCount = 0;
        int ackCount = 0;
        boolean acknowledgementsOk = true;

        System.out.println("TCP Client se povezuje na " + HOST + ":" + PORT);

        try (
            Socket socket = new Socket(HOST, PORT);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            for (int i = 1; i <= messageCount; i++) {
                String message = "TCP-" + i;
                out.println(message);
                sentCount++;
                System.out.println("Poslato: " + message);

                String response = in.readLine();
                System.out.println("Odgovor servera: " + response);

                if (("ACK-" + message).equals(response)) {
                    ackCount++;
                } else {
                    acknowledgementsOk = false;
                }
            }

            out.println("END");
            String finalResponse = in.readLine();
            System.out.println("Završni odgovor servera: " + finalResponse);

            System.out.println("\n--- TCP Client statistika ---");
            System.out.println("Poslatih poruka: " + sentCount);
            System.out.println("Primljenih ACK odgovora: " + ackCount);
            System.out.println("ACK odgovori ispravni: " + (acknowledgementsOk ? "DA" : "NE"));

        } catch (Exception e) {
            System.out.println("Greška na TCP klijentu: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
