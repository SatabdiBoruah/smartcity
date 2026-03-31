package com.smartcity.model;

public class TrafficSensor extends SmartDevice {
    private int vehicleCount;

    public TrafficSensor(String id, Point location) {
        super(id, location); 
        this.vehicleCount = 0;
    }

    @Override
    public void processReading(double value) {
        // For a traffic sensor, the reading is the number of cars detected
        this.vehicleCount += (int) value;
        System.out.println("Traffic Update [" + id + "]: Total vehicles now " + vehicleCount);
    }

    public int getVehicleCount() {
        return vehicleCount;
    }
}