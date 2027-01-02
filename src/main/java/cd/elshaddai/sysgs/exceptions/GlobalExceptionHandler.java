package cd.elshaddai.sysgs.exceptions;

import cd.elshaddai.sysgs.exceptions.responses.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            final BusinessException ex,
            final HttpServletRequest request
    ) {
        final HttpStatus status = getHttpStatus(ex);
        log.warn("Business Exception ({}): {}", status.value(), ex.getMessage());

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .code(resolveCode(ex, status))
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(status).body(errorResponse);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            final ResourceNotFoundException ex,
            final HttpServletRequest request
    ) {
        log.warn("Resource Not Found on {}: {}", request.getRequestURI(), ex.getMessage());

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .code("NOT_FOUND")
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            final MethodArgumentNotValidException ex,
            final HttpServletRequest request
    ) {
        log.warn("Validation error on {}", request.getRequestURI());

        final List<ErrorResponse.ValidationError> errors = new ArrayList<>();
        for (ObjectError error : ex.getBindingResult().getAllErrors()) {
            if (error instanceof FieldError fieldError) {
                errors.add(ErrorResponse.ValidationError.builder()
                        .field(fieldError.getField())
                        .code(fieldError.getCode())
                        .message(fieldError.getDefaultMessage())
                        .build());
            } else {
                errors.add(ErrorResponse.ValidationError.builder()
                        .field(error.getObjectName())
                        .code(error.getCode())
                        .message(error.getDefaultMessage())
                        .build());
            }
        }

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .code("VALIDATION_ERROR")
                .message("Erreur de validation des données.")
                .validationErrors(errors)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            final ConstraintViolationException ex,
            final HttpServletRequest request
    ) {
        log.warn("Constraint violation on {}: {}", request.getRequestURI(), ex.getMessage());

        final List<ErrorResponse.ValidationError> errors = ex.getConstraintViolations().stream()
                .map(violation -> ErrorResponse.ValidationError.builder()
                        .field(violation.getPropertyPath().toString())
                        .code("CONSTRAINT_VIOLATION")
                        .message(violation.getMessage())
                        .build())
                .toList();

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .code("VALIDATION_ERROR")
                .message("Paramètres de requête invalides.")
                .validationErrors(errors)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(
            final BadCredentialsException ex,
            final HttpServletRequest request
    ) {
        log.warn("Échec d'authentification (Bad credentials) sur : {}", request.getRequestURI());

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .code("BAD_CREDENTIALS")
                .message("Identifiants ou mot de passe incorrect.")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            final DataIntegrityViolationException ex,
            final HttpServletRequest request
    ) {
        final Throwable rootCause = ex.getMostSpecificCause();
        log.error("Database Integrity Error on {}: {}", request.getRequestURI(), rootCause.getMessage());

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .code("DATABASE_INTEGRITY_ERROR")
                .message("Une contrainte d'intégrité a été violée (ex. doublon ou référence invalide).")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            final AccessDeniedException ex,
            final HttpServletRequest request
    ) {
        log.warn("Access denied on {}: {}", request.getRequestURI(), ex.getMessage());

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.FORBIDDEN.value())
                .code("FORBIDDEN")
                .message("Vous n'avez pas les permissions nécessaires pour effectuer cette action.")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(
            final NoResourceFoundException ex,
            final HttpServletRequest request
    ) {
        final String uri = request.getRequestURI();
        if ("/".equals(uri) || "/favicon.ico".equals(uri) || "/favicon.png".equals(uri)) {
            log.debug("Static resource not found on {}", uri);
        } else {
            log.warn("Static resource not found on {}", uri);
        }

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .code("NOT_FOUND")
                .message("Ressource introuvable.")
                .path(uri)
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            final HttpRequestMethodNotSupportedException ex,
            final HttpServletRequest request
    ) {
        log.warn("Method {} not supported on {}", ex.getMethod(), request.getRequestURI());

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.METHOD_NOT_ALLOWED.value())
                .code("METHOD_NOT_ALLOWED")
                .message("Méthode HTTP non autorisée.")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            final Exception ex,
            final HttpServletRequest request
    ) {
        log.error("Unexpected Error on {}", request.getRequestURI(), ex);

        final ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .code("INTERNAL_SERVER_ERROR")
                .message("Une erreur inattendue s'est produite.")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    private HttpStatus getHttpStatus(final BusinessException ex) {
        if (ex instanceof ForbiddenOperationException) {
            return HttpStatus.FORBIDDEN;
        }
        if (ex instanceof DuplicateResourceException) {
            return HttpStatus.CONFLICT;
        }
        if (ex instanceof UnauthorizedOperationException) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (ex instanceof InvalidStateTransitionException) {
            return HttpStatus.BAD_REQUEST;
        }
        return HttpStatus.BAD_REQUEST;
    }

    private String resolveCode(final BusinessException ex, final HttpStatus status) {
        if (ex.getCode() != null && !ex.getCode().isBlank()) {
            return ex.getCode();
        }
        return status.name();
    }
}