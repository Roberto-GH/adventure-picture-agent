package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Picture;
import website.londono.roberto.adventureagent.domain.model.Result;

import java.util.Map;
import java.util.logging.Logger;

@Component
public class GoogleAdkResultMapper implements AdkResultMapper {

  private static final Logger LOGGER = Logger.getLogger("GoogleAdkResultMapper");
  private final ObjectMapper objectMapper = new ObjectMapper();

  private String cleanJson(String input) {
    if (input == null || input.isBlank()) {
      return "{}";
    }
    String trimmed = input.trim();
    int start = trimmed.indexOf('{');
    int end = trimmed.lastIndexOf('}');
    if (start != -1 && end != -1 && end > start) {
      return trimmed.substring(start, end + 1);
    }
    return trimmed;
  }

  @Override
  public Result<Picture, DomainError> mapToPicture(Map<String, Object> adkState) {
    String pointsOfInterest = (String) adkState.get(GoogleAdkConstants.OUTPUT_KEY_POINTS_OF_INTEREST);
    String descriptionAndLocationJson = (String) adkState.get(GoogleAdkConstants.OUTPUT_KEY_DESCRIPTION_AND_LOCATION);
    String imageId = (String) adkState.get(GoogleAdkConstants.OUTPUT_KEY_IMAGE_ID);
    String imageUrl = (String) adkState.get(GoogleAdkConstants.OUTPUT_KEY_COMIC_ILLUSTRATION);
    String description;
    String location;
    try {
      String cleanedJson = cleanJson(descriptionAndLocationJson);
      ImageAnalysisResponse response = objectMapper.readValue(cleanedJson, ImageAnalysisResponse.class);
      description = response.description();
      location = response.location();
    } catch (Exception e) {
      LOGGER.severe("Error parsing description and location JSON: " + e.getMessage() + ". Raw content: " + descriptionAndLocationJson);
      description = "No description available";
      location = "Unknown location";
    }
    if (imageUrl == null || imageUrl.isBlank()) {
      return Result.failure(DomainError.INTERNAL_ERROR.withMessage("No se pudo generar la imagen de la aventura"));
    }
    return Picture.create(imageId, description, location, "image/png", imageUrl, pointsOfInterest);
  }

  @Override
  public String mapToTitle(Map<String, Object> adkState) {
    String title = (String) adkState.get(GoogleAdkConstants.OUTPUT_KEY_TITLE);
    if (title == null || title.isBlank()) {
      return "Adventure";
    }
    return title.replaceAll("(?i)^title_generator_agent:\\s*", "") // Elimina el prefijo del agente
      .replaceAll("\\*\\*", "")                           // Elimina negritas
      .replace("\"", "")                                  // Elimina comillas
      .trim();
  }

}
