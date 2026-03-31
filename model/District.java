package com.smartcity.model;
import java.util.List;

public class District {
    private String name;
    private List<Point> boundary; // List of points forming a closed polygon

    public District(String name, List<Point> boundary) {
        this.name = name;
        this.boundary = boundary;
    }

    // Geofencing Logic: Point-in-Polygon (Ray Casting)
    public boolean contains(Point p) {
        boolean result = false;
        int j = boundary.size() - 1;
        for (int i = 0; i < boundary.size(); i++) {
            if (boundary.get(i).getLongitude() < p.getLongitude() && boundary.get(j).getLongitude() >= p.getLongitude()
            || boundary.get(j).getLongitude() < p.getLongitude() && boundary.get(i).getLongitude() >= p.getLongitude()) {
                if (boundary.get(i).getLatitude() + (p.getLongitude() - boundary.get(i).getLongitude()) /
                   (boundary.get(j).getLongitude() - boundary.get(i).getLongitude()) * 
                   (boundary.get(j).getLatitude() - boundary.get(i).getLatitude()) < p.getLatitude()) {
                    result = !result;
                }
            }
            j = i;
        }
        return result;
    }

    public String getName() { return name; }
}