package com.makefire.anonymous.config.web.advice;

import com.makefire.anonymous.exception.BadRequestException;
import com.makefire.anonymous.exception.DuplicateException;
import com.makefire.anonymous.exception.ModelNotFoundException;
import com.makefire.anonymous.rest.RestSupport;
import com.makefire.anonymous.rest.core.ApiError;
import com.makefire.anonymous.rest.core.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import jakarta.persistence.RollbackException;
import tools.jackson.core.exc.StreamReadException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletResponse;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends RestSupport {

    @ExceptionHandler(value = {BadRequestException.class, IllegalArgumentException.class, IndexOutOfBoundsException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResult<?> handleBadRequest(Exception e) {
        log.info("BadRequest Exception, message: {{}}", e.getMessage());
        return ApiResult.ERROR(e, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = {AuthenticationException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiResult<?> unAuthorized(Exception e, HttpServletResponse response) {
        log.info("AuthenticationException Exception, message: {{}}", e.getMessage());
        return ApiResult.ERROR(e, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(value = {AccessDeniedException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResult<?> gone(Exception e) {
        log.info("AccessDeniedException Exception, message: {{}}", e.getMessage());
        return ApiResult.ERROR(e, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(value = {ModelNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResult<?> handleNotFound(Exception e) {
        log.info("ModelNotFoundException Exception, message: {{}}", e.getMessage());
        return ApiResult.ERROR(e, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = {Exception.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResult<?> handleInternalServerError(Exception e) {
        log.info("Exception, message: {{}}", e.getMessage());
        log.debug("Unhandled request exception", e);
        return ApiResult.ERROR(legacyErrorMessage(e), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public void handleMissingResource(HttpServletResponse response) throws java.io.IOException {
        response.sendError(HttpStatus.NOT_FOUND.value());
    }

    // These exception messages are part of the existing error envelope. Spring 7 no longer
    // includes nested causes in the same format; preserve only the known public messages.
    private static String legacyErrorMessage(Exception exception) {
        Throwable cause = exception.getCause();
        if (exception instanceof HttpRequestMethodNotSupportedException methodError) {
            return "Request method '" + methodError.getMethod() + "' not supported";
        }
        if (exception instanceof TransactionSystemException && cause instanceof RollbackException) {
            return "Could not commit JPA transaction; nested exception is javax.persistence.RollbackException: Error while committing the transaction";
        }
        if (exception instanceof InvalidDataAccessApiUsageException && cause instanceof IllegalArgumentException
                && "The given id must not be null".equals(cause.getMessage())) {
            return "The given id must not be null!; nested exception is java.lang.IllegalArgumentException: The given id must not be null!";
        }
        if (exception instanceof MethodArgumentTypeMismatchException mismatch
                && mismatch.getValue() instanceof String && mismatch.getRequiredType() == Long.class
                && cause instanceof NumberFormatException) {
            return "Failed to convert value of type 'java.lang.String' to required type 'java.lang.Long'"
                    + "; nested exception is " + cause;
        }
        if (exception instanceof HttpMessageNotReadableException && cause instanceof StreamReadException eof
                && eof.getOriginalMessage().startsWith("Unexpected end-of-input") && eof.getLocation() != null) {
            var location = eof.getLocation();
            String message = eof.getOriginalMessage();
            // The wire message uses the old exception name; this is not a class reference.
            String legacyExceptionName = String.join(".", "com", "fasterxml", "jackson", "core", "io", "JsonEOFException");
            return "JSON parse error: " + message + "; nested exception is " + legacyExceptionName + ": "
                    + message + "\n at [Source: (org.springframework.util.StreamUtils$NonClosingInputStream); line: "
                    + location.getLineNr() + ", column: " + location.getColumnNr() + "]";
        }
        return exception.getMessage();
    }

    @ExceptionHandler(value = {DuplicateException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResult<ApiError> handleConflict(Exception e) {
        log.info("Conflict Exception, message: {{}}", e.getMessage());
        return ApiResult.ERROR(e, HttpStatus.CONFLICT);
    }
}