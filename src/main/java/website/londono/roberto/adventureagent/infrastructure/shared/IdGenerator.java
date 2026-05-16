package website.londono.roberto.adventureagent.infrastructure.shared;

import org.springframework.stereotype.Component;
import org.sqids.Sqids;
import website.londono.roberto.adventureagent.applications.ports.out.IdGeneratorPort;

import java.util.List;
import java.util.Random;

@Component
public class IdGenerator implements IdGeneratorPort {

  @Override
  public String generateId() {
    Sqids sqids = Sqids.builder().build();
    return sqids.encode(List.of(new Random().nextLong(0, Integer.MAX_VALUE)));
  }

}
