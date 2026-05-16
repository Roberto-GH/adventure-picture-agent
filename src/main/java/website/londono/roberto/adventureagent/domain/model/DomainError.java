package website.londono.roberto.adventureagent.domain.model;

public record DomainError(String code, String message) {

  public static final DomainError VALIDATION_ERROR = new DomainError("VALIDATION_ERROR", "Error de validacion");
  public static final DomainError DATABASE_ERROR = new DomainError("DATABASE_ERROR", "Error al persistir en base de datos");
  public static final DomainError NOT_FOUND = new DomainError("NOT_FOUND", "Aventura no encontrada");
  public static final DomainError INTERNAL_ERROR = new DomainError("INTERNAL_ERROR", "Error interno del servidor");

  public DomainError withMessage(String message) {
    return new DomainError(this.code, message);
  }

}
