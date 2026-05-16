package website.londono.roberto.adventureagent.applications.ports.out;

import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.ImageInput;
import website.londono.roberto.adventureagent.domain.model.Picture;
import website.londono.roberto.adventureagent.domain.model.Result;

public interface PictureAnalyzer {

  Result<Picture, DomainError> analyzePicture(ImageInput image, String adventureId);

}
