package website.londono.roberto.adventureagent.infrastructure.adapter.out.persistence.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import website.londono.roberto.adventureagent.domain.model.Adventure;
import website.londono.roberto.adventureagent.domain.model.Picture;
import website.londono.roberto.adventureagent.domain.model.Result;
import website.londono.roberto.adventureagent.infrastructure.adapter.in.web.dto.AdventureResponseDto;
import website.londono.roberto.adventureagent.infrastructure.adapter.in.web.dto.PictureDto;
import website.londono.roberto.adventureagent.infrastructure.adapter.out.persistence.AdventureJpaEntity;
import website.londono.roberto.adventureagent.infrastructure.adapter.out.persistence.PictureJpaEntity;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class AdventureEntityMapper {

  public abstract AdventureJpaEntity toEntity(Adventure adventure);

  public Adventure toDomain(AdventureJpaEntity adventureJpaEntity) {
    List<Picture> pictures = adventureJpaEntity.getPictures()
      .stream()
      .map(a -> Picture.create(a.getFileName(), a.getDescription(), a.getLocation(), a.getMimeType(), a.getImageUrl(), a.getPointsOfInterest()))
      .filter(Result::isSuccess)
      .map(Result::getValue)
      .toList();
    return Adventure.create(adventureJpaEntity.getId(), adventureJpaEntity.getTitle(), pictures)
        .getValue(); // Since it's from DB, we assume it's valid
  }

  public abstract List<Adventure> toDomainList(List<AdventureJpaEntity> entities);

  @Mapping(source = "id", target = "adventureId")
  public abstract AdventureResponseDto toResponseDto(AdventureJpaEntity entity);

  public abstract List<AdventureResponseDto> toResponseDtoList(List<AdventureJpaEntity> entities);

  @Mapping(source = "id", target = "adventureId")
  public abstract AdventureResponseDto toResponseDtoFromDomain(Adventure adventure);

  public abstract List<AdventureResponseDto> toResponseDtoListFromDomain(List<Adventure> adventures);

  public abstract PictureDto toPictureDtoFromDomain(Picture picture);

  public abstract PictureDto toPictureDto(PictureJpaEntity pictureJpaEntity);
}
