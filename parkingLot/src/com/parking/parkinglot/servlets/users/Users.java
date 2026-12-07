package com.parking.parkinglot.servlets.users;

import com.parking.parkinglot.common.IdParser;
import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.ejb.InvoiceBean;
import com.parking.parkinglot.ejb.UsersBean;
import jakarta.annotation.security.DeclareRoles;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.util.List;

@DeclareRoles({"READ_USERS", "INVOICING"})
@ServletSecurity(value = @HttpConstraint(rolesAllowed = {"READ_USERS"}),
        httpMethodConstraints = {@HttpMethodConstraint(value = "POST", rolesAllowed = {"INVOICING"})})
@WebServlet(name = "Users", value = "/Users")
public class Users extends HttpServlet {

    @Inject
    UsersBean usersBean;

    @Inject
    InvoiceBean invoiceBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<UserDto> users = usersBean.findAllUsers();
        request.setAttribute("users", users);
        if (request.isUserInRole("INVOICING")) {
            request.setAttribute("invoices", usersBean.findUsernamesByUserIds(invoiceBean.getUserIds()));
        }
        request.getRequestDispatcher("/WEB-INF/pages/users/users.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getParameter("invoice") == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        String[] userIdsAsString = request.getParameterValues("user_ids");
        List<Long> userIds = IdParser.parseIds(userIdsAsString, response, "Invalid user id");
        if (userIds == null) {
            return;
        }
        invoiceBean.setUserIds(userIds);
        response.sendRedirect(request.getContextPath() + "/Users");
    }
}
