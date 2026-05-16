package website.londono.roberto.adventureagent.domain.shared;

public class IsNotEmptySpecification implements Specification<String> {

  private final String fieldName;

  public IsNotEmptySpecification(String fieldName) {
    this.fieldName = fieldName;
  }

  @Override
  public boolean isSatisfiedBy(String value) {
    return value != null && !value.isBlank();
  }

  @Override
  public String getMessage() {
    return "El campo " + fieldName + " no puede estar vacio";
  }

}
