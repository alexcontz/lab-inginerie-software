package com.parking.parkinglot.ejb;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.common.CarPhotoDto;
import com.parking.parkinglot.entities.Car;
import com.parking.parkinglot.entities.CarPhoto;
import com.parking.parkinglot.entities.User;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class CarsBean {

    private static final Logger LOG = Logger.getLogger(CarsBean.class.getName());

    @PersistenceContext
    EntityManager entityManager;

    public List<CarDto> findAllCars() {
        LOG.info("findAllCars");
        try {
            TypedQuery<Car> typedQuery = entityManager.createQuery(
                    "SELECT c FROM Car c LEFT JOIN FETCH c.photo", Car.class);
            List<Car> cars = typedQuery.getResultList();
            return copyCarsToDto(cars);
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    private List<CarDto> copyCarsToDto(List<Car> cars) {
        List<CarDto> carDtoList = new ArrayList<>();
        for (Car car : cars) {
            CarDto carDto = new CarDto(
                    car.getId(),
                    car.getLicensePlate(),
                    car.getParkingSpot(),
                    car.getOwner().getUsername(),
                    car.getPhoto() != null
            );
            carDtoList.add(carDto);
        }
        return carDtoList;
    }

    public void createCar(String licensePlate, String parkingSpot, Long userId) {
        LOG.info("createCar");

        Car car = new Car();
        car.setLicensePlate(licensePlate);
        car.setParkingSpot(parkingSpot);

        User user = entityManager.find(User.class, userId);
        if (user == null) {
            throw new IllegalArgumentException("Owner not found");
        }
        user.getCars().add(car);
        car.setOwner(user);

        entityManager.persist(car);
    }

    public CarDto findById(Long carId) {
        LOG.info("findById");
        Car car = entityManager.createQuery(
                        "SELECT c FROM Car c LEFT JOIN FETCH c.photo WHERE c.id = :id", Car.class)
                .setParameter("id", carId)
                .getResultStream()
                .findFirst()
                .orElse(null);
        if (car == null) {
            return null;
        }
        return new CarDto(
                car.getId(),
                car.getLicensePlate(),
                car.getParkingSpot(),
                car.getOwner().getUsername(),
                car.getPhoto() != null
        );
    }

    public void addPhotoToCar(Long carId, String filename, String fileType, byte[] fileContent) {
        Car car = entityManager.createQuery(
                        "SELECT c FROM Car c LEFT JOIN FETCH c.photo WHERE c.id = :id", Car.class)
                .setParameter("id", carId)
                .getResultStream()
                .findFirst()
                .orElse(null);
        if (car == null) {
            throw new IllegalArgumentException("Car not found");
        }
        CarPhoto photo = car.getPhoto();
        if (photo == null) {
            photo = new CarPhoto();
            photo.setCar(car);
            car.setPhoto(photo);
            entityManager.persist(photo);
        }
        photo.setFilename(filename);
        photo.setFileType(fileType);
        photo.setFileContent(fileContent);
    }

    public CarPhotoDto findPhotoByCarId(Long carId) {
        CarPhoto photo = entityManager.createQuery(
                        "SELECT p FROM CarPhoto p WHERE p.car.id = :carId", CarPhoto.class)
                .setParameter("carId", carId)
                .getResultStream()
                .findFirst()
                .orElse(null);
        return photo == null ? null : new CarPhotoDto(
                photo.getId(), photo.getFilename(), photo.getFileType(), photo.getFileContent());
    }

    public void updateCar(Long carId, String licensePlate, String parkingSpot, Long userId) {
        LOG.info("updateCar");

        Car car = entityManager.find(Car.class, carId);
        if (car == null) {
            throw new IllegalArgumentException("Car not found");
        }
        car.setLicensePlate(licensePlate);
        car.setParkingSpot(parkingSpot);

        // remove this car from the old owner
        User oldUser = car.getOwner();
        oldUser.getCars().remove(car);

        // add the car to its new owner
        User user = entityManager.find(User.class, userId);
        if (user == null) {
            throw new IllegalArgumentException("Owner not found");
        }
        user.getCars().add(car);
        car.setOwner(user);
    }

    public void deleteCarsByIds(Collection<Long> carIds) {
        LOG.info("deleteCarsByIds");

        for (Long carId : carIds) {
            Car car = entityManager.find(Car.class, carId);
            if (car != null) {
                entityManager.remove(car);
            }
        }
    }
}
