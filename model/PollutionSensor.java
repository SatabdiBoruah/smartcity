package com.smartcity.model;

public class PollutionSensor extends SmartDevice {
    private double co2Level; // Measured in ppm 

    public PollutionSensor(String id, Point location) {
        super(id, location);
        this.co2Level = 0.0;
    }

    @Override
    public void processReading(double value) {
        this.co2Level = value;
        System.out.println("Air Quality Update [" + id + "]: CO2 Level is " + co2Level + " ppm");
    }

    public double getCo2Level() { return co2Level; }
}