package com.tattoo.studio.crud;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.tattoo.studio.entity.Role;
import com.tattoo.studio.entity.User;
import com.tattoo.studio.repository.UserRepository;
import com.tattoo.studio.security.JwtService;
import com.tattoo.studio.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CrudAccessIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        users.deleteAll();
        userToken = token(Role.USER, "user@example.com");
        adminToken = token(Role.ADMIN, "admin@example.com");
    }

    @Test
    void publicCatalogsAndMasterPortfolioAreAccessible() throws Exception {
        mockMvc.perform(get("/api/masters"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/services"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/masters/999/portfolio"))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotManageUsersMastersOrServices() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/masters")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Alex",
                                  "lastName": "Ink",
                                  "active": true
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/services")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Test",
                                  "price": 1000,
                                  "durationMinutes": 60,
                                  "active": true
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateMasterAndService() throws Exception {
        mockMvc.perform(post("/api/masters")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Alex",
                                  "lastName": "Ink",
                                  "specialization": "Blackwork",
                                  "experienceYears": 5,
                                  "active": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Alex"));

        mockMvc.perform(post("/api/services")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Small tattoo",
                                  "price": 3000,
                                  "durationMinutes": 60,
                                  "active": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.price").value(3000));
    }

    @Test
    void userCanReadAndUpdateOwnProfile() throws Exception {
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"));

        mockMvc.perform(put("/api/users/me")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Updated",
                                  "lastName": "User",
                                  "email": "user@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"));
    }

    private String token(Role role, String email) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("Password123"));
        user.setFirstName("Test");
        user.setLastName("Account");
        user.setRole(role);
        user.setActive(true);
        user = users.save(user);
        return jwtService.generateToken(UserPrincipal.from(user));
    }
}
