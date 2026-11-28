package com.tattoo.studio.service;

import com.tattoo.studio.dto.user.*;
import com.tattoo.studio.entity.Role;
import com.tattoo.studio.entity.User;
import com.tattoo.studio.mapper.UserMapper;
import com.tattoo.studio.repository.AppointmentRepository;
import com.tattoo.studio.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository users;
    private final AppointmentRepository appointments;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;

    public UserService(
            UserRepository users,
            AppointmentRepository appointments,
            PasswordEncoder passwordEncoder,
            UserMapper mapper) {
        this.users = users;
        this.appointments = appointments;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> findAll(String search, Boolean active, Pageable pageable) {
        Specification<User> spec = Specification.where(null);
        if (search != null && !search.isBlank()) {
            String value = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("firstName")), value),
                    cb.like(cb.lower(root.get("lastName")), value),
                    cb.like(cb.lower(root.get("email")), value),
                    cb.like(cb.lower(root.get("phone")), value)));
        }
        if (active != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("active"), active));
        }
        return users.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return mapper.toResponse(getUser(id));
    }

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }
        if (request.phone() != null && !request.phone().isBlank()
                && users.existsByPhone(request.phone().trim())) {
            throw new IllegalArgumentException("Пользователь с таким телефоном уже существует");
        }
        User user = new User();
        applyCreate(user, request);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(request.active() == null || request.active());
        return mapper.toResponse(users.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = getUser(id);
        updateUniqueFields(user, request.firstName(), request.lastName(),
                request.email(), request.phone());
        if (request.role() != null) {
            user.setRole(request.role());
        }
        if (request.active() != null) {
            user.setActive(request.active());
        }
        return mapper.toResponse(users.save(user));
    }

    @Transactional
    public UserResponse updateSelf(Long id, UserSelfUpdateRequest request) {
        User user = getUser(id);
        updateUniqueFields(user, request.firstName(), request.lastName(),
                request.email(), request.phone());
        return mapper.toResponse(users.save(user));
    }

    @Transactional
    public void deactivate(Long id) {
        User user = getUser(id);
        user.setActive(false);
        users.save(user);
    }

    @Transactional
    public void delete(Long id) {
        User user = getUser(id);
        if (appointments.existsByUserId(id)) {
            user.setActive(false);
            users.save(user);
        } else {
            users.delete(user);
        }
    }

    private void applyCreate(User user, UserCreateRequest request) {
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPhone(request.phone() == null || request.phone().isBlank()
                ? null : request.phone().trim());
    }

    private void updateUniqueFields(
            User user, String firstName, String lastName, String email, String phone) {
        String normalizedEmail = email.trim().toLowerCase();
        if (!normalizedEmail.equals(user.getEmail())
                && users.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }
        String normalizedPhone = phone == null || phone.isBlank() ? null : phone.trim();
        if (normalizedPhone != null
                && !normalizedPhone.equals(user.getPhone())
                && users.existsByPhone(normalizedPhone)) {
            throw new IllegalArgumentException("Пользователь с таким телефоном уже существует");
        }
        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setEmail(normalizedEmail);
        user.setPhone(normalizedPhone);
    }

    private User getUser(Long id) {
        return users.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
    }
}
