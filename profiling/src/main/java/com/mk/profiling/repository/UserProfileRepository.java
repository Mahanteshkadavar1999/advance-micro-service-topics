package com.mk.profiling.repository;

import com.mk.profiling.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUserId(Long userId);
    Optional<UserProfile> findByMobileNumber(String mobileNumber);
    Optional<UserProfile> findByPanNumber(String panNumber);
    boolean existsByPanNumber(String panNumber);
    boolean existsByUserId(Long userId);
}