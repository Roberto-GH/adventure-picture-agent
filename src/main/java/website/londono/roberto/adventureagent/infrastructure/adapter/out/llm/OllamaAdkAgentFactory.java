package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import com.google.adk.agents.LlmAgent;
import com.google.adk.models.langchain4j.LangChain4j;
import com.google.adk.tools.GoogleMapsTool;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.Part;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import io.reactivex.rxjava3.core.Maybe;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import website.londono.roberto.adventureagent.applications.ports.out.IdGeneratorPort;
import website.londono.roberto.adventureagent.applications.ports.out.ImageStoragePort;
import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Result;
import website.londono.roberto.adventureagent.infrastructure.shared.PromptLoader;

import java.util.List;
import java.util.logging.Logger;

@Component
@Profile("local")
public class OllamaAdkAgentFactory implements LlmAgentFactory {

  private static final Logger LOGGER = Logger.getLogger("OllamaAdkAgentFactory");

  private final ImageStoragePort imageStoragePort;
  private final IdGeneratorPort idGeneratorPort;
  private final PromptLoader promptLoader;

  @Value("${ollama.base-url:http://localhost:11434}")
  private String ollamaBaseUrl;

  @Value("${ollama.model:gemma3:4b}")
  private String ollamaModel;

  public OllamaAdkAgentFactory(ImageStoragePort imageStoragePort, IdGeneratorPort idGeneratorPort, PromptLoader promptLoader) {
    this.imageStoragePort = imageStoragePort;
    this.idGeneratorPort = idGeneratorPort;
    this.promptLoader = promptLoader;
  }

  private LangChain4j buildOllamaModel() {
    ChatModel chatModel = OpenAiChatModel.builder().baseUrl(ollamaBaseUrl).modelName(ollamaModel).build();
    return new LangChain4j(chatModel);
  }

  @Override
  public LlmAgent imageAnalizerAgent() {
    return LlmAgent
      .builder()
      .model(buildOllamaModel())
      .name(GoogleAdkConstants.IMAGE_ANALYZER_AGENT)
      .instruction(promptLoader.load(GoogleAdkConstants.IMAGE_ANALYZER_AGENT + ".prompt"))
      .outputKey(GoogleAdkConstants.OUTPUT_KEY_DESCRIPTION_AND_LOCATION)
      .build();
  }

  @Override
  public LlmAgent pictureCreatorAgent(String adventureId) {
    // Generación de imágenes sigue usando Gemini (Ollama no soporta generación de imágenes)
    return LlmAgent
      .builder()
      .model(GoogleAdkConstants.GEMINI_3_1_FLASH_IMAGE_PREVIEW_MODEL)
      .name(GoogleAdkConstants.PICTURE_CREATOR_AGENT)
      .instruction(promptLoader.load(GoogleAdkConstants.PICTURE_CREATOR_AGENT + ".prompt"))
      .generateContentConfig(GenerateContentConfig.builder().responseModalities("IMAGE").build())
      .outputKey(GoogleAdkConstants.OUTPUT_KEY_COMIC_ILLUSTRATION)
      .afterModelCallback(
        (callbackContext, llmResponse) ->
          Maybe.fromOptional(llmResponse.content()
            .flatMap(Content::parts)
            .stream()
            .flatMap(List::stream)
            .filter(part -> part.inlineData().isPresent())
            .findFirst()
            .flatMap(part -> part.inlineData().flatMap(io -> io.data().map(data -> {
              String imageId = idGeneratorPort.generateId();
              callbackContext.state().put(GoogleAdkConstants.OUTPUT_KEY_IMAGE_ID, imageId);
              Result<String, DomainError> saveResult = imageStoragePort.saveImage(data, imageId + ".png", adventureId);
              if (saveResult.isSuccess()) {
                return llmResponse.toBuilder()
                    .content(Content.fromParts(Part.fromText(saveResult.getValue())))
                    .build();
              } else {
                LOGGER.severe("Error al guardar la imagen: " + saveResult.getError().message());
                return null;
              }
            })))
        ))
      .build();
  }

  @Override
  public LlmAgent poiGoogleMapsAgent() {
    return LlmAgent
      .builder()
      .model(buildOllamaModel())
      .name(GoogleAdkConstants.POINTS_OF_INTEREST_AGENT)
      .instruction(promptLoader.load(GoogleAdkConstants.POINTS_OF_INTEREST_AGENT + ".prompt"))
      .tools(new GoogleMapsTool())
      .outputKey(GoogleAdkConstants.OUTPUT_KEY_POINTS_OF_INTEREST)
      .build();
  }

  @Override
  public LlmAgent createTitleAgent(String context) {
    return LlmAgent
      .builder()
      .model(buildOllamaModel())
      .name(GoogleAdkConstants.TITTLE_GENERATOR_AGENT_AGENT)
      .instruction(promptLoader.load(GoogleAdkConstants.TITTLE_GENERATOR_AGENT_AGENT + ".prompt") + context)
      .outputKey(GoogleAdkConstants.OUTPUT_KEY_TITLE)
      .build();
  }

}
