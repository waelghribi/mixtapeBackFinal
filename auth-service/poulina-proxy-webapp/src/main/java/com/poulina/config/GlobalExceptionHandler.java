package com.poulina.config;

import com.poulina.exception.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ValidationException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Optional.ofNullable;

@ControllerAdvice
public class GlobalExceptionHandler {

	private final Logger logger = LogManager.getLogger();

	@ExceptionHandler(IncorrectPasswordException.class)
	public ResponseEntity<ApiCallError<String>> handleIncorrectPasswordException(HttpServletRequest request,
			IncorrectPasswordException ex) {
		logger.error("IncorrectPasswordException {}\n", request.getRequestURI(), ex);

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
			.body(new ApiCallError<>("Incorrect password", List.of(ex.getMessage())));
	}
	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<String> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
	}

	@ExceptionHandler(PasswordMismatchException.class)
	public ResponseEntity<ApiCallError<String>> handleMissmatchPasswordException(HttpServletRequest request,
			PasswordMismatchException ex) {
		logger.error("PasswordMismatchException {}\n", request.getRequestURI(), ex);

		return ResponseEntity.status(HttpStatus.CONFLICT)
			.body(new ApiCallError<>("Password Mismatch", List.of(ex.getMessage())));
	}

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ApiCallError<String>> handleNotFoundException(HttpServletRequest request,
			NotFoundException ex) {
		logger.error("NotFoundException {}\n", request.getRequestURI(), ex);

		return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body(new ApiCallError<>("Not found exception", List.of(ex.getMessage())));
	}

	@ExceptionHandler(FailedUploadFileException.class)
	public ResponseEntity<ApiCallError<String>> handleFailedUploadFileException(HttpServletRequest request,
			NotFoundException ex) {
		logger.error("FailedUploadFileException {}\n", request.getRequestURI(), ex);

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			.body(new ApiCallError<>("FAILED_UPLOAD_FILE", List.of(ex.getMessage())));
	}

	@ExceptionHandler(RolesEnumNotFoundException.class)
	public ResponseEntity<ApiCallError<String>> handleRolesEnumNotFoundException(HttpServletRequest request,
			RolesEnumNotFoundException ex) {
		logger.error("NotRolesEnumNotFoundException {}\n", request.getRequestURI(), ex);

		return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body(new ApiCallError<>("ROLE_ENUM_NOT_FOUND", List.of(ex.getMessage())));
	}

	@ExceptionHandler(ValidationException.class)
	public ResponseEntity<ApiCallError<String>> handleValidationException(HttpServletRequest request,
			ValidationException ex) {
		logger.error("ValidationException {}\n", request.getRequestURI(), ex);

		return ResponseEntity.badRequest().body(new ApiCallError<>("Validation exception", List.of(ex.getMessage())));
	}

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ApiCallError<String>> handleUserNotFoundException(HttpServletRequest request,
			UserNotFoundException ex) {
		logger.error("UserNotFoundException {}\n", request.getRequestURI(), ex);

		return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body(new ApiCallError<>("USER_NOT_FOUND", List.of(ex.getMessage())));
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiCallError<String>> handleMissingServletRequestParameterException(
			HttpServletRequest request, MissingServletRequestParameterException ex) {
		logger.error("handleMissingServletRequestParameterException {}\n", request.getRequestURI(), ex);

		return ResponseEntity.badRequest()
			.body(new ApiCallError<>("Missing request parameter", List.of(ex.getMessage())));
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiCallError<Map<String, String>>> handleMethodArgumentTypeMismatchException(
			HttpServletRequest request, MethodArgumentTypeMismatchException ex) {
		logger.error("handleMethodArgumentTypeMismatchException {}\n", request.getRequestURI(), ex);

		var details = new HashMap<String, String>();
		details.put("paramName", ex.getName());
		details.put("paramValue", ofNullable(ex.getValue()).map(Object::toString).orElse(""));
		details.put("errorMessage", ex.getMessage());

		return ResponseEntity.badRequest().body(new ApiCallError<>("Method argument type mismatch", List.of(details)));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiCallError<Map<String, String>>> handleMethodArgumentNotValidException(
			HttpServletRequest request, MethodArgumentNotValidException ex) {
		logger.error("handleMethodArgumentNotValidException {}\n", request.getRequestURI(), ex);

		var details = new ArrayList<Map<String, String>>();
		ex.getBindingResult().getFieldErrors().forEach(fieldError -> {
			Map<String, String> detail = new HashMap<>();
			detail.put("objectName", fieldError.getObjectName());
			detail.put("field", fieldError.getField());
			detail.put("rejectedValue", "" + fieldError.getRejectedValue());
			detail.put("errorMessage", fieldError.getDefaultMessage());
			details.add(detail);
		});

		return ResponseEntity.badRequest().body(new ApiCallError<>("Method argument validation failed", details));
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiCallError<String>> handleAccessDeniedException(HttpServletRequest request,
			AccessDeniedException ex) {
		logger.error("handleAccessDeniedException {}\n", request.getRequestURI(), ex);

		return ResponseEntity.status(HttpStatus.FORBIDDEN)
			.body(new ApiCallError<>("Access denied!", List.of(ex.getMessage())));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiCallError<String>> handleInternalServerError(HttpServletRequest request, Exception ex) {
		logger.error("handleInternalServerError {}\n", request.getRequestURI(), ex);

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			.body(new ApiCallError<>("Internal server error", List.of(ex.getMessage())));
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ApiCallError<T> {

		private String message;

		private List<T> details;

	}

}
