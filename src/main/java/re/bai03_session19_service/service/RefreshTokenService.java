package re.bai03_session19_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import re.bai03_session19_service.entity.RefreshToken;
import re.bai03_session19_service.entity.User;
import re.bai03_session19_service.repository.RefreshTokenRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh.expiration:604800000}")
    private long refreshTokenExpirationMs;

    @Transactional
    public RefreshToken createRefreshToken(User user, String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            deviceId = UUID.randomUUID().toString();
        }

        LocalDateTime expiryDate = LocalDateTime.now().plusSeconds(refreshTokenExpirationMs / 1000);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .deviceId(deviceId)
                .expiryDate(expiryDate)
                .revoked(false)
                .createdAt(LocalDateTime.now())
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public boolean validateToken(String token) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(token);

        if (refreshToken.isEmpty()) {
            return false;
        }

        RefreshToken rt = refreshToken.get();

        if (rt.getRevoked()) {
            log.warn("Token has been revoked for user: {}", rt.getUser().getId());
            return false;
        }

        if (rt.getExpiryDate().isBefore(LocalDateTime.now())) {
            log.warn("Token has expired for user: {}", rt.getUser().getId());
            return false;
        }

        return true;
    }

    public Optional<RefreshToken> getRefreshTokenByValue(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Transactional
    public void logout(Long userId, String deviceId) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByUserIdAndDeviceId(userId, deviceId);

        if (refreshToken.isPresent()) {
            RefreshToken rt = refreshToken.get();
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
            log.info("Logged out user {} from device {}", userId, deviceId);
        } else {
            log.warn("No refresh token found for user {} and device {}", userId, deviceId);
        }
    }

    @Transactional
    public void logoutAllDevices(Long userId) {
        List<RefreshToken> tokens = refreshTokenRepository.findAllByUserId(userId);

        tokens.forEach(token -> {
            token.setRevoked(true);
        });

        refreshTokenRepository.saveAll(tokens);
        log.info("Logged out user {} from all devices. Total tokens revoked: {}", userId, tokens.size());
    }

    @Scheduled(fixedDelay = 86400000)
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Starting cleanup of expired refresh tokens...");
        LocalDateTime now = LocalDateTime.now();

        refreshTokenRepository.deleteAllExpiredTokens(now);

        log.info("Cleanup of expired refresh tokens completed");
    }
}

