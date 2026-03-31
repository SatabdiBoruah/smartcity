package com.smartcity.util;

import com.smartcity.dao.SensorDAO;
import com.smartcity.model.Point;
import com.smartcity.model.TrafficSensor;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CityWebServer {

    public static void startServer() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // 1. ROUTE: Serve the Dashboard (Smartcity.html)
        server.createContext("/", exchange -> {
            try {
                File htmlFile = new File("Smartcity.html");
                if (htmlFile.exists()) {
                    byte[] response = Files.readAllBytes(htmlFile.toPath());
                    exchange.getResponseHeaders().set("Content-Type", "text/html");
                    sendResponse(exchange, 200, response);
                } else {
                    System.out.println(" ERROR: Smartcity.html not found in " + System.getProperty("user.dir"));
                    sendResponse(exchange, 404, "Dashboard file not found!");
                }
            } catch (Exception e) { e.printStackTrace(); }
            finally { exchange.close(); }
        });

        // 2. ROUTE: Send Sensor GeoJSON
        server.createContext("/api/sensors", exchange -> {
            try {
                // Generate fresh GeoJSON from Database
                GeoExporter.exportSensorsToGeoJSON("city_map.geojson");
                File jsonFile = new File("city_map.geojson");
                byte[] response = Files.readAllBytes(jsonFile.toPath());
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                sendResponse(exchange, 200, response);
            } catch (Exception e) { e.printStackTrace(); }
            finally { exchange.close(); }
        });

        // 3. ROUTE: Send Analytics Stats (Sidebar)
        server.createContext("/api/stats", exchange -> {
            try {
                SensorDAO dao = new SensorDAO();
                String statsJson = dao.getSummaryStats();
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                sendResponse(exchange, 200, statsJson);
            } catch (Exception e) { e.printStackTrace(); }
            finally { exchange.close(); }
        });

        // 4. ROUTE: Add New Sensor (POST)
        server.createContext("/api/add", exchange -> {
            try (InputStream is = exchange.getRequestBody();
                 Scanner s = new Scanner(is).useDelimiter("\\A")) {
                
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    String json = s.hasNext() ? s.next() : "";
                    System.out.println("📥 Data Received: " + json);                    // Extract values including the new 'reading' field
                    String id = extractValue(json, "id");
                    String type = extractValue(json, "type");
                    double lat = Double.parseDouble(extractValue(json, "lat"));
                    double lon = Double.parseDouble(extractValue(json, "lon"));
                    double reading = Double.parseDouble(extractValue(json, "reading")); // UPDATED

                    // Create OOP Objects
                    Point location = new Point(lat, lon);
                    TrafficSensor device = new TrafficSensor(id, location);
                    
                    // Save to MySQL with the actual reading value
                    new SensorDAO().saveSensor(device, type, reading);
                    
                    sendResponse(exchange, 200, "Added");
                }
            } catch (Exception e) {
                System.err.println(" API Error (Add): " + e.getMessage());
            } finally {
                exchange.close();
            }
        });

        // 5. ROUTE: Delete Sensor (POST)
        server.createContext("/api/delete", exchange -> {
            try (InputStream is = exchange.getRequestBody();
                 Scanner s = new Scanner(is).useDelimiter("\\A")) {
                
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    String id = s.hasNext() ? s.next() : "";
                    System.out.println("Deleting Sensor: " + id);
                    new SensorDAO().deleteSensor(id);
                    sendResponse(exchange, 200, "Deleted");
                }
            } catch (Exception e) { e.printStackTrace(); }
            finally { exchange.close(); }
        });

        server.start();
        System.out.println(" Smart City Dashboard is LIVE at http://localhost:8080");
    }

    // Helper: Parse JSON values using Regex (Works for both strings and numbers)
    private static String extractValue(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\":\\s*\"?([^\",}]+)\"?");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "0";
    }

    // Helper: Send HTTP Response safely
    private static void sendResponse(HttpExchange exchange, int statusCode, Object content) {
        try {
            byte[] response = (content instanceof String) ? ((String) content).getBytes() : (byte[]) content;
            exchange.sendResponseHeaders(statusCode, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        } catch (Exception e) {
            System.err.println("Error sending HTTP response: " + e.getMessage());
        }
    }
}