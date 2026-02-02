package server;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class MP3Manager {

    private final Path musicDir;

    public MP3Manager(String musicDirPath) {
        this.musicDir = Paths.get(musicDirPath);
    }

    public boolean fileExists(String name) {
        File file = musicDir.resolve(name).toFile();
        return file.exists() && file.isFile();
    }

    public byte[] loadMP3(String name) throws IOException {
        Path filePath = musicDir.resolve(name);
        return Files.readAllBytes(filePath);
    }
}
