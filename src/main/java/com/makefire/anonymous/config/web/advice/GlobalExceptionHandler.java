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
import tools.jackson.core.exc.UnexpectedEndOfInputException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.persistence.RollbackException;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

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
        e.printStackTrace();
        return ApiResult.ERROR(legacyErrorMessage(e), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public void handleMissingResource(HttpServletResponse response) throws IOException {
        response.sendError(HttpStatus.NOT_FOUND.value());
    }

    /** Keep the existing public error messages independent of framework exception wording. */
    private String legacyErrorMessage(Exception exception) {
        if (exception instanceof HttpRequestMethodNotSupportedException method) {
            return "Request method '" + method.getMethod() + "' not supported";
        }
        if (exception instanceof MethodArgumentTypeMismatchException mismatch
                && mismatch.getCause() instanceof NumberFormatException cause) {
            return "Failed to convert value of type '" + mismatch.getValue().getClass().getName()
                    + "' to required type '" + mismatch.getRequiredType().getName() + "'"
                    + "; nested exception is " + cause;
        }
        if (exception instanceof TransactionSystemException transaction
                && transaction.getCause() instanceof RollbackException) {
            // Do not expose the additional validation details Hibernate now attaches to the rollback.
            return exception.getMessage() + "; nested exception is javax.persistence.RollbackException: "
                    + "Error while committing the transaction";
        }
        if (exception instanceof HttpMessageNotReadableException unreadable
                && unreadable.getCause() instanceof UnexpectedEndOfInputException eof && eof.getLocation() != null) {
            var location = eof.getLocation();
            // Render the historical wire label; the exception handled here is Jackson 3's EOF type.
            String legacyParserType = String.join(".", "com.fasterxml.jackson", "core.io", "JsonEOFException");
            return exception.getMessage() + "; nested exception is " + legacyParserType + ": "
                    + eof.getOriginalMessage() + "\n at [Source: (org.springframework.util.StreamUtils$NonClosingInputStream); line: "
                    + location.getLineNr() + ", column: " + location.getColumnNr() + "]";
        }
        if ("The given id must not be null".equals(exception.getMessage())
                && exception.getCause() instanceof IllegalArgumentException) {
            return "The given id must not be null!; nested exception is java.lang.IllegalArgumentException: The given id must not be null!";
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