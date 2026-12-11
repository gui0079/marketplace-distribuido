package com.marketplace.backend.service;

import com.marketplace.backend.dto.*;
import com.marketplace.backend.entity.Address;
import com.marketplace.backend.entity.Store;
import com.marketplace.backend.entity.User;
import com.marketplace.backend.entity.UserRole;
import com.marketplace.backend.exception.BusinessException;
import com.marketplace.backend.repository.AddressRepository;
import com.marketplace.backend.repository.StoreRepository;
import com.marketplace.backend.repository.UserRepository;
import com.marketplace.backend.security.JwtService;
import com.marketplace.backend.security.RevokedTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RevokedTokenService revokedTokenService;

    public AuthService(
            UserRepository userRepository,
            StoreRepository storeRepository,
            AddressRepository addressRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RevokedTokenService revokedTokenService) {
        this.userRepository = userRepository;
        this.storeRepository = storeRepository;
        this.addressRepository = addressRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.revokedTokenService = revokedTokenService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessException("Já existe uma conta cadastrada com este e-mail.", HttpStatus.CONFLICT);
        }

        if (request.role() == UserRole.VENDEDOR && (request.storeName() == null || request.storeName().isBlank())) {
            throw new BusinessException("O nome da loja é obrigatório para contas de vendedor.");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user = userRepository.save(user);

        Store store = null;
        if (user.getRole() == UserRole.VENDEDOR) {
            store = new Store();
            store.setUser(user);
            store.setName(request.storeName().trim());
            store.setDescription(request.storeDescription() != null ? request.storeDescription().trim() : "");
            store = storeRepository.save(store);
        }

        String token = jwtService.generateToken(user);
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                StoreResponse.from(store),
                null
        );
        return new AuthResponse(token, userResponse);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BusinessException("E-mail ou senha inválidos.", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("E-mail ou senha inválidos.", HttpStatus.UNAUTHORIZED);
        }

        Store store = storeRepository.findByUserId(user.getId()).orElse(null);
        Address address = addressRepository.findByUserId(user.getId()).orElse(null);

        String token = jwtService.generateToken(user);
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                StoreResponse.from(store),
                AddressRequest.toResponse(address)
        );
        return new AuthResponse(token, userResponse);
    }

    public void logout(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }

        String token = authHeader.substring(7);
        if (jwtService.isTokenValid(token)) {
            revokedTokenService.revokeToken(token, jwtService.extractExpiration(token));
        }
    }
}
