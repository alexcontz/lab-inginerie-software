package com.parking.parkinglot.common;

public class CarDto {
    private Long id;
    private String licensePlate;
    private String parkingSpot;
    private String ownerName;
    private boolean photoAvailable;

    public CarDto(Long id, String licensePlate, String parkingSpot, String ownerName) {
        this(id, licensePlate, parkingSpot, ownerName, false);
    }

    public CarDto(Long id, String licensePlate, String parkingSpot, String ownerName, boolean photoAvailable) {
        this.id = id;
        this.licensePlate = licensePlate;
        this.parkingSpot = parkingSpot;
        this.ownerName = ownerName;
        this.photoAvailable = photoAvailable;
    }

    public Long getId() {
        return id;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getParkingSpot() {
        return parkingSpot;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public boolean isPhotoAvailable() {
        return photoAvailable;
    }
}
