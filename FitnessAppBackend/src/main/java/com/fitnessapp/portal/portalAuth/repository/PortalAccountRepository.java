package com.fitnessapp.portal.portalAuth.repository;

import com.fitnessapp.portal.portalAuth.model.entity.PortalAccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortalAccountRepository extends JpaRepository<PortalAccountEntity, Long>,
        JpaSpecificationExecutor<PortalAccountEntity> {

    Optional<PortalAccountEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<PortalAccountEntity> findBySetupTokenHash(String setupTokenHash);

    List<PortalAccountEntity> findAllByRoleIdOrderByCreatedAtDesc(Integer roleId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM PortalAccountEntity a
            WHERE LOWER(a.email) = LOWER(:email)
            """)
    Optional<PortalAccountEntity> findByEmailForUpdate(
            @Param("email") String email
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a FROM PortalAccountEntity a
        WHERE a.setupTokenHash = :tokenHash
        """)
    Optional<PortalAccountEntity> findBySetupTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );
}