package website.londono.roberto.adventureagent.infrastructure.adapter.out.llm;

import com.google.adk.apps.App;
import com.google.adk.events.Event;
import com.google.adk.runner.InMemoryRunner;
import com.google.adk.runner.Runner;
import com.google.adk.sessions.InMemorySessionService;
import com.google.adk.sessions.Session;
import com.google.adk.sessions.SessionKey;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import io.reactivex.rxjava3.core.Flowable;
import org.springframework.stereotype.Component;
import website.londono.roberto.adventureagent.domain.model.ImageInput;

import java.util.List;
import java.util.Map;

@Component
public class InMemoryAdkRunnerService implements AdkRunnerService {

    @Override
    public Map<String, Object> runAdkWorkflow(App app, ImageInput image, String adventureId) {
        InMemorySessionService sessionService = new InMemorySessionService();
        Runner runner = InMemoryRunner.builder().app(app).sessionService(sessionService).build();
        SessionKey sessionKey = new SessionKey(GoogleAdkConstants.ADVENTURE_APP_NAME, GoogleAdkConstants.ADVENTURE_USER, adventureId);
        Session session = runner.sessionService().createSession(sessionKey).blockingGet();
        Flowable<Event> eventFlowable = runner
          .runAsync(
            session.userId(),
            session.id(),
            Content.fromParts(Part.fromBytes(image.image(), image.contentType()), Part.fromText("Analyze this image."))
          );
        eventFlowable.ignoreElements().blockingAwait();
        session = runner.sessionService().getSession(sessionKey, null).blockingGet();
        return session.state();
    }

    @Override
    public Map<String, Object> runTitleWorkflow(App app) {
        InMemorySessionService sessionService = new InMemorySessionService();
        Runner runner = InMemoryRunner.builder().app(app).sessionService(sessionService).build();
        SessionKey sessionKey = new SessionKey("title_generator_app", GoogleAdkConstants.ADVENTURE_USER, "title_gen");
        Session session = runner.sessionService().createSession(sessionKey).blockingGet();
        Flowable<Event> eventFlowable = runner.runAsync(session.userId(), session.id(), Content
          .builder()
          .parts(List.of(Part.fromText("Generate a title for this adventure.")))
          .build());
        eventFlowable.ignoreElements().blockingAwait();
        session = runner.sessionService().getSession(sessionKey, null).blockingGet();
        return session.state();
    }
}
