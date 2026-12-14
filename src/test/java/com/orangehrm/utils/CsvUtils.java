package com.orangehrm.utils;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CsvUtils {

    public static Iterator<Object[]> readCsvData(String filePath) throws IOException, CsvException {
        List<Object[]> testData = new ArrayList<>();
        try (InputStream stream = openCsvStream(filePath);
             CSVReader reader = new CSVReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            List<String[]> rows = reader.readAll();
            // Skip the header row (index 0)
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                if (row.length >= 3 && !row[0].isBlank()) {
                    testData.add(new Object[]{row[0].trim(), row[1].trim(), row[2].trim()});
                }
            }
        }
        return testData.iterator();
    }

    private static InputStream openCsvStream(String filePath) throws FileNotFoundException {
        File file = new File(filePath);
        if (file.exists()) {
            return new FileInputStream(file);
        }

        String normalized = filePath.replace("\\", "/");
        ClassLoader classLoader = CsvUtils.class.getClassLoader();
        InputStream resourceStream = classLoader.getResourceAsStream(normalized);
        if (resourceStream == null && normalized.startsWith("src/test/resources/")) {
            resourceStream = classLoader.getResourceAsStream(normalized.substring("src/test/resources/".length()));
        }
        if (resourceStream == null) {
            throw new FileNotFoundException("CSV test data file not found on filesystem or classpath: " + filePath);
        }
        return resourceStream;
    }
}
