package com.smartcity.dao;

import com.smartcity.model.SmartDevice;
import com.smartcity.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class SensorDAO {

    public void saveSensor(SmartDevice device, String type, double currentReading) {
        String sql = "INSERT INTO sensors (id, sensor_type, location, battery, reading) " +
                     "VALUES (?, ?, ST_GeomFromText(?), ?, ?) " +
                     "ON DUPLICATE KEY UPDATE reading = VALUES(reading), battery = VALUES(battery)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, device.getId());
            pstmt.setString(2, type);
            
           
            String wktPoint = String.format("POINT(%f %f)", 
                               device.getLocation().getLongitude(), 
                               device.getLocation().getLatitude());
            
            pstmt.setString(3, wktPoint);
            pstmt.setDouble(4, 100.0); // Full battery
            pstmt.setDouble(5, currentReading);

            pstmt.executeUpdate();
            System.out.println("SUCCESS: Sensor [" + device.getId() + "] data saved to MySQL!");

        } catch (Exception e) {
            System.out.println("Error saving to Database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    
    public void deleteSensor(String id) {
        String sql = "DELETE FROM sensors WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, id);
            pstmt.executeUpdate();
            System.out.println(" Decommissioned Sensor: " + id);
            
        } catch (Exception e) {
            System.out.println("Error deleting sensor: " + e.getMessage());
            e.printStackTrace();
        }
    }

    
    public String getSummaryStats() {
        String sql = "SELECT COUNT(*) as total, IFNULL(AVG(reading), 0) as average, " +
                     "SUM(CASE WHEN reading > 100 THEN 1 ELSE 0 END) as alerts FROM sensors";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int total = rs.getInt("total");
                double avg = rs.getDouble("average");
                int alerts = rs.getInt("alerts");

                
                return String.format("{\"total\":%d, \"avg\":%.2f, \"alerts\":%d}", total, avg, alerts);
            }
        } catch (Exception e) {
            System.out.println("Error calculating stats: " + e.getMessage());
        }
        return "{\"total\":0, \"avg\":0, \"alerts\":0}";
    }
}