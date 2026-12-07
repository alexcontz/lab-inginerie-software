package com.parking.parkinglot.servlets.auth;

import com.parking.parkinglot.security.PersistentFormAuthMechanism;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "Login", value = {"/Login", "/j_security_check"})
public class Login extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/pages/auth/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if ("/j_security_check".equals(request.getServletPath())) {
            HttpSession session = request.getSession(false);
            String target = null;
            if (session != null) {
                Object saved = session.getAttribute(PersistentFormAuthMechanism.SAVED_REQUEST_URL);
                session.removeAttribute(PersistentFormAuthMechanism.SAVED_REQUEST_URL);
                if (saved instanceof String savedUrl && savedUrl.startsWith(request.getContextPath() + "/")) {
                    target = savedUrl;
                }
            }
            response.sendRedirect(target != null ? target : request.getContextPath() + "/");
            return;
        }
        request.setAttribute("message", "Username or password incorrect");
        request.getRequestDispatcher("/WEB-INF/pages/auth/login.jsp").forward(request, response);
    }
}
