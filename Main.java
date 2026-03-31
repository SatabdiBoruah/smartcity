package com.smartcity;

import com.smartcity.util.CityWebServer;
import com.smartcity.util.DBConnection;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("--- Starting Smart City App ---");
            
            // 1. Start the Background Simulator Thread
            startValueSimulator();

            // 2. Start the Web Server
            CityWebServer.startServer();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void startValueSimulator() {
        Thread simulator = new Thread(() -> {
            Random rand = new Random();
            System.out.println(" Background Simulator Started...");
            
            while (true) {
                try {
                    // Update all sensors with a random reading between 0 and 200 every 5 seconds
                    String sql = "UPDATE sensors SET reading = " + rand.nextInt(200);
                    
                    try (Connection conn = DBConnection.getConnection();
                         Statement stmt = conn.createStatement()) {
                        stmt.executeUpdate(sql);
                    }
                    
                    // Wait 5 seconds before next update
                    Thread.sleep(5000); 
                    
                } catch (Exception e) {
                    System.err.println("Simulator Error: " + e.getMessage());
                }
            }
        });
        simulator.setDaemon(true); 
        simulator.start();
    }
}