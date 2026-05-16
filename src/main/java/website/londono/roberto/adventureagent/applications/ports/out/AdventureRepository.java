package website.londono.roberto.adventureagent.applications.ports.out;

import java.util.List;
import website.londono.roberto.adventureagent.domain.model.*;

public interface AdventureRepository {

  Result<Adventure, DomainError> save(Adventure adventure);
  Result<List<Adventure>, DomainError> findAll();
  Result<Adventure, DomainError> findById(String id);

}
