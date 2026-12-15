package com.stepincollege.api;

import org.springframework.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestControllerAdvice public class ApiErrors {
    private static final Logger log = LoggerFactory.getLogger(ApiErrors.class);
    private final Environment environment;

    public ApiErrors(Environment environment) { this.environment = environment; }
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> invalid(MethodArgumentNotValidException ex){Map<String,String> fields=new LinkedHashMap<>(); ex.getBindingResult().getFieldErrors().forEach(e->fields.putIfAbsent(e.getField(),e.getDefaultMessage())); return ResponseEntity.badRequest().body(Map.of("error","validation_failed","fields",fields));}
    @ExceptionHandler(Exception.class) ResponseEntity<?> general(Exception ex){if(ex instanceof org.springframework.web.server.ResponseStatusException r) return ResponseEntity.status(r.getStatusCode()).body(Map.of("error",r.getReason()==null?"request_failed":r.getReason())); log.error("Unhandled API request failure", ex); if(environment.acceptsProfiles(Profiles.of("local"))) return ResponseEntity.status(500).body(Map.of("error","internal_error","message",ex.getClass().getSimpleName()+": "+String.valueOf(ex.getMessage()))); return ResponseEntity.status(500).body(Map.of("error","internal_error"));}
}
