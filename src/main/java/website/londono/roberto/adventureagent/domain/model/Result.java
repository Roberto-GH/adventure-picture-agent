package website.londono.roberto.adventureagent.domain.model;

import java.util.function.Consumer;
import java.util.function.Function;

public class Result<T, E> {

  private final T value;
  private final E error;
  private final boolean isSuccess;

  private Result(T value, E error, boolean isSuccess) {
    this.value = value;
    this.error = error;
    this.isSuccess = isSuccess;
  }

  public static <T, E> Result<T, E> success(T value) {
    return new Result<>(value, null, true);
  }

  public static <T, E> Result<T, E> failure(E error) {
    return new Result<>(null, error, false);
  }

  public boolean isSuccess() {
    return isSuccess;
  }

  public boolean isFailure() {
    return !isSuccess;
  }

  public T getValue() {
    return value;
  }

  public E getError() {
    return error;
  }

  public <U> Result<U, E> map(Function<? super T, ? extends U> mapper) {
    if (isSuccess) {
      return Result.success(mapper.apply(value));
    }
    return Result.failure(error);
  }

  public void handle(Consumer<? super T> onSuccess, Consumer<? super E> onFailure) {
    if (isSuccess) {
      onSuccess.accept(value);
    } else {
      onFailure.accept(error);
    }
  }

  public <U> Result<U, E> flatMap(Function<? super T, Result<U, E>> mapper) {
    if (isSuccess) {
      return mapper.apply(value);
    }
    return Result.failure(error);
  }

  public <U> U fold(Function<? super T, ? extends U> onSuccess, Function<? super E, ? extends U> onFailure) {
    if (isSuccess) {
      return onSuccess.apply(value);
    } else {
      return onFailure.apply(error);
    }
  }

}
