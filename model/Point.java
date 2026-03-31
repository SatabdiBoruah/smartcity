package com.smartcity.model;

public class Point {
    private double latitude;
    private double longitude;

    // Constructor
    public Point(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    // The Geospatial Logic: Haversine Formula
    // Calculates the distance between two points in Kilometers
    public double distanceTo(Point other) {
        final int R = 6371; // Radius of the earth

        double latDistance = Math.toRadians(other.latitude - this.latitude);
        double lonDistance = Math.toRadians(other.longitude - this.longitude);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(this.latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c; 
    }

    @Override
    public String toString() {
        return "(" + latitude + ", " + longitude + ")";
    }
}