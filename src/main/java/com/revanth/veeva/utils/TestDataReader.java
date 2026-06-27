package com.revanth.veeva.utils;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.InputStream;
import java.io.InputStreamReader;

public class TestDataReader {

    private static final JsonObject testData;

    static {
        try (InputStream is = TestDataReader.class.getClassLoader()
                .getResourceAsStream("testdata/testdata.json");
             InputStreamReader reader = new InputStreamReader(is)) {
            testData = new Gson().fromJson(reader, JsonObject.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load testdata.json", e);
        }
    }

    public static JsonObject getSection(String key) {
        return testData.getAsJsonObject(key);
    }

    public static int getInt(String section, String key) {
        return testData.getAsJsonObject(section).get(key).getAsInt();
    }

    public static String getString(String section, String key) {
        return testData.getAsJsonObject(section).get(key).getAsString();
    }

    public static JsonArray getArray(String section, String key) {
        return testData.getAsJsonObject(section).getAsJsonArray(key);
    }
}
