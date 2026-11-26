package com.hemotrack.storage;

import com.hemotrack.model.HemoTrackException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * Local CSV/text file storage implementation of DataStorage.
 */
public class FileManager implements DataStorage {
    private static final String[] DATA_FILES = {
        "users.csv",
        "donors.csv",
        "donations.csv",
        "blood_units.csv",
        "hospitals.csv",
        "blood_requests.csv"
    };

    private final Path dataDirectory;

    public FileManager() {
        this("data");
    }

    public FileManager(String dataDirectoryPath) {
        this.dataDirectory = Paths.get(dataDirectoryPath);
    }

    @Override
    public void initializeStorage() throws HemoTrackException {
        try {
            if (!Files.exists(dataDirectory)) {
                Files.createDirectories(dataDirectory);
            }
            for (String fileName : DATA_FILES) {
                Path filePath = dataDirectory.resolve(fileName);
                if (!Files.exists(filePath)) {
                    Files.createFile(filePath);
                }
            }
        } catch (IOException e) {
            throw new HemoTrackException(
                    "Failed to initialize data storage folder: " + e.getMessage(), e);
        }
    }

    @Override
    public ArrayList<String> loadLines(String fileName) throws HemoTrackException {
        ArrayList<String> lines = new ArrayList<>();
        Path filePath = dataDirectory.resolve(fileName);
        try {
            if (!Files.exists(dataDirectory)) {
                Files.createDirectories(dataDirectory);
            }
            if (!Files.exists(filePath)) {
                Files.createFile(filePath);
                return lines;
            }
            try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.trim().isEmpty()) {
                        lines.add(line);
                    }
                }
            }
            return lines;
        } catch (IOException e) {
            throw new HemoTrackException(
                    "Failed to read file '" + fileName + "': " + e.getMessage(), e);
        }
    }

    @Override
    public void saveLines(String fileName, ArrayList<String> lines) throws HemoTrackException {
        Path filePath = dataDirectory.resolve(fileName);
        try {
            if (!Files.exists(dataDirectory)) {
                Files.createDirectories(dataDirectory);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new HemoTrackException(
                    "Failed to save file '" + fileName + "': " + e.getMessage(), e);
        }
    }

    @Override
    public boolean fileExists(String fileName) {
        return Files.exists(dataDirectory.resolve(fileName));
    }

    public String getDataDirectoryPath() {
        return dataDirectory.toAbsolutePath().toString();
    }

    /**
     * Escapes fields for safe CSV storage (handles commas, quotes, and newlines).
     */
    public static String toCsvRow(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            String value = (fields[i] == null) ? "" : fields[i];
            boolean needsQuotes = value.contains(",") || value.contains("\"")
                    || value.contains("\n") || value.contains("\r");
            if (needsQuotes) {
                sb.append('"').append(value.replace("\"", "\"\"")).append('"');
            } else {
                sb.append(value);
            }
        }
        return sb.toString();
    }

    /**
     * Parses a CSV row back into fields, respecting quoted values.
     */
    public static ArrayList<String> parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        if (line == null) {
            return fields;
        }
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
