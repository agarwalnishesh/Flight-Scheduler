package com.flightscheduling.model;

import java.util.Objects;

/**
 * Represents an airport in the flight scheduling system
 */
public class Airport {
    private String iataCode;
    private String name;
    private String city;
    private String country;
    private double latitude;
    private double longitude;
    private int maxGates;
    private boolean isHub;
    private String timezone;
    
    public Airport(String iataCode, String name, String city, String country, 
                   double latitude, double longitude, int maxGates, boolean isHub, String timezone) {
        this.iataCode = iataCode;
        this.name = name;
        this.city = city;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.maxGates = maxGates;
        this.isHub = isHub;
        this.timezone = timezone;
    }
    
    /**
     * Calculate distance to another airport using Haversine formula
     */
    public double distanceTo(Airport other) {
        final int R = 6371; // Radius of the earth in km
        
        double latDistance = Math.toRadians(other.latitude - this.latitude);
        double lonDistance = Math.toRadians(other.longitude - this.longitude);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(this.latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c; // Distance in km
    }
    
    /**
     * Estimate flight time to another airport (including taxi, takeoff, landing time)
     */
    public int estimateFlightTimeMinutes(Airport destination) {
        double distance = distanceTo(destination);
        
        // Average commercial aircraft speed: 900 km/h
        // Add 30 minutes for taxi, takeoff, and landing procedures
        return (int) Math.round((distance / 900.0) * 60) + 30;
    }
    
    // Getters and Setters
    public String getIataCode() { return iataCode; }
    public void setIataCode(String iataCode) { this.iataCode = iataCode; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    
    public int getMaxGates() { return maxGates; }
    public void setMaxGates(int maxGates) { this.maxGates = maxGates; }
    
    public boolean isHub() { return isHub; }
    public void setHub(boolean hub) { isHub = hub; }
    
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Airport airport = (Airport) o;
        return Objects.equals(iataCode, airport.iataCode);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(iataCode);
    }
    
    @Override
    public String toString() {
        return String.format("%s (%s) - %s, %s", name, iataCode, city, country);
    }
}

