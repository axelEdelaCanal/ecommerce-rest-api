package com.axeldev.ecommerce.controller;

import com.axeldev.ecommerce.dto.product.ProductRequest;
import com.axeldev.ecommerce.model.enums.Role;
import com.axeldev.ecommerce.repository.ProductRepository;
import com.axeldev.ecommerce.repository.UserRepository;
import com.axeldev.ecommerce.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.axeldev.ecommerce.model.User;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ProductRepository productRepository;
    @Autowired UserRepository userRepository;
    @Autowired JwtService jwtService;
    @Autowired PasswordEncoder passwordEncoder;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setup() {
        productRepository.deleteAll();
        userRepository.deleteAll();

        User admin = new User();
        admin.setEmail("admin@test.com");
        admin.setPassword(passwordEncoder.encode("password"));
        admin.setName("Admin");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
        adminToken = jwtService.generateToken(admin);

        User user = new User();
        user.setEmail("user@test.com");
        user.setPassword(passwordEncoder.encode("password"));
        user.setName("User");
        user.setRole(Role.USER);
        userRepository.save(user);
        userToken = jwtService.generateToken(user);
    }

    @Test
    @DisplayName("GET /api/products → 200 OK sin autenticación")
    void getProducts_public_returns200() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("POST /api/products con ADMIN → 201 Created")
    void createProduct_asAdmin_returns201() throws Exception {
        ProductRequest req = new ProductRequest("Laptop Pro", "Top spec", new BigDecimal("1299.99"), 10, "Electronics");

        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop Pro"))
                .andExpect(jsonPath("$.price").value(1299.99));
    }

    @Test
    @DisplayName("POST /api/products con USER → 403 Forbidden")
    void createProduct_asUser_returns403() throws Exception {
        ProductRequest req = new ProductRequest("Mouse", "Wireless", new BigDecimal("29.99"), 50, "Peripherals");

        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/products sin token → 403 Forbidden")
    void createProduct_noToken_returns403() throws Exception {
        ProductRequest req = new ProductRequest("Keyboard", "Mechanical", new BigDecimal("89.99"), 20, "Peripherals");

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/products con precio inválido → 400 Bad Request")
    void createProduct_invalidPrice_returns400() throws Exception {
        ProductRequest req = new ProductRequest("Bad Product", null, new BigDecimal("-10"), 5, "Test");

        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
    }

    @Test
    @DisplayName("GET /api/products/{id} inexistente → 404 Not Found")
    void getProduct_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound());
    }
}
