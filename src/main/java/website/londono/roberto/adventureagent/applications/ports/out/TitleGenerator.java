package website.londono.roberto.adventureagent.applications.ports.out;

import website.londono.roberto.adventureagent.domain.model.Picture;
import java.util.List;

public interface TitleGenerator {
    String generateTitle(List<Picture> pictures);
}
