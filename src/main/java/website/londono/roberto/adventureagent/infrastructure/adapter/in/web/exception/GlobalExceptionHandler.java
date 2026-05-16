package website.londono.roberto.adventureagent.infrastructure.adapter.in.web.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import website.londono.roberto.adventureagent.domain.model.DomainError;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<DomainError> handleValidationException(MethodArgumentNotValidException ex) {
    String message = ex.getBindingResult().getFieldErrors().stream()
      .map(error -> error.getField() + ": " + error.getDefaultMessage())
      .collect(Collectors.joining(", "));
    DomainError error = DomainError.VALIDATION_ERROR.withMessage(message);
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<DomainError> handleTypeMismatchException(MethodArgumentTypeMismatchException ex) {
    DomainError error = DomainError.VALIDATION_ERROR.withMessage("Tipo de argumento incorrecto: " + ex.getName());
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<DomainError> handleMissingParameterException(MissingServletRequestParameterException ex) {
    DomainError error = DomainError.VALIDATION_ERROR.withMessage("Parametro faltante: " + ex.getParameterName());
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<DomainError> handleNotReadableException(HttpMessageNotReadableException ex) {
    DomainError error = DomainError.VALIDATION_ERROR.withMessage("Cuerpo de la peticion mal formado");
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<DomainError> handleMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
    DomainError error = new DomainError("METHOD_NOT_ALLOWED", "Metodo HTTP no soportado");
    return new ResponseEntity<>(error, HttpStatus.METHOD_NOT_ALLOWED);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<DomainError> handleGeneralException(Exception exception) {
    LOG.error("Unexpected error occurred", exception);
    DomainError error = DomainError.INTERNAL_ERROR.withMessage("Ha ocurrido un error inesperado");
    return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
  }

}
