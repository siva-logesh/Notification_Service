package com.Projects.NotificationService.config;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.*;

public class ApiKeyAuthenticationToken extends AbstractAuthenticationToken {

    private final String apiKey; // raw key
    private final Object principal;

    // Before authentication
    public ApiKeyAuthenticationToken(String apiKey) {
    	super(Collections.<GrantedAuthority>emptyList());
        this.apiKey = apiKey;
        this.principal = null;
        setAuthenticated(false);
    }

    // After authentication
    public ApiKeyAuthenticationToken(Object principal,
                                     String apiKey,
                                     Collection<SimpleGrantedAuthority> authorities) {
        super(authorities);
        this.apiKey = null; // don't keep raw key
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return apiKey;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }
}


//public class ApiKeyAuthenticationToken extends AbstractAuthenticationToken {
//	private final String keyId;
//    private final Object principal;
//
//    public ApiKeyAuthenticationToken(String keyId) {
//        super(Collections.<GrantedAuthority>emptyList());
//        this.keyId = keyId;
//        this.principal = null;
//        setAuthenticated(false);
//    }
//
//    public ApiKeyAuthenticationToken(Object principal,
//                                     String keyId,
//                                     Collection<SimpleGrantedAuthority> authorities) {
//        super(authorities);
//        this.principal = principal;
//        this.keyId = keyId;
//        setAuthenticated(true);
//    }
//
//    @Override
//    public Object getCredentials() {
//        return null; // we don't expose secret
//    }
//
//    @Override
//    public Object getPrincipal() {
//        return principal;
//    }
//
//    public String getKeyId() {
//        return keyId;
//    }
//}
