package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import com.google.adk.apps.App;
import website.londono.roberto.adventureagent.domain.model.ImageInput;

import java.util.Map;

public interface AdkRunnerService {
    Map<String, Object> runAdkWorkflow(App app, ImageInput image, String adventureId);
    Map<String, Object> runTitleWorkflow(App app);
}
