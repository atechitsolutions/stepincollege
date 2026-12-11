package com.stepincollege.college;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CollegeRepository extends JpaRepository<College, Long> {
    java.util.Optional<College> findBySlug(String slug);
    @Query("select c from College c where c.deletedAt is null and (:q is null or lower(c.name) like lower(concat('%',:q,'%'))) and (:state is null or lower(c.state)=lower(:state)) and (:city is null or lower(c.city)=lower(:city)) and (:type is null or lower(c.institutionType)=lower(:type))")
    Page<College> search(@Param("q") String q, @Param("state") String state, @Param("city") String city, @Param("type") String type, Pageable pageable);
}
