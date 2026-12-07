package com.parking.parkinglot.servlets.cars;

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
@WebServlet(name = "AddCar", value = "/AddCar")
public class AddCar extends HttpServlet {

    @Inject
    UsersBean usersBean;

    @Inject
    CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<UserDto> users = usersBean.findAllUsers();
        request.setAttribute("users", users);
        request.getRequestDispatcher("/WEB-INF/pages/cars/addCar.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String licensePlate = request.getParameter("license_plate");
        String parkingSpot = request.getParameter("parking_spot");
        Long userId = IdParser.parseId(request.getParameter("owner_id"), response, "Invalid owner id");
        if (userId == null) {
            return;
        }
        if (!validField(licensePlate) || !validField(parkingSpot)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "License plate and parking spot must be 3 to 100 characters");
            return;
        }
        if (usersBean.findById(userId) == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Owner not found");
            return;
        }

        carsBean.createCar(licensePlate, parkingSpot, userId);

        response.sendRedirect(request.getContextPath() + "/Cars");
    }

    private boolean validField(String value) {
        return value != null && value.trim().length() >= 3 && value.trim().length() <= 100;
    }
}
