package com.stepincollege.college;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/v1/admin/import") @Profile("local")
public class CollegeImportController {
    private final CollegeRepository repository;
    public CollegeImportController(CollegeRepository repository){this.repository=repository;}
    @PostMapping("/colleges") public ResponseEntity<?> importCollege(@Valid @RequestBody CollegeInput input){
        College c=new College(); c.setName(input.name()); c.setSlug(input.slug()); c.setInstitutionType(input.institutionType()); c.setOwnership(input.ownership()); c.setCity(input.city()); c.setDistrict(input.district()); c.setState(input.state()); c.setOfficialWebsite(input.officialWebsite()); c.setSourceUrl(input.sourceUrl()); c.setVerificationStatus("REVIEWED");
        College saved=repository.save(c); return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id",saved.getId(),"verificationStatus",saved.getVerificationStatus()));
    }
    public record CollegeInput(@NotBlank @Size(max=240) String name,@NotBlank @Pattern(regexp="[a-z0-9]+(?:-[a-z0-9]+)*") @Size(max=280) String slug,@NotBlank @Size(max=80) String institutionType,@Size(max=20) String ownership,@NotBlank @Size(max=100) String city,@Size(max=100) String district,@NotBlank @Size(max=100) String state,@Size(max=500) String officialWebsite,@NotBlank @Size(max=500) String sourceUrl){}
}
