package io;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.LocationNode;

import java.io.InputStream;
import java.util.List;

public class LocationLoader {

    public static List<LocationNode> loadLocations(String resourcePath) {
        try (InputStream inputStream = LocationLoader.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Resource not found: " + resourcePath);
            }

            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(inputStream, new TypeReference<List<LocationNode>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to load locations from " + resourcePath, e);
        }
    }
}