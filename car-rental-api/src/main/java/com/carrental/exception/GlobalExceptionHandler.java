package com.carrental.exception;

import com.carrental.application.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de excepciones.
 * Captura y procesa todas las excepciones de la aplicación.
 *
 * @author Car Rental Team
 * @version 1.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
  /**
   * Maneja errores de validación de campos.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(
          MethodArgumentNotValidException ex) {

    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult().getAllErrors().forEach(error -> {
      String fieldName = ((FieldError) error).getField();
      String errorMessage = error.getDefaultMessage();
      errors.put(fieldName, errorMessage);
    });

    log.error("Errores de validación: {}", errors);

    ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
            .success(false)
            .message("Errores de validación")
            .data(errors)
            .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  /**
   * Maneja excepciones de recurso no encontrado.
   */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(
          ResourceNotFoundException ex) {

    log.error("Recurso no encontrado: {}", ex.getMessage());

    return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(ex.getMessage()));
  }

  /**
   * Maneja excepciones de vehículo no disponible.
   */
  @ExceptionHandler(VehicleNotAvailableException.class)
  public ResponseEntity<ApiResponse<Void>> handleVehicleNotAvailableException(
          VehicleNotAvailableException ex) {

    log.error("Vehículo no disponible: {}", ex.getMessage());

    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ApiResponse.error(ex.getMessage()));
  }

  /**
   * Maneja excepciones de rango de fechas inválido.
   */
  @ExceptionHandler(InvalidDateRangeException.class)
  public ResponseEntity<ApiResponse<Void>> handleInvalidDateRangeException(
          InvalidDateRangeException ex) {

    log.error("Rango de fechas inválido: {}", ex.getMessage());

    return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(ex.getMessage()));
  }

  /**
   * Maneja excepciones de email duplicado.
   */
  @ExceptionHandler(EmailAlreadyExistsException.class)
  public ResponseEntity<ApiResponse<Void>> handleEmailAlreadyExistsException(
          EmailAlreadyExistsException ex) {

    log.error("Email ya existe: {}", ex.getMessage());

    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ApiResponse.error(ex.getMessage()));
  }

  /**
   * Maneja excepciones de credenciales incorrectas.
   */
  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<ApiResponse<Void>> handleBadCredentialsException(
          BadCredentialsException ex) {

    log.error("Credenciales incorrectas");

    return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(ApiResponse.error("Email o contraseña incorrectos"));
  }

  /**
   * Maneja excepciones de usuario no encontrado.
   */
  @ExceptionHandler(UsernameNotFoundException.class)
  public ResponseEntity<ApiResponse<Void>> handleUsernameNotFoundException(
          UsernameNotFoundException ex) {

    log.error("Usuario no encontrado: {}", ex.getMessage());

    return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(ex.getMessage()));
  }

  /**
   * Maneja excepciones de estado ilegal.
   */
  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ApiResponse<Void>> handleIllegalStateException(
          IllegalStateException ex) {

    log.error("Estado ilegal: {}", ex.getMessage());

    return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(ex.getMessage()));
  }

  /**
   * Maneja excepciones de argumento ilegal.
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(
          IllegalArgumentException ex) {

    log.error("Argumento ilegal: {}", ex.getMessage());

    return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(ex.getMessage()));
  }

  /**
   * Maneja cualquier otra excepción no capturada.
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {

    log.error("Error interno del servidor: {}", ex.getMessage(), ex);

    return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error("Ha ocurrido un error interno. Por favor, contacte al administrador."));
  }
}
