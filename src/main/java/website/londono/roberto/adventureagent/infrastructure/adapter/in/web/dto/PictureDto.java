package website.londono.roberto.adventureagent.infrastructure.adapter.in.web.dto;

public record PictureDto(
  String fileName,
  String description,
  String location,
  String mimeType,
  String imageUrl,
  String pointsOfInterest
) {}
