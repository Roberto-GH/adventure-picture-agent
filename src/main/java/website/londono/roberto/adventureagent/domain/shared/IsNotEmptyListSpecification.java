package website.londono.roberto.adventureagent.domain.shared;

import java.util.List;

public class IsNotEmptyListSpecification implements Specification<List<?>> {

  private final String fieldName;

  public IsNotEmptyListSpecification(String fieldName) {
    this.fieldName = fieldName;
  }

  @Override
  public boolean isSatisfiedBy(List<?> value) {
    return value != null && !value.isEmpty();
  }

  @Override
  public String getMessage() {
    return "El campo " + fieldName + " no puede estar vacio";
  }

}
