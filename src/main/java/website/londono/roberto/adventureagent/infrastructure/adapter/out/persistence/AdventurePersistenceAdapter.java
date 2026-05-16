package website.londono.roberto.adventureagent.infrastructure.adapter.out.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import website.londono.roberto.adventureagent.applications.ports.out.AdventureRepository;
import website.londono.roberto.adventureagent.domain.model.Adventure;
import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Result;
import website.londono.roberto.adventureagent.infrastructure.adapter.out.persistence.mapper.AdventureEntityMapper;

import java.util.List;

@Component
public class AdventurePersistenceAdapter implements AdventureRepository {

  private static final Logger LOG = LoggerFactory.getLogger(AdventurePersistenceAdapter.class);
  private final AdventureJpaRepository jpaRepository;
  private final AdventureEntityMapper adventureEntityMapper;

  public AdventurePersistenceAdapter(AdventureJpaRepository jpaRepository, AdventureEntityMapper adventureEntityMapper) {
    this.jpaRepository = jpaRepository;
    this.adventureEntityMapper = adventureEntityMapper;
  }

  @Override
  public Result<Adventure, DomainError> save(Adventure adventure) {
    try {
      AdventureJpaEntity entityToSave = adventureEntityMapper.toEntity(adventure);
      AdventureJpaEntity savedEntity = jpaRepository.save(entityToSave);
      return Result.success(adventureEntityMapper.toDomain(savedEntity));
    } catch (Exception e) {
      LOG.error("Error al persistir el adventure en base de datos", e);
      return Result.failure(DomainError.DATABASE_ERROR);
    }
  }

  @Override
  public Result<List<Adventure>, DomainError> findAll() {
    try {
      List<AdventureJpaEntity> entities = jpaRepository.findAllWithPictures();
      return Result.success(adventureEntityMapper.toDomainList(entities));
    } catch (Exception e) {
      LOG.error("Error al obtener las aventuras de la base de datos", e);
      return Result.failure(DomainError.DATABASE_ERROR);
    }
  }

  @Override
  public Result<Adventure, DomainError> findById(String id) {
    try {
      return jpaRepository.findByIdWithPictures(id)
        .map(entity -> Result.<Adventure, DomainError>success(adventureEntityMapper.toDomain(entity)))
        .orElseGet(() -> Result.failure(DomainError.NOT_FOUND));
    } catch (Exception e) {
      LOG.error("Error al obtener la aventura {} de la base de datos", id, e);
      return Result.failure(DomainError.DATABASE_ERROR);
    }
  }

}
