package website.londono.roberto.adventureagent.infrastructure.adapter.in.web.dto;

import java.util.List;

public record AdventureResponseDto(
  String adventureId,
  String title,
  List<PictureDto> pictures
) {}
