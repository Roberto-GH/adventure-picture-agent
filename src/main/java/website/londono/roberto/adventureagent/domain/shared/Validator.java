package website.londono.roberto.adventureagent.domain.shared;

import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Result;

import java.util.ArrayList;
import java.util.List;

public class Validator {

  private final List<String> errors = new ArrayList<>();

  public <T> Validator validate(T value, Specification<T> specification) {
    if (!specification.isSatisfiedBy(value)) {
      errors.add(specification.getMessage());
    }
    return this;
  }

  public <T> Result<T, DomainError> result(T successValue) {
    if (errors.isEmpty()) {
      return Result.success(successValue);
    }
    String message = String.join(", ", errors);
    return Result.failure(DomainError.VALIDATION_ERROR.withMessage(message));
  }

}
