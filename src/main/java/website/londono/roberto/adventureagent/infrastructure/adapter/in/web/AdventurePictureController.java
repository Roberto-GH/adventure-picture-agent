package website.londono.roberto.adventureagent.infrastructure.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import website.londono.roberto.adventureagent.applications.ports.in.AdventureUseCase;
import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.ImageInput;
import website.londono.roberto.adventureagent.infrastructure.adapter.out.persistence.mapper.AdventureEntityMapper;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/adventures")
public class AdventurePictureController {

  private final AdventureUseCase adventureUseCase;
  private final AdventureEntityMapper adventureEntityMapper;

  public AdventurePictureController(AdventureUseCase adventureUseCase, AdventureEntityMapper adventureEntityMapper) {
    this.adventureUseCase = adventureUseCase;
    this.adventureEntityMapper = adventureEntityMapper;
  }

  @PostMapping
  public ResponseEntity<?> createAdventure(@RequestParam("files") List<MultipartFile> files) {
    if (files.isEmpty()) {
      return ResponseEntity.badRequest().body("Por favor, selecciona un archivo.");
    }
    List<ImageInput> pictures = files.stream().map(f -> {
      try {
        return new ImageInput(f.getBytes(), f.getOriginalFilename(), f.getContentType());
      } catch (IOException e) {
        return null;
      }
    }).collect(Collectors.toList());

    if (pictures.contains(null)) {
      return new ResponseEntity<>(DomainError.INTERNAL_ERROR.withMessage("Error al procesar los archivos de imagen"), HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return adventureUseCase
      .createAdventure(pictures)
      .fold(
        adventure -> new ResponseEntity<>(adventureEntityMapper.toResponseDtoFromDomain(adventure), HttpStatus.CREATED),
        error -> {
          if ("VALIDATION_ERROR".equals(error.code())) {
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
          }
          return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
      );
  }

  @GetMapping("/{adventureId}")
  public ResponseEntity<?> getAdventure(@PathVariable String adventureId) {
    return adventureUseCase.getAdventure(adventureId)
      .fold(
        adventure -> new ResponseEntity<>(adventureEntityMapper.toResponseDtoFromDomain(adventure), HttpStatus.OK),
        error -> {
          if ("NOT_FOUND".equals(error.code())) {
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
          }
          if ("VALIDATION_ERROR".equals(error.code())) {
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
          }
          return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
      );
  }

  @GetMapping
  public ResponseEntity<?> listAdventures() {
    return adventureUseCase.getListAdventures()
      .fold(
        adventures -> new ResponseEntity<>(adventureEntityMapper.toResponseDtoListFromDomain(adventures), HttpStatus.OK),
        error -> {
          if ("VALIDATION_ERROR".equals(error.code())) {
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
          }
          return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
      );
  }

}
