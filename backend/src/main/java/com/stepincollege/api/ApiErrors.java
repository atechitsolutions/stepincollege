package com.stepincollege.api;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestControllerAdvice public class ApiErrors {
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> invalid(MethodArgumentNotValidException ex){Map<String,String> fields=new LinkedHashMap<>(); ex.getBindingResult().getFieldErrors().forEach(e->fields.putIfAbsent(e.getField(),e.getDefaultMessage())); return ResponseEntity.badRequest().body(Map.of("error","validation_failed","fields",fields));}
    @ExceptionHandler(Exception.class) ResponseEntity<?> general(Exception ex){if(ex instanceof org.springframework.web.server.ResponseStatusException r) return ResponseEntity.status(r.getStatusCode()).body(Map.of("error",r.getReason()==null?"request_failed":r.getReason())); return ResponseEntity.status(500).body(Map.of("error","internal_error"));}
}
