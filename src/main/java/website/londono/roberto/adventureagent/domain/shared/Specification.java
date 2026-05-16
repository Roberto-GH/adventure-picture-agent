package website.londono.roberto.adventureagent.domain.shared;

public interface Specification<T> {
  boolean isSatisfiedBy(T value);
  String getMessage();
}
