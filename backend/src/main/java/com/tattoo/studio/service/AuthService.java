package com.tattoo.studio.service;

import com.tattoo.studio.dto.auth.AuthResponse;
import com.tattoo.studio.dto.auth.LoginRequest;
import com.tattoo.studio.dto.auth.RegisterRequest;
import com.tattoo.studio.dto.user.UserResponse;
import com.tattoo.studio.entity.Role;
import com.tattoo.studio.entity.User;
import com.tattoo.studio.mapper.UserMapper;
import com.tattoo.studio.repository.UserRepository;
import com.tattoo.studio.security.JwtService;
import com.tattoo.studio.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }
        if (request.phone() != null
                && !request.phone().isBlank()
                && userRepository.existsByPhone(request.phone().trim())) {
            throw new IllegalArgumentException("Пользователь с таким телефоном уже существует");
        }

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPhone(request.phone() == null ? null : request.phone().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setActive(true);
        user = userRepository.save(user);

        return createAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.email().trim().toLowerCase(),
                            request.password()));
        } catch (DisabledException ex) {
            throw new DisabledException("Аккаунт деактивирован");
        } catch (org.springframework.security.core.AuthenticationException ex) {
            throw new BadCredentialsException("Неверный email или пароль");
        }

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.id())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        if (!user.isActive()) {
            throw new DisabledException("Аккаунт деактивирован");
        }
        return createAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        return userMapper.toResponse(user);
    }

    private AuthResponse createAuthResponse(User user) {
        UserPrincipal principal = UserPrincipal.from(user);
        return new AuthResponse(
                jwtService.generateToken(principal),
                "Bearer",
                jwtService.getExpirationSeconds(),
                userMapper.toResponse(user));
    }
}
