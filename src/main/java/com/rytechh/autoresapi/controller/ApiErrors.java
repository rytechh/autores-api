package com.rytechh.autoresapi.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflict() {
        return ProblemDetail.forStatusAndDetail(CONFLICT, "Duplicate email or CPF, or conflicting relationship");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException error) {
        var problem = ProblemDetail.forStatusAndDetail(BAD_REQUEST, "Invalid request");
        problem.setProperty("errors", error.getFieldErrors().stream()
                .map(field -> field.getField() + ": " + field.getDefaultMessage()).toList());
        return problem;
    }
}
