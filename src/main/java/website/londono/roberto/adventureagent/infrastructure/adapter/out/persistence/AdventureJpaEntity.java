package website.londono.roberto.adventureagent.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "adventures")
@Getter
@Setter
public class AdventureJpaEntity {

  @Id
  private String id;
  private String title;
  @OneToMany(cascade = CascadeType.ALL)
  private List<PictureJpaEntity> pictures;

}
