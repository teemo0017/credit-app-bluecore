package com.bluecore.credit.exception;

import com.bluecore.credit.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ApiResponse.CuerpoError>> handleValidacion(
            MethodArgumentNotValidException ex) {
        List<ApiResponse.ErrorCampo> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toErrorCampo)
                .toList();
        return build(HttpStatus.BAD_REQUEST, "ERROR_VALIDACION",
                "Hay errores de validacion en la solicitud", errores);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiResponse<ApiResponse.CuerpoError>> handleSolicitudInvalida(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, "ERROR_SOLICITUD",
                "La solicitud no es valida o esta mal formada", null);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<ApiResponse.CuerpoError>> handleCredenciales(
            BadCredentialsException ex) {
        return build(HttpStatus.UNAUTHORIZED, "ERROR_CREDENCIALES",
                "Usuario o contrasena incorrectos", null);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<ApiResponse.CuerpoError>> handleNoEncontrado(
            ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "ERROR_NO_ENCONTRADO", ex.getMessage(), null);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<ApiResponse.CuerpoError>> handleNegocio(BusinessException ex) {
        return build(HttpStatus.CONFLICT, ex.getCodigo(), ex.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ApiResponse.CuerpoError>> handleGenerico(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO",
                "Ocurrio un error inesperado en el servidor", null);
    }

    private ApiResponse.ErrorCampo toErrorCampo(FieldError fe) {
        return new ApiResponse.ErrorCampo(fe.getField(), fe.getDefaultMessage());
    }

    private ResponseEntity<ApiResponse<ApiResponse.CuerpoError>> build(
            HttpStatus httpStatus, String code, String mensaje, List<ApiResponse.ErrorCampo> errores) {
        ApiResponse<ApiResponse.CuerpoError> response = errores != null
                ? ApiResponse.error(code, mensaje, errores)
                : ApiResponse.error(code, mensaje);
        return ResponseEntity.status(httpStatus).body(response);
    }
}
