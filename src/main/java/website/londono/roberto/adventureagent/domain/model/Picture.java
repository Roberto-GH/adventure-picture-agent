package website.londono.roberto.adventureagent.domain.model;

import website.londono.roberto.adventureagent.domain.shared.IsNotEmptySpecification;
import website.londono.roberto.adventureagent.domain.shared.Validator;

public class Picture {

  private final String fileName;
  private final String description;
  private final String location;
  private final String mimeType;
  private final String imageUrl;
  private final String pointsOfInterest;

  private Picture(String fileName, String description, String location, String mimeType, String imageUrl, String pointsOfInterest) {
    this.fileName = fileName;
    this.description = description;
    this.location = location;
    this.mimeType = mimeType;
    this.imageUrl = imageUrl;
    this.pointsOfInterest = pointsOfInterest;
  }

  public static Result<Picture, DomainError> create(String fileName, String description, String location, String mimeType, String imageUrl, String pointsOfInterest) {
    return new Validator()
      .validate(fileName, new IsNotEmptySpecification("File name"))
      .validate(description, new IsNotEmptySpecification("Description"))
      .validate(location, new IsNotEmptySpecification("Location"))
      .validate(mimeType, new IsNotEmptySpecification("MimeType"))
      .validate(imageUrl, new IsNotEmptySpecification("ImageUrl"))
      .validate(pointsOfInterest, new IsNotEmptySpecification("Points Of Interest"))
      .result(new Picture(fileName, description, location, mimeType, imageUrl, pointsOfInterest));
  }

  public String getFileName() {
    return fileName;
  }

  public String getDescription() {
    return description;
  }

  public String getLocation() {
    return location;
  }

  public String getMimeType() {
    return mimeType;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public String getPointsOfInterest() {
    return pointsOfInterest;
  }

}
