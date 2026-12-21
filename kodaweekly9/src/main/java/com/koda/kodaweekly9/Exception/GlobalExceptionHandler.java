package com.koda.kodaweekly9.Exception;

import java.io.UncheckedIOException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import com.koda.kodaweekly9.auth.exception.RoleNotFoundException;
import com.koda.kodaweekly9.category.exception.CategoryIdNotFoundException;
import com.koda.kodaweekly9.storage.exception.AttachmentException;
import com.koda.kodaweekly9.supportteam.exception.SupportInactiveException;
import com.koda.kodaweekly9.supportteam.exception.SupportTeamNotFoundCodeException;
import com.koda.kodaweekly9.supportteam.exception.SupportTeamNotFoundIdException;
import com.koda.kodaweekly9.supportteammember.exception.StmNotFoundException;
import com.koda.kodaweekly9.ticket.exception.DuplicateException;
import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;
import com.koda.kodaweekly9.ticket.exception.NotFoundTicketException;
import com.koda.kodaweekly9.ticket.exception.TicketRuleViolationException;

import lombok.extern.slf4j.Slf4j;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(AttachmentException.class)
    public ResponseEntity<ProblemDetail> handleAttachment(AttachmentException e) {
        return problem(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler(NotFoundTicketException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(NotFoundTicketException e) {
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ProblemDetail> handleInvalidRequest(InvalidRequestException e) {
        return problem(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(TicketRuleViolationException.class)
    public ResponseEntity<ProblemDetail> handleBusinessRule(TicketRuleViolationException e) {
        return problem(HttpStatus.valueOf(422), e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ProblemDetail> handleUploadSize(MaxUploadSizeExceededException e) {
        return problem(HttpStatus.CONTENT_TOO_LARGE, "Upload exceeds the allowed size");
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ProblemDetail> handleMissingPart(MissingServletRequestPartException e) {

        return problem(HttpStatus.BAD_REQUEST, "Required multipart part is missing");
    }

    @ExceptionHandler(UncheckedIOException.class)
    public ResponseEntity<ProblemDetail> handleStorageError(UncheckedIOException e) {
        log.error("File processing I/O failure", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to process file");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");

        return problem(
                HttpStatus.BAD_REQUEST,
                message);
    }

    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<ProblemDetail> handleDuplicate(DuplicateException e) {
        return problem(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleInvalidJson(
            HttpMessageNotReadableException e) {

        return problem(
                HttpStatus.BAD_REQUEST,
                "Invalid JSON request. Cek property names dan tipe data."
        );
    }

    @ExceptionHandler(SupportTeamNotFoundCodeException.class)
    public ResponseEntity<ProblemDetail> handleSupportTeamNotFound(SupportTeamNotFoundCodeException e){
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }
    @ExceptionHandler(SupportTeamNotFoundIdException.class)
    public ResponseEntity<ProblemDetail> handleSupportTeamIdNotFound(SupportTeamNotFoundIdException e){
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(SupportInactiveException.class)
    public  ResponseEntity<ProblemDetail> handleInactive(SupportInactiveException e){
        return problem(HttpStatus.CONFLICT, e.getMessage());
    }


    @ExceptionHandler(CategoryIdNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleCategoryNotFound(CategoryIdNotFoundException e){
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleRoleNotFound(RoleNotFoundException e){
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(StmNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleStmNotFound(StmNotFoundException e){
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleOptimisticLock(
            ObjectOptimisticLockingFailureException ex) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setTitle("Data Conflict");
        problem.setDetail(
            "Ticket telah diubah oleh pengguna lain. Silakan refresh data."
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }


    private ResponseEntity<ProblemDetail> problem(
            HttpStatus status,
            String message) {

        ProblemDetail detail = ProblemDetail.forStatusAndDetail(
                status,
                message);

        return ResponseEntity
                .status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(detail);
    }
}
