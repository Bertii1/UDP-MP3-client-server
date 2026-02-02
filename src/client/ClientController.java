package client;

import java.util.Scanner;

public class ClientController {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9999;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Client MP3 su UDP ===");
        System.out.print("Inserisci il nome del file MP3 da scaricare: ");
        String songName = scanner.nextLine().trim();

        if (songName.isEmpty()) {
            System.out.println("Nome file non valido.");
            return;
        }

        Client client = null;
        try {
            client = new Client(SERVER_HOST, SERVER_PORT);
            client.sendSongRequest(songName);

            if (client.receiveMP3()) {
                client.saveFile();
            }

        } catch (java.net.SocketTimeoutException e) {
            System.err.println("Timeout: il server non ha risposto.");
        } catch (Exception e) {
            System.err.println("Errore: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (client != null) {
                client.close();
            }
        }
    }
}
