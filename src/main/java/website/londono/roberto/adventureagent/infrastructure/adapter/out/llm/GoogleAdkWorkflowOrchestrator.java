package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import com.google.adk.agents.LlmAgent;
import com.google.adk.agents.ParallelAgent;
import com.google.adk.agents.SequentialAgent;
import com.google.adk.apps.App;
import com.google.adk.plugins.LoggingPlugin;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GoogleAdkWorkflowOrchestrator implements AdkWorkflowOrchestrator {

  @Override
  public App orchestrateAnalysis(LlmAgent imageAnalizerAgent, LlmAgent pictureCreatorAgent, LlmAgent poiGoogleMapsAgent) {
    ParallelAgent poiAndPictureFlow = ParallelAgent
      .builder()
      .name(GoogleAdkConstants.POI_AND_ADVENTURE_FLOW_PARALlEL_AGENT)
      .subAgents(poiGoogleMapsAgent, pictureCreatorAgent)
      .build();
    SequentialAgent mainFlow = SequentialAgent
      .builder()
      .name(GoogleAdkConstants.MAIN_FLOW_SEQUENTIAL_AGENT)
      .subAgents(imageAnalizerAgent, poiAndPictureFlow)
      .build();
    return App
      .builder()
      .name(GoogleAdkConstants.ADVENTURE_APP_NAME)
      .plugins(List.of(new LoggingPlugin(GoogleAdkConstants.ADVENTURE_APP_NAME)))
      .rootAgent(mainFlow)
      .build();
  }

  @Override
  public App orchestrateTitleGeneration(LlmAgent titleAgent) {
    return App
      .builder()
      .name(GoogleAdkConstants.TITLE_GENERATOR_APP_NAME)
      .plugins(List.of(new LoggingPlugin(GoogleAdkConstants.TITLE_GENERATOR_APP_NAME)))
      .rootAgent(titleAgent).build();
  }

}
