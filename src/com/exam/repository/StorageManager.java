package com.exam.repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Low-level storage utility handling Java Object Serialization (ObjectOutputStream / ObjectInputStream).
 */
public class StorageManager {

    private final String dataDirectory;

    public StorageManager(String dataDirectory) {
        this.dataDirectory = dataDirectory;
        ensureDirectoryExists();
    }

    private void ensureDirectoryExists() {
        try {
            Path path = Paths.get(dataDirectory);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not create data directory: " + e.getMessage());
        }
    }

    /**
     * Serializes an object to the specified file.
     */
    public synchronized <T extends Serializable> boolean saveToFile(String fileName, T object) {
        Path filePath = Paths.get(dataDirectory, fileName);
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(filePath)))) {
            oos.writeObject(object);
            return true;
        } catch (IOException e) {
            System.err.println("Error saving data to " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Deserializes an object from the specified file.
     */
    @SuppressWarnings("unchecked")
    public synchronized <T extends Serializable> T loadFromFile(String fileName) {
        Path filePath = Paths.get(dataDirectory, fileName);
        if (!Files.exists(filePath)) {
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(filePath)))) {
            return (T) ois.readObject();
        } catch (FileNotFoundException e) {
            return null;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data from " + fileName + ": " + e.getMessage());
            return null;
        }
    }
}
