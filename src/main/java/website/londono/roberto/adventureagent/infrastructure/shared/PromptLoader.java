package website.londono.roberto.adventureagent.infrastructure.shared;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class PromptLoader {

  public String load(String path) {
    try {
      Resource resource = new ClassPathResource("prompts/" + path);
      return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new RuntimeException("No se pudo cargar el prompt: " + path, e);
    }
  }

}
