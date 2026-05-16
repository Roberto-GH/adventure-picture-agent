package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import com.google.adk.agents.LlmAgent;
import com.google.adk.apps.App;
import org.springframework.stereotype.Component;
import website.londono.roberto.adventureagent.applications.ports.out.PictureAnalyzer;
import website.londono.roberto.adventureagent.applications.ports.out.TitleGenerator;
import website.londono.roberto.adventureagent.domain.model.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class GoogleAdkAgent implements PictureAnalyzer, TitleGenerator {

  private final LlmAgentFactory agentFactory;
  private final AdkWorkflowOrchestrator workflowOrchestrator;
  private final AdkRunnerService runnerService;
  private final AdkResultMapper resultMapper;

  public GoogleAdkAgent(LlmAgentFactory agentFactory, AdkWorkflowOrchestrator workflowOrchestrator, AdkRunnerService runnerService, AdkResultMapper resultMapper) {
    this.agentFactory = agentFactory;
    this.workflowOrchestrator = workflowOrchestrator;
    this.runnerService = runnerService;
    this.resultMapper = resultMapper;
  }

  @Override
  public Result<Picture, DomainError> analyzePicture(ImageInput image, String adventureId) {
    LlmAgent imageAnalizerAgent = agentFactory.imageAnalizerAgent();
    LlmAgent pictureCreatorAgent = agentFactory.pictureCreatorAgent(adventureId);
    LlmAgent poiGoogleMapsAgent = agentFactory.poiGoogleMapsAgent();
    App adventureApp = workflowOrchestrator.orchestrateAnalysis(imageAnalizerAgent, pictureCreatorAgent, poiGoogleMapsAgent);
    Map<String, Object> state = runnerService.runAdkWorkflow(adventureApp, image, adventureId);
    return resultMapper.mapToPicture(state);
  }

  @Override
  public String generateTitle(List<Picture> pictures) {
    String context = pictures
      .stream()
      .map(p -> p.getDescription() + " at " + p.getLocation())
      .collect(Collectors.joining("; "));
    LlmAgent titleAgent = agentFactory.createTitleAgent(context);
    App titleApp = workflowOrchestrator.orchestrateTitleGeneration(titleAgent);
    Map<String, Object> state = runnerService.runTitleWorkflow(titleApp);
    return resultMapper.mapToTitle(state);
  }

}
