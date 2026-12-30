package com.rytechh.autoresapi.business;

import com.rytechh.autoresapi.business.converter.UserConverter;
import com.rytechh.autoresapi.business.dto.in.*;
import com.rytechh.autoresapi.business.dto.out.*;
import com.rytechh.autoresapi.infrastructure.entity.UserAccount;
import com.rytechh.autoresapi.infrastructure.repository.UserRepository;
import com.rytechh.autoresapi.infrastructure.exceptions.*;
import com.rytechh.autoresapi.infrastructure.security.JwtUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final AuthenticationManager authentication;
    private final JwtUtil jwt;

    private final UserConverter converter;

    public UserService(UserRepository users, PasswordEncoder passwords,
                       AuthenticationManager authentication, JwtUtil jwt, UserConverter converter) {
        this.converter = converter;
        this.users = users;
        this.passwords = passwords;
        this.authentication = authentication;
        this.jwt = jwt;
    }

    public UserResponse register(RegisterRequest request) {
        UserAccount account = new UserAccount(request.name().strip(), request.email(), passwords.encode(request.password()));
        try {
            UserAccount saved = users.saveAndFlush(account);
            return converter.toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Email already registered");
        }
    }

    public TokenResponse login(LoginRequest request) {
        try {
            Authentication user = authentication.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
            return new TokenResponse(jwt.issue(user.getName()));
        } catch (BadCredentialsException ex) {
            throw new UnauthorizedException("Invalid credentials");
        }
    }
}
