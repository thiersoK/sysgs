//package cd.elshaddai.sysgs.exceptions;
//
//import cd.elshaddai.sysgs.exceptions.responses.ErrorResponse;
//import jakarta.servlet.http.HttpServletRequest;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.dao.DataIntegrityViolationException;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.AccessDeniedException;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.validation.FieldError;
//import org.springframework.web.bind.MethodArgumentNotValidException;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Slf4j
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//
////    @ExceptionHandler(BusinessException.class)
////    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex, HttpServletRequest request) {
////        log.error("Business Exception: {}", ex.getMessage());
////        ErrorResponse errorResponse = ErrorResponse.builder()
////                .status(HttpStatus.BAD_REQUEST.value())
////                .code(ex.getCode())
////                .message(ex.getMessage())
////                .path(request.getRequestURI())
////                .build();
////        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
////    }
//
//@ExceptionHandler(BusinessException.class)
//public ResponseEntity<ErrorResponse> handleBusinessException(
//        BusinessException ex,
//        HttpServletRequest request
//) {
//    log.error("Business Exception: {}", ex.getMessage());
//    ErrorResponse errorResponse = ErrorResponse.builder()
//            //.status(HttpStatus.BAD_REQUEST.value())
//            .message(ex.getMessage())
//            .path(request.getRequestURI())
//            .build();
//
//    final HttpStatus status = getHttpStatus(ex);
//
//    return ResponseEntity.status(status)
//            .body(errorResponse);
//}
//
////    @ExceptionHandler(ResourceNotFoundException.class)
////    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request) {
////        log.error("Resource Not Found: {}", ex.getMessage());
////        ErrorResponse errorResponse = ErrorResponse.builder()
////                .status(HttpStatus.NOT_FOUND.value())
////                .code(ex.getCode())
////                .message(ex.getMessage())
////                .path(request.getRequestURI())
////                .build();
////        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
////    }
//
//    @ExceptionHandler(ResourceNotFoundException.class)
//    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
//            ResourceNotFoundException ex,
//            HttpServletRequest request
//    ) {
//        log.error("Resource Not Found", ex);
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                                                   .code("NOT FOUND")
//                                                   .message(ex.getMessage())
//                                                   .path(request.getRequestURI())
//                                                   .build();
//        return  ResponseEntity.status(HttpStatus.NOT_FOUND)
//                .body(errorResponse);
//    }
//
////    @ExceptionHandler(MethodArgumentNotValidException.class)
////    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
////        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
////                .map(FieldError::getDefaultMessage)
////                .collect(Collectors.toList());
////
////        ErrorResponse errorResponse = ErrorResponse.builder()
////                .status(HttpStatus.BAD_REQUEST.value())
////                .code("VALIDATION_ERROR")
////                .message("Erreur de validation des données")
////                .errors(errors)
////                .path(request.getRequestURI())
////                .build();
////        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
////    }
//
//    @ExceptionHandler(value = MethodArgumentNotValidException.class)
//    public ResponseEntity<ErrorResponse> handleException(
//            final MethodArgumentNotValidException ex,
//            final HttpServletRequest request
//    ) {
//        log.error("Entity not found", ex);
//
//        final List<ErrorResponse.ValidationError> errors = new ArrayList<>();
//
//        ex.getBindingResult()
//                .getAllErrors()
//                .forEach(error -> {
//                    final String fieldName = ((FieldError) error).getField();
//                    final String errorCode = error.getDefaultMessage();
//                    final String defaultMessage = error.getDefaultMessage(); // todo add translation later
//
//                    errors.add(ErrorResponse.ValidationError.builder()
//                            .field(fieldName)
//                            .code(errorCode)
//                            .message(defaultMessage)
//                            .build());
//                });
//
//        final ErrorResponse errorResponse = ErrorResponse.builder()
//                .validationErrors(errors)
//                .path(request.getRequestURI())
//                .build();
//
//        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                .body(errorResponse);
//    }
//
//    // 🎯 AJOUTÉ : Gestion propre des erreurs d'authentification (Mauvais identifiants ou mot de passe)
//    @ExceptionHandler(BadCredentialsException.class)
//    public ResponseEntity<ErrorResponse> handleBadCredentialsException(
//            BadCredentialsException ex,
//            HttpServletRequest request
//    ) {
//        log.warn("Échec d'authentification (Bad credentials) sur : {}", request.getRequestURI());
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .code("BAD_CREDENTIALS")
//                .message("Email ou mot de passe incorrect.")
//                .path(request.getRequestURI())
//                .build();
//
//        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                .body(errorResponse);
//    }
//
//    @ExceptionHandler(DataIntegrityViolationException.class)
//    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex, HttpServletRequest request) {
//        log.error("Database Integrity Error: {}", ex.getMessage());
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                //.status(HttpStatus.CONFLICT.value())
//                .code("DATABASE_INTEGRITY_ERROR")
//                .message("Une contrainte d'intégrité a été violée (ex: doublon détecté).")
//                .path(request.getRequestURI())
//                .build();
//        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
//    }
//
//    @ExceptionHandler(AccessDeniedException.class)
//    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex, HttpServletRequest request) {
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                //.status(HttpStatus.FORBIDDEN.value())
//                .code("FORBIDDEN")
//                .message("Vous n'avez pas les permissions nécessaires pour effectuer cette action.")
//                .path(request.getRequestURI())
//                .build();
//        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
//    }
//
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, HttpServletRequest request) {
//        log.error("Unexpected Error", ex);
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                //.status(HttpStatus.INTERNAL_SERVER_ERROR.value())
//                .code("INTERNAL_SERVER_ERROR")
//                .message("Une erreur inattendue s'est produite.")
//                .path(request.getRequestURI())
//                .build();
//        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//    private HttpStatus getHttpStatus(final BusinessException ex) {
//        if (ex instanceof DuplicateResourceException) {
//            return HttpStatus.CONFLICT;
//        } else if (ex instanceof UnauthorizedOperationException) {
//            return HttpStatus.UNAUTHORIZED;
//        } else if (ex instanceof InvalidStateTransitionException) {
//            return HttpStatus.BAD_REQUEST;
//        } else if (ex instanceof ResourceNotFoundException) {
//            return HttpStatus.BAD_REQUEST;
//        }
//        return HttpStatus.BAD_REQUEST;
//    }
//
//}

package cd.elshaddai.sysgs.exceptions;

import cd.elshaddai.sysgs.exceptions.responses.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
        log.error("Database Integrity Error on {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());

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