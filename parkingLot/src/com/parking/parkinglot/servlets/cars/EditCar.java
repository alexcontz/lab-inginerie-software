package com.parking.parkinglot.servlets.cars;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.common.IdParser;
import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.ejb.CarsBean;
import com.parking.parkinglot.ejb.UsersBean;
import jakarta.annotation.security.DeclareRoles;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.util.List;

@DeclareRoles({"WRITE_CARS"})
@ServletSecurity(value = @HttpConstraint(rolesAllowed = {"WRITE_CARS"}))
@WebServlet(name = "EditCar", value = "/EditCar")
public class EditCar extends HttpServlet {

    @Inject
    UsersBean usersBean;

    @Inject
    CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<UserDto> users = usersBean.findAllUsers();
        request.setAttribute("users", users);

        Long carId = IdParser.parseId(request.getParameter("id"), response, "Invalid car or owner id");
        if (carId == null) {
            return;
        }
        CarDto car = carsBean.findById(carId);
        if (car == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("car", car);

        request.getRequestDispatcher("/WEB-INF/pages/cars/editCar.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String licensePlate = request.getParameter("license_plate");
        String parkingSpot = request.getParameter("parking_spot");
        Long userId = IdParser.parseId(request.getParameter("owner_id"), response, "Invalid car or owner id");
        Long carId = IdParser.parseId(request.getParameter("car_id"), response, "Invalid car or owner id");
        if (userId == null || carId == null) {
            return;
        }
        if (!validField(licensePlate) || !validField(parkingSpot)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "License plate and parking spot must be 3 to 100 characters");
            return;
        }
        if (carsBean.findById(carId) == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (usersBean.findById(userId) == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Owner not found");
            return;
        }

        carsBean.updateCar(carId, licensePlate, parkingSpot, userId);

        response.sendRedirect(request.getContextPath() + "/Cars");
    }

    private boolean validField(String value) {
        return value != null && value.trim().length() >= 3 && value.trim().length() <= 100;
    }
}
