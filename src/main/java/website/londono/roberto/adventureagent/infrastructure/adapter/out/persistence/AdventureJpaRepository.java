package website.londono.roberto.adventureagent.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AdventureJpaRepository extends JpaRepository<AdventureJpaEntity, String> {

  @Query("SELECT DISTINCT a FROM AdventureJpaEntity a LEFT JOIN FETCH a.pictures")
  List<AdventureJpaEntity> findAllWithPictures();

  @Query("SELECT a FROM AdventureJpaEntity a LEFT JOIN FETCH a.pictures WHERE a.id = :id")
  Optional<AdventureJpaEntity> findByIdWithPictures(@Param("id") String id);

}
