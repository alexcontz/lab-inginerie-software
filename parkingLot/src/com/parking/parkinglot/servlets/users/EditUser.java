package com.parking.parkinglot.servlets.users;

import com.parking.parkinglot.common.IdParser;
import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.ejb.UsersBean;
import jakarta.annotation.security.DeclareRoles;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@DeclareRoles("WRITE_USERS")
@ServletSecurity(@HttpConstraint(rolesAllowed = "WRITE_USERS"))
@WebServlet(name = "EditUser", value = "/EditUser")
public class EditUser extends HttpServlet {

    @Inject
    UsersBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long userId = IdParser.parseId(request.getParameter("id"), response, "Invalid user id");
        if (userId == null) {
            return;
        }
        UserDto user = usersBean.findById(userId);
        if (user == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("user", user);
        request.getRequestDispatcher("/WEB-INF/pages/users/editUser.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = IdParser.parseId(request.getParameter("user_id"), response, "Invalid user id");
        if (userId == null) {
            return;
        }
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        if (username == null || username.isBlank() || username.length() > 100
                || email == null || email.isBlank() || email.length() > 100
                || !usersBean.isValidEmail(email)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Enter a valid username and email");
            return;
        }
        try {
            usersBean.updateUser(
                    userId,
                    username,
                    email,
                    request.getParameter("password"));
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/Users");
    }
}
