package website.londono.roberto.adventureagent.domain.model;

import website.londono.roberto.adventureagent.domain.shared.IsNotEmptyListSpecification;
import website.londono.roberto.adventureagent.domain.shared.IsNotEmptySpecification;
import website.londono.roberto.adventureagent.domain.shared.Validator;

import java.util.List;

public class Adventure {

  private final String id;
  private final String title;
  private final List<Picture> pictures;

  private Adventure(String id, String title, List<Picture> pictures) {
    this.id = id;
    this.title = title;
    this.pictures = pictures;
  }

  public static Result<Adventure, DomainError> create(String id, String title, List<Picture> pictures) {
    return new Validator()
      .validate(id, new IsNotEmptySpecification("Id"))
      .validate(title, new IsNotEmptySpecification("Title"))
      .validate(pictures, new IsNotEmptyListSpecification("pictures"))
      .result(new Adventure(id, title, pictures));
  }

  public String getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public List<Picture> getPictures() {
    return pictures;
  }

}
