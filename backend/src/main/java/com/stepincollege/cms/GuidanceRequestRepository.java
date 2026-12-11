package com.stepincollege.cms;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuidanceRequestRepository extends JpaRepository<GuidanceRequest, String> {
    List<GuidanceRequest> findAllByOrderByCreatedAtDesc();
}
