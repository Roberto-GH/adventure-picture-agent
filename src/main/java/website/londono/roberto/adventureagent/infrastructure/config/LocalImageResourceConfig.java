package website.londono.roberto.adventureagent.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@Profile("dev")
public class LocalImageResourceConfig implements WebMvcConfigurer {

  @Value("${adventures.local.images-dir}")
  private String imagesDir;

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    registry.addResourceHandler("/local-images/**")
        .addResourceLocations("file:" + imagesDir + "/");
  }
}
