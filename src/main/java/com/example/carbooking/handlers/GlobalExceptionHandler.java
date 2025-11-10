package com.example.carbooking.handlers;

import com.example.carbooking.dto.exception.ProblemDetails;
import com.example.carbooking.dto.exception.Violation;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

import static com.example.carbooking.util.constants.ErrorMessages.INVALID_PARAMETERS;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetails> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        List<Violation> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(fieldError -> new Violation(fieldError.getField(), fieldError.getDefaultMessage()))
                .toList();

        ProblemDetails problemDetails = new ProblemDetails(
                "Validation Error",
                HttpStatus.BAD_REQUEST.value(),
                INVALID_PARAMETERS,
                request.getRequestURI(),
                LocalDateTime.now(),
                errors
        );

        return new ResponseEntity<>(problemDetails, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetails> handleConstraintViolationException(
            ConstraintViolationException ex, HttpServletRequest request) {

        List<Violation> errors = ex.getConstraintViolations()
                .stream()
                .map(violation -> new Violation(
                        violation.getPropertyPath().toString(),
                        violation.getMessage()
                ))
                .toList();

        ProblemDetails problemDetails = new ProblemDetails(
                "Validation Error",
                HttpStatus.BAD_REQUEST.value(),
                INVALID_PARAMETERS,
                request.getRequestURI(),
                LocalDateTime.now(),
                errors
        );

        return new ResponseEntity<>(problemDetails, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetails> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {

        ProblemDetails problemDetails = new ProblemDetails(
                "Invalid Input",
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                request.getRequestURI(),
                LocalDateTime.now(),
                null
        );

        return new ResponseEntity<>(problemDetails, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ActionNotAllowedException.class)
    public ResponseEntity<ProblemDetails> handleActionNotAllowedException(
            ActionNotAllowedException ex, HttpServletRequest request) {

        ProblemDetails problemDetails = new ProblemDetails(
                "Action Not Allowed",
                HttpStatus.FORBIDDEN.value(),
                ex.getMessage(),
                request.getRequestURI(),
                LocalDateTime.now(),
                null
        );

        return new ResponseEntity<>(problemDetails, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ProblemDetails> handleEntityNotFoundException(
            EntityNotFoundException ex, HttpServletRequest request) {

        ProblemDetails problemDetails = new ProblemDetails(
                "Entity Not Found",
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                request.getRequestURI(),
                LocalDateTime.now(),
                null
        );

        return new ResponseEntity<>(problemDetails, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetails> handleGenericException(
            Exception ex, HttpServletRequest request) {

        ProblemDetails problemDetails = new ProblemDetails(
                "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ex.getMessage(),
                request.getRequestURI(),
                LocalDateTime.now(),
                null
        );

        return new ResponseEntity<>(problemDetails, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
