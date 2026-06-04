package re.bai03_session19_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import re.bai03_session19_service.entity.RefreshToken;
import re.bai03_session19_service.entity.User;
import re.bai03_session19_service.service.RefreshTokenService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final RefreshTokenService refreshTokenService;

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            Authentication authentication,
            @RequestHeader(value = "X-Device-Id", required = false) String deviceId) {

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "User not authenticated"));
            }

            Object principal = authentication.getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Invalid authentication principal"));
            }

            User user = (User) principal;

            if (deviceId == null || deviceId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Device ID is required"));
            }

            refreshTokenService.logout(user.getId(), deviceId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Successfully logged out from device");
            response.put("deviceId", deviceId);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error during logout: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Logout failed: " + e.getMessage()));
        }
    }

    @PostMapping("/logoutAllDevices")
    public ResponseEntity<?> logoutAllDevices(Authentication authentication) {

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "User not authenticated"));
            }

            Object principal = authentication.getPrincipal();
            if (!(principal instanceof User)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Invalid authentication principal"));
            }

            User user = (User) principal;
            refreshTokenService.logoutAllDevices(user.getId());

            Map<String, String> response = new HashMap<>();
            response.put("message", "Successfully logged out from all devices");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error during logoutAllDevices: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Logout all devices failed: " + e.getMessage()));
        }
    }
}

