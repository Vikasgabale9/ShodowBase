package com.shadowbase.backend.auth;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface OtpChallengeRepository extends JpaRepository<OtpChallenge, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select o from OtpChallenge o
        where o.email = :email
          and o.purpose = :purpose
          and o.consumed = false
        order by o.createdAt desc
        """)
    Optional<OtpChallenge> findLatestForUpdate(
            @Param("email") String email,
            @Param("purpose") String purpose
    );

    long countByEmailAndPurposeAndCreatedAtAfter(
            String email, String purpose, LocalDateTime after
    );

    boolean existsByEmailAndPurposeAndCreatedAtAfter(
            String email, String purpose, LocalDateTime after
    );

    @Modifying
    @Query("delete from OtpChallenge o where o.email = :email and o.purpose = :purpose")
    void deleteByEmailAndPurpose(
            @Param("email") String email,
            @Param("purpose") String purpose
    );
}
