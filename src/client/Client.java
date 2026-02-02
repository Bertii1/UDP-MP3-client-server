package client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Client {

    private static final int BUFFER_SIZE = 65000;
    private static final int TIMEOUT_MS = 10000;
    private static final String DOWNLOADS_DIR = "downloads";

    private final DatagramSocket socket;
    private final InetAddress serverAddress;
    private final int serverPort;

    private byte[] receivedFile;
    private String currentFileName;

    public Client(String serverHost, int serverPort) throws IOException {
        this.socket = new DatagramSocket();
        this.socket.setSoTimeout(TIMEOUT_MS);
        this.serverAddress = InetAddress.getByName(serverHost);
        this.serverPort = serverPort;
    }

    public void sendSongRequest(String songName) throws IOException {
        this.currentFileName = songName;
        byte[] data = songName.getBytes();
        DatagramPacket packet = new DatagramPacket(data, data.length, serverAddress, serverPort);
        socket.send(packet);
        System.out.println("Richiesta inviata: " + songName);
    }

    public boolean receiveMP3() throws IOException {
        // Ricevi la risposta iniziale
        byte[] buffer = new byte[BUFFER_SIZE];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet);

        String response = new String(packet.getData(), 0, packet.getLength());

        if (response.startsWith("ERROR:")) {
            System.out.println("Errore dal server: " + response.substring(6));
            return false;
        }

        if (!response.startsWith("OK:")) {
            System.out.println("Risposta inattesa dal server: " + response);
            return false;
        }

        // Parse header: OK:<dimensione>:<num_chunks>
        String[] parts = response.split(":");
        int fileSize = Integer.parseInt(parts[1]);
        int totalChunks = Integer.parseInt(parts[2]);
        System.out.println("File trovato: " + fileSize + " byte, " + totalChunks + " chunk");

        receivedFile = new byte[fileSize];
        int chunksReceived = 0;

        while (chunksReceived < totalChunks) {
            packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);

            String check = new String(packet.getData(), 0, packet.getLength());
            if (check.equals("END")) {
                break;
            }

            // Primi 4 byte = indice chunk, resto = dati
            int chunkIndex = ByteBuffer.wrap(packet.getData(), 0, 4).getInt();
            int dataLength = packet.getLength() - 4;
            int offset = chunkIndex * 60000;

            System.arraycopy(packet.getData(), 4, receivedFile, offset, dataLength);
            chunksReceived++;
            System.out.print("\rChunk ricevuti: " + chunksReceived + "/" + totalChunks);
        }

        // Ricevi END se non già ricevuto nel loop
        if (chunksReceived == totalChunks) {
            packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);
        }

        System.out.println("\nTrasferimento completato.");
        return true;
    }

    public void saveFile() throws IOException {
        Path downloadsDir = Paths.get(DOWNLOADS_DIR);
        if (!Files.exists(downloadsDir)) {
            Files.createDirectories(downloadsDir);
        }

        Path outputPath = downloadsDir.resolve(currentFileName);
        Files.write(outputPath, receivedFile);
        System.out.println("File salvato in: " + outputPath.toAbsolutePath());
    }

    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}
