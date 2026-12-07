package com.parking.parkinglot.security;

import com.parking.parkinglot.ejb.AuthBean;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.CallerPrincipal;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.credential.RememberMeCredential;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;
import jakarta.security.enterprise.identitystore.RememberMeIdentityStore;

import java.util.Set;

/** Jakarta Security store validating username/password and persistent remember-me credentials. */
@ApplicationScoped
public class ParkingLotIdentityStore implements IdentityStore, RememberMeIdentityStore {

    private static final long TOKEN_TTL_MILLIS = 30L * 24 * 60 * 60 * 1000;

    @Inject
    AuthBean authBean;

    @Override
    public CredentialValidationResult validate(Credential credential) {
        if (!(credential instanceof UsernamePasswordCredential upc)) {
            return CredentialValidationResult.NOT_VALIDATED_RESULT;
        }
        return toResult(authBean.authenticate(upc.getCaller(), upc.getPasswordAsString()));
    }

    @Override
    public CredentialValidationResult validate(RememberMeCredential credential) {
        return toResult(authBean.validateRememberMeToken(credential.getToken()));
    }

    @Override
    public String generateLoginToken(CallerPrincipal callerPrincipal, Set<String> groups) {
        return authBean.createRememberMeToken(callerPrincipal.getName(), TOKEN_TTL_MILLIS);
    }

    @Override
    public void removeLoginToken(String token) {
        authBean.deleteRememberMeToken(token);
    }

    private CredentialValidationResult toResult(AuthBean.AuthenticatedUser user) {
        return user == null
                ? CredentialValidationResult.INVALID_RESULT
                : new CredentialValidationResult(user.username(), user.groups());
    }
}
