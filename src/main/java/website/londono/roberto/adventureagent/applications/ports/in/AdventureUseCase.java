package website.londono.roberto.adventureagent.applications.ports.in;

import website.londono.roberto.adventureagent.domain.model.Adventure;
import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Result;
import website.londono.roberto.adventureagent.domain.model.ImageInput;

import java.util.List;

public interface AdventureUseCase {

  Result<Adventure, DomainError> createAdventure(List<ImageInput> pictures);
  Result<List<Adventure>, DomainError> getListAdventures();
  Result<Adventure, DomainError> getAdventure(String id);

}
