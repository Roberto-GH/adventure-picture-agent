package website.londono.roberto.adventureagent.applications.ports.out;

import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Result;

public interface ImageStoragePort {

    Result<String, DomainError> saveImage(byte[] imageData, String fileName, String adventureId);

}
