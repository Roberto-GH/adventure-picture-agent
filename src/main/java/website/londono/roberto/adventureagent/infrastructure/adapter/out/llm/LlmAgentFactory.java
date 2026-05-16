package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import com.google.adk.agents.LlmAgent;

public interface LlmAgentFactory {
    LlmAgent imageAnalizerAgent();
    LlmAgent pictureCreatorAgent(String adventureId);
    LlmAgent poiGoogleMapsAgent();
    LlmAgent createTitleAgent(String context);
}
