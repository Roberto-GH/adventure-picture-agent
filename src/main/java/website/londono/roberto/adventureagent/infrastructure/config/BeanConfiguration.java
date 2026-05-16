package website.londono.roberto.adventureagent.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import website.londono.roberto.adventureagent.applications.ports.in.AdventureUseCase;
import website.londono.roberto.adventureagent.applications.ports.out.AdventureRepository;
import website.londono.roberto.adventureagent.applications.ports.out.IdGeneratorPort;
import website.londono.roberto.adventureagent.applications.ports.out.PictureAnalyzer;
import website.londono.roberto.adventureagent.applications.ports.out.TitleGenerator;
import website.londono.roberto.adventureagent.applications.usecase.AdventureService;

@Configuration
public class BeanConfiguration {

  @Bean
  public AdventureUseCase adeventureUseCase(PictureAnalyzer pictureAnalyzer, AdventureRepository adventureRepository, TitleGenerator titleGenerator, IdGeneratorPort idGenerator) {
    return new AdventureService(pictureAnalyzer, adventureRepository, titleGenerator, idGenerator);
  }

  

}
