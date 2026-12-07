package com.parking.parkinglot.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.authentication.mechanism.http.AutoApplySession;
import jakarta.security.enterprise.authentication.mechanism.http.HttpAuthenticationMechanism;
import jakarta.security.enterprise.authentication.mechanism.http.HttpMessageContext;
import jakarta.security.enterprise.authentication.mechanism.http.RememberMe;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStoreHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Form authentication mechanism using j_security_check with persistent remember-me cookies. */
@AutoApplySession
@RememberMe(cookieMaxAgeSeconds = 60 * 60 * 24 * 30, cookieSecureOnly = false, cookieHttpOnly = true)
@ApplicationScoped
public class PersistentFormAuthMechanism implements HttpAuthenticationMechanism {

    public static final String SAVED_REQUEST_URL = "parkinglot.savedRequestUrl";

    @Inject
    IdentityStoreHandler identityStoreHandler;

    @Override
    public AuthenticationStatus validateRequest(
            HttpServletRequest request, HttpServletResponse response, HttpMessageContext context) {

        if ("POST".equalsIgnoreCase(request.getMethod())
                && request.getRequestURI().endsWith("/j_security_check")
                && request.getParameter("j_username") != null
                && request.getParameter("j_password") != null) {
            CredentialValidationResult result = identityStoreHandler.validate(new UsernamePasswordCredential(
                    request.getParameter("j_username"), request.getParameter("j_password")));
            if (result.getStatus() == CredentialValidationResult.Status.VALID) {
                return context.notifyContainerAboutLogin(result);
            }
            request.setAttribute("message", "Username or password incorrect");
            return context.forward("/WEB-INF/pages/auth/login.jsp");
        }

        if (context.isProtected()) {
            String contextPath = request.getContextPath();
            if (request.getRequestURI().startsWith(contextPath + "/resources/")) {
                return context.responseUnauthorized();
            }
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                String query = request.getQueryString();
                request.getSession(true).setAttribute(
                        SAVED_REQUEST_URL, request.getRequestURI() + (query != null ? "?" + query : ""));
            }
            return context.redirect(contextPath + "/Login");
        }

        return context.doNothing();
    }
}
