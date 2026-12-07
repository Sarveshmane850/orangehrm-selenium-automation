package com.sarveshmane.orangehrm.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;

/** Loads data-driven test cases from JSON files under src/test/resources/testdata. */
public final class JsonDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonDataReader() {
    }

    public static List<Map<String, String>> readList(String resourcePath) {
        try (InputStream in = JsonDataReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalArgumentException("Test data file not found: " + resourcePath);
            }
            return MAPPER.readValue(in, new TypeReference<List<Map<String, String>>>() { });
        } catch (IOException e) {
            throw new UncheckedIOException("Could not parse " + resourcePath, e);
        }
    }

    /** Converts a list of rows into the Object[][] shape a TestNG DataProvider expects. */
    public static Object[][] asDataProvider(String resourcePath) {
        List<Map<String, String>> rows = readList(resourcePath);
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            data[i][0] = rows.get(i);
        }
        return data;
    }
}
