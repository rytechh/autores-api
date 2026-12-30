package com.rytechh.autoresapi.infrastructure.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class JwtUserConverter implements Converter<Jwt, JwtAuthenticationToken> {
    private final UserDetailsService users;

    public JwtUserConverter(UserDetailsService users) {
        this.users = users;
    }

    @Override
    public JwtAuthenticationToken convert(Jwt jwt) {
        try {
            UserDetails user = users.loadUserByUsername(jwt.getSubject());
            return new JwtAuthenticationToken(jwt, user.getAuthorities(), user.getUsername());
        } catch (UsernameNotFoundException ex) {
            throw new InvalidBearerTokenException("Invalid account");
        }
    }
}
