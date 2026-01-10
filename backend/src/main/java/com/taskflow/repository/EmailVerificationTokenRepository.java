package com.taskflow.repository;

import com.taskflow.entity.EmailVerificationToken;
import com.taskflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {

    Optional<EmailVerificationToken> findByToken(String token);

    Optional<EmailVerificationToken> findByTokenAndIsUsedFalse(String token);

    Optional<EmailVerificationToken> findByUserAndIsUsedFalse(User user);

    @Modifying
    @Query("DELETE FROM EmailVerificationToken t WHERE t.user = ?1")
    void deleteAllByUser(User user);

    @Modifying
    @Query("DELETE FROM EmailVerificationToken t WHERE t.expiryDate < ?1")
    void deleteAllExpiredTokens(LocalDateTime now);
}
