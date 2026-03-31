package com.smartcity.model;

public abstract class SmartDevice {
    protected String id;
    protected Point location;
    protected double batteryLevel;

    public SmartDevice(String id, Point location) {
        this.id = id;
        this.location = location;
        this.batteryLevel = 100.0; 
    }

    // Abstract method: Every sensor must define what it does with its data
    public abstract void processReading(double value);

    // Common method for all devices
    public void reportStatus() {
        System.out.println("Device " + id + " at " + location + " - Battery: " + batteryLevel + "%");
    }

    // Getters
    public String getId() { return id; }
    public Point getLocation() { return location; }
}