package com.airtribe.meditrack.util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public final class CSVUtil {

    private CSVUtil() {}

    public static List<String[]> read(String filePath) {
        List<String[]> rows = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return rows;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Simple split on comma
                rows.add(line.split(","));
            }
        } catch (IOException e) {
            System.err.println("Error reading CSV " + filePath + ": " + e.getMessage());
        }
        return rows;
    }

    public static void write(String filePath, List<String> lines) {
        File file = new File(filePath);
        // ensure parent dirs exist
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing CSV " + filePath + ": " + e.getMessage());
        }
    }
}