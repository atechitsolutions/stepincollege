package com.stepincollege.faculty;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FacultyProfileRepository extends JpaRepository<FacultyProfile, Long> {
    List<FacultyProfile> findByVerificationStatusOrderByUpdatedAtDesc(String status);
    Optional<FacultyProfile> findByUserIdAndVerificationStatus(Long userId, String status);
}
