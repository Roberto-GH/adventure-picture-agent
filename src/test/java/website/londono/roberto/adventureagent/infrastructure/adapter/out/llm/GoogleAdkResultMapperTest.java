package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Picture;
import website.londono.roberto.adventureagent.domain.model.Result;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GoogleAdkResultMapperTest {

    private GoogleAdkResultMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new GoogleAdkResultMapper();
    }

    @Test
    void shouldParseJsonWithMarkdownBlocks() {
        // Given
        String markdownJson = "```json\n" +
                "{\n" +
                "  \"description\": \"Un grupo de personas en Guatape\",\n" +
                "  \"location\": \"Guatape, Colombia\"\n" +
                "}\n" +
                "```";
        Map<String, Object> state = new HashMap<>();
        state.put(GoogleAdkConstants.OUTPUT_KEY_DESCRIPTION_AND_LOCATION, markdownJson);
        state.put(GoogleAdkConstants.OUTPUT_KEY_IMAGE_ID, "123");
        state.put(GoogleAdkConstants.OUTPUT_KEY_COMIC_ILLUSTRATION, "http://image.url");
        state.put(GoogleAdkConstants.OUTPUT_KEY_POINTS_OF_INTEREST, "Piedra del Penol");

        // When
        Result<Picture, DomainError> result = mapper.mapToPicture(state);

        // Then
        assertTrue(result.isSuccess(), "Result should be success");
        Picture picture = result.getValue();
        assertEquals("Un grupo de personas en Guatape", picture.getDescription());
        assertEquals("Guatape, Colombia", picture.getLocation());
    }

    @Test
    void shouldHandlePlainJson() {
        // Given
        String plainJson = "{\"description\": \"Test desc\", \"location\": \"Test loc\"}";
        Map<String, Object> state = new HashMap<>();
        state.put(GoogleAdkConstants.OUTPUT_KEY_DESCRIPTION_AND_LOCATION, plainJson);
        state.put(GoogleAdkConstants.OUTPUT_KEY_IMAGE_ID, "123");
        state.put(GoogleAdkConstants.OUTPUT_KEY_COMIC_ILLUSTRATION, "http://image.url");
        state.put(GoogleAdkConstants.OUTPUT_KEY_POINTS_OF_INTEREST, "POI");

        // When
        Result<Picture, DomainError> result = mapper.mapToPicture(state);

        // Then
        assertTrue(result.isSuccess(), "Result should be success for plain json");
        assertEquals("Test desc", result.getValue().getDescription());
        assertEquals("Test loc", result.getValue().getLocation());
    }

    @Test
    void shouldHandleMalformedJsonGracefully() {
        // Given
        String malformed = "This is not json { \"description\": \"partial\" ";
        Map<String, Object> state = new HashMap<>();
        state.put(GoogleAdkConstants.OUTPUT_KEY_DESCRIPTION_AND_LOCATION, malformed);
        state.put(GoogleAdkConstants.OUTPUT_KEY_IMAGE_ID, "123");
        state.put(GoogleAdkConstants.OUTPUT_KEY_COMIC_ILLUSTRATION, "http://image.url");
        state.put(GoogleAdkConstants.OUTPUT_KEY_POINTS_OF_INTEREST, "POI");

        // When
        Result<Picture, DomainError> result = mapper.mapToPicture(state);

        // Then
        assertTrue(result.isSuccess(), "Result should be success even if JSON is malformed (fallback used)");
        assertEquals("No description available", result.getValue().getDescription());
        assertEquals("Unknown location", result.getValue().getLocation());
    }

    @Test
    void shouldCleanTitleFromAgentPrefixAndMarkdown() {
        // Given
        String messyTitle = "title_generator_agent: **Guatape: Color y Conexion**";
        Map<String, Object> state = new HashMap<>();
        state.put(GoogleAdkConstants.OUTPUT_KEY_TITLE, messyTitle);

        // When
        String result = mapper.mapToTitle(state);

        // Then
        assertEquals("Guatape: Color y Conexion", result);
    }

    @Test
    void shouldCleanTitleFromQuotes() {
        // Given
        String quotedTitle = "\"Aventura en el Bosque\"";
        Map<String, Object> state = new HashMap<>();
        state.put(GoogleAdkConstants.OUTPUT_KEY_TITLE, quotedTitle);

        // When
        String result = mapper.mapToTitle(state);

        // Then
        assertEquals("Aventura en el Bosque", result);
    }
}
