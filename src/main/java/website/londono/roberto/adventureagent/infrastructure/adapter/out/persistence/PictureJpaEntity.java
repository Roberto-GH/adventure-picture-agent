package website.londono.roberto.adventureagent.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "pictures")
@Getter
@Setter
public class PictureJpaEntity {

  @Id
  private String fileName;
  @Column(columnDefinition = "TEXT")
  private String description;
  @Column(length = 1000)
  private String location;
  private String mimeType;
  @Column(length = 1000)
  private String imageUrl;
  @Column(columnDefinition = "TEXT")
  private String pointsOfInterest;

}
