package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import com.google.adk.agents.LlmAgent;
import com.google.adk.apps.App;

public interface AdkWorkflowOrchestrator {
    App orchestrateAnalysis(LlmAgent imageAnalizerAgent, LlmAgent pictureCreatorAgent, LlmAgent poiGoogleMapsAgent);
    App orchestrateTitleGeneration(LlmAgent titleAgent);
}
