package com.marketplace.backend.controller;

import com.marketplace.backend.dto.AddressRequest;
import com.marketplace.backend.dto.AddressResponse;
import com.marketplace.backend.dto.UserResponse;
import com.marketplace.backend.security.CustomUserDetails;
import com.marketplace.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getProfile(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(userService.getProfile(currentUser.getId()));
    }

    @GetMapping("/me/address")
    public ResponseEntity<AddressResponse> getAddress(@AuthenticationPrincipal CustomUserDetails currentUser) {
        AddressResponse address = userService.getAddress(currentUser.getId());
        if (address == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(address);
    }

    @PutMapping("/me/address")
    public ResponseEntity<AddressResponse> saveAddress(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(userService.saveOrUpdateAddress(currentUser.getId(), request));
    }
}
