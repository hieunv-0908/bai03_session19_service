package re.bai03_session19_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import re.bai03_session19_service.entity.RefreshToken;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByUserIdAndDeviceId(Long userId, String deviceId);

    List<RefreshToken> findAllByUserId(Long userId);

    Optional<RefreshToken> findByToken(String token);

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.user.id = ?1")
    void deleteAllByUserId(Long userId);

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.expiryDate < ?1 AND rt.revoked = false")
    void deleteAllExpiredTokens(LocalDateTime currentDateTime);

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.user.id = ?1 AND rt.deviceId = ?2")
    void deleteByUserIdAndDeviceId(Long userId, String deviceId);
}

