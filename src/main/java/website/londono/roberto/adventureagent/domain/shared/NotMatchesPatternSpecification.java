package website.londono.roberto.adventureagent.domain.shared;

public class NotMatchesPatternSpecification implements Specification<String> {
  private final String pattern;
  private final String customMessage;

  public NotMatchesPatternSpecification(String pattern, String customMessage) {
    this.pattern = pattern;
    this.customMessage = customMessage;
  }

  @Override
  public boolean isSatisfiedBy(String value) {
    return value == null || !value.matches(pattern);
  }

  @Override
  public String getMessage() {
    return customMessage;
  }
}
