package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ImageAnalysisResponse(
    @JsonProperty("description") String description,
    @JsonProperty("location") String location
) {
    public ImageAnalysisResponse {
        if (description == null) description = "";
        if (location == null) location = "";
    }
}
