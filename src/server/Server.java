package server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class Server {

    private static final int PORT = 9999;
    private static final int BUFFER_SIZE = 1024;
    private static final String MUSIC_DIR = "musica";

    public static void main(String[] args) {
        MP3Manager mp3Manager = new MP3Manager(MUSIC_DIR);

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            System.out.println("Server UDP in ascolto sulla porta " + PORT + "...");

            byte[] buffer = new byte[BUFFER_SIZE];

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String requestedFile = new String(packet.getData(), 0, packet.getLength()).trim();
                System.out.println("Richiesta ricevuta da " + packet.getAddress() + ":" + packet.getPort() + " -> " + requestedFile);

                ClientHandler handler = new ClientHandler(
                        socket,
                        packet.getAddress(),
                        packet.getPort(),
                        requestedFile,
                        mp3Manager
                );

                new Thread(handler).start();
            }

        } catch (Exception e) {
            System.err.println("Errore nel server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
