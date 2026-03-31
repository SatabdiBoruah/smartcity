package com.smartcity.util;

import java.io.FileWriter;
import java.sql.*;

public class GeoExporter {
    public static void exportSensorsToGeoJSON(String filename) {
        String sql = "SELECT id, sensor_type, ST_X(location) as lon, ST_Y(location) as lat, reading FROM sensors";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql);
             FileWriter writer = new FileWriter(filename)) {

            writer.write("{\n\"type\": \"FeatureCollection\",\n\"features\": [\n");
            
            boolean first = true;
            while (rs.next()) {
                if (!first) writer.write(",\n");
                String feature = String.format(
                    "{\"type\": \"Feature\", \"properties\": {\"id\": \"%s\", \"type\": \"%s\", \"reading\": %f}, " +
                    "\"geometry\": {\"type\": \"Point\", \"coordinates\": [%f, %f]}}",
                    rs.getString("id"), rs.getString("sensor_type"), rs.getDouble("reading"),
                    rs.getDouble("lon"), rs.getDouble("lat")
                );
                writer.write(feature);
                first = false;
            }
            writer.write("\n]\n}");
            System.out.println("GeoJSON exported to: " + filename);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}