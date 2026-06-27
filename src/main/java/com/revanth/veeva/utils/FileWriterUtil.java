package com.revanth.veeva.utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class FileWriterUtil {

    private static final String OUTPUT_DIR = "test-output/data/";

    public static String writeToTextFile(String fileName, List<String> lines) {
        String filePath = OUTPUT_DIR + fileName;
        try {
            Files.createDirectories(Paths.get(OUTPUT_DIR));
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
            Log.logger.info("Text file written: {}", filePath);
        } catch (IOException e) {
            Log.logger.error("Error writing text file: {}", filePath, e);
        }
        return filePath;
    }

    public static String writeToCsvFile(String fileName, List<String[]> rows) {
        String filePath = OUTPUT_DIR + fileName;
        try {
            Files.createDirectories(Paths.get(OUTPUT_DIR));
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
                for (String[] row : rows) {
                    // Escape commas inside fields
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < row.length; i++) {
                        String cell = row[i] == null ? "" : row[i].replace("\"", "\"\"");
                        sb.append("\"").append(cell).append("\"");
                        if (i < row.length - 1) sb.append(",");
                    }
                    writer.write(sb.toString());
                    writer.newLine();
                }
            }
            Log.logger.info("CSV file written: {}", filePath);
        } catch (IOException e) {
            Log.logger.error("Error writing CSV file: {}", filePath, e);
        }
        return filePath;
    }

    public static String readFileContent(String filePath) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            Log.logger.error("Error reading file: {}", filePath, e);
        }
        return sb.toString();
    }
}
