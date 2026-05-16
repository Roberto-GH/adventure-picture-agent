package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Picture;
import website.londono.roberto.adventureagent.domain.model.Result;

import java.util.Map;

public interface AdkResultMapper {
    Result<Picture, DomainError> mapToPicture(Map<String, Object> adkState);
    String mapToTitle(Map<String, Object> adkState);
}
