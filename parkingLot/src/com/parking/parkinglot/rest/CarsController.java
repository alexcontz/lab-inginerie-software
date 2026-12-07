package com.parking.parkinglot.rest;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.ejb.CarsBean;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/cars")
@Produces(MediaType.APPLICATION_JSON)
public class CarsController {
    @Inject
    CarsBean carsBean;

    @GET
    @RolesAllowed("READ_CARS")
    public List<CarDto> getCars() {
        return carsBean.findAllCars();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed("READ_CARS")
    public Response getCar(@PathParam("id") Long id) {
        if (id == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        CarDto car = carsBean.findById(id);
        return car == null
                ? Response.status(Response.Status.NOT_FOUND).build()
                : Response.ok(car).build();
    }
}
