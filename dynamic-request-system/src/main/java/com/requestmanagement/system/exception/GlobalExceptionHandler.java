package com.requestmanagement.system.exception;

import com.requestmanagement.system.dto.response.ErrorResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(RequestNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleRequestNotFound(RequestNotFoundException ex) {
        log.warn("Talep bulunamadı: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, "Talep bulunamadı");
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleUserNotFound(UserNotFoundException ex) {
        log.warn("Kullanıcı bulunamadı: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, "Kullanıcı bulunamadı");
    }

    @ExceptionHandler(ApprovalStepNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleApprovalStepNotFound(ApprovalStepNotFoundException ex) {
        log.warn("Onay adımı bulunamadı: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, "Onay adımı bulunamadı");
    }



    @ExceptionHandler(InvalidRequestStateException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidRequestState(InvalidRequestStateException ex) {
        log.info("Geçersiz talep durumu: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InvalidApprovalStateException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidApprovalState(InvalidApprovalStateException ex) {
        log.info("Geçersiz onay durumu: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }



    @ExceptionHandler(UnauthorizedRequestException.class)
    public ResponseEntity<ErrorResponseDto> handleUnauthorizedRequest(UnauthorizedRequestException ex) {
        log.warn("Yetkisiz talep işlemi: {}", ex.getMessage());
        return build(HttpStatus.FORBIDDEN, "Bu işlem için yetkiniz bulunmuyor");
    }

    @ExceptionHandler(UnauthorizedApprovalException.class)
    public ResponseEntity<ErrorResponseDto> handleUnauthorizedApproval(UnauthorizedApprovalException ex) {
        log.warn("Yetkisiz onay işlemi: {}", ex.getMessage());
        return build(HttpStatus.FORBIDDEN, "Bu adımı onaylama/reddetme yetkiniz yok");
    }



    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.info("Doğrulama hatası: {}", details);
        return build(HttpStatus.BAD_REQUEST, details);
    }



    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneralException(Exception ex) {

        log.error("Sistemde beklenmeyen bir hata oluştu: ", ex);

        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Sistemde beklenmeyen bir hata oluştu. Lütfen daha sonra tekrar deneyiniz.");
    }



    private ResponseEntity<ErrorResponseDto> build(HttpStatus status, String message) {
        ErrorResponseDto error = new ErrorResponseDto(
                status.value(), message, LocalDateTime.now());
        return ResponseEntity.status(status).body(error);
    }


    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNoResourceFound(NoResourceFoundException ex) {
        ErrorResponseDto body = new ErrorResponseDto(
                HttpStatus.NOT_FOUND.value(),
                "Endpoint bulunamadi: " + ex.getResourcePath(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }
}
