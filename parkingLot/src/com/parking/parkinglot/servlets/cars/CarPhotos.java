package com.parking.parkinglot.servlets.cars;

import com.parking.parkinglot.common.CarPhotoDto;
import com.parking.parkinglot.common.IdParser;
import com.parking.parkinglot.ejb.CarsBean;
import jakarta.annotation.security.DeclareRoles;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@DeclareRoles("READ_CARS")
@ServletSecurity(@HttpConstraint(rolesAllowed = "READ_CARS"))
@WebServlet(name = "CarPhotos", value = "/CarPhotos")
public class CarPhotos extends HttpServlet {

    @Inject
    CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long carId = IdParser.parseId(request.getParameter("id"), response, "Invalid car id");
        if (carId == null) {
            return;
        }
        CarPhotoDto photo = carsBean.findPhotoByCarId(carId);
        if (photo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType(photo.getFileType());
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Content-Disposition", "inline; filename=\"car-photo\"");
        response.setContentLength(photo.getFileContent().length);
        response.getOutputStream().write(photo.getFileContent());
    }
}
