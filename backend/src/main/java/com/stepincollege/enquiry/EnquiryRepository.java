package com.stepincollege.enquiry;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;

public interface EnquiryRepository extends JpaRepository<Enquiry,Long> {
    boolean existsByEmailAndPhoneAndCreatedAtAfter(String email,String phone,Instant after);
    java.util.List<Enquiry> findAllByOrderByCreatedAtDesc();
}
