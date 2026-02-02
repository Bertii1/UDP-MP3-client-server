package server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;

public class ClientHandler implements Runnable {

    private static final int CHUNK_DATA_SIZE = 60000;

    private final DatagramSocket socket;
    private final InetAddress clientAddress;
    private final int clientPort;
    private final String requestedFile;
    private final MP3Manager mp3Manager;

    public ClientHandler(DatagramSocket socket, InetAddress clientAddress, int clientPort,
                          String requestedFile, MP3Manager mp3Manager) {
        this.socket = socket;
        this.clientAddress = clientAddress;
        this.clientPort = clientPort;
        this.requestedFile = requestedFile;
        this.mp3Manager = mp3Manager;
    }

    @Override
    public void run() {
        try {
            if (!mp3Manager.fileExists(requestedFile)) {
                sendMessage("ERROR:File non trovato");
                System.out.println("File non trovato: " + requestedFile);
                return;
            }

            byte[] fileData = mp3Manager.loadMP3(requestedFile);
            int totalChunks = (int) Math.ceil((double) fileData.length / CHUNK_DATA_SIZE);

            // Invia header: OK:<dimensione>:<num_chunks>
            String header = "OK:" + fileData.length + ":" + totalChunks;
            sendMessage(header);
            System.out.println("Invio file: " + requestedFile + " (" + fileData.length + " byte, " + totalChunks + " chunk)");

            // Invia i chunk
            for (int i = 0; i < totalChunks; i++) {
                int offset = i * CHUNK_DATA_SIZE;
                int length = Math.min(CHUNK_DATA_SIZE, fileData.length - offset);

                // 4 byte per l'indice + dati
                byte[] chunkPacket = new byte[4 + length];
                ByteBuffer.wrap(chunkPacket).putInt(i);
                System.arraycopy(fileData, offset, chunkPacket, 4, length);

                DatagramPacket packet = new DatagramPacket(chunkPacket, chunkPacket.length, clientAddress, clientPort);
                socket.send(packet);
            }

            // Invia segnale di fine
            sendMessage("END");
            System.out.println("Trasferimento completato: " + requestedFile);

        } catch (IOException e) {
            System.err.println("Errore durante l'invio del file: " + e.getMessage());
        }
    }

    private void sendMessage(String message) throws IOException {
        byte[] data = message.getBytes();
        DatagramPacket packet = new DatagramPacket(data, data.length, clientAddress, clientPort);
        socket.send(packet);
    }
}
