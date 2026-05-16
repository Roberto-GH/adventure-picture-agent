package website.londono.roberto.adventureagent.applications.usecase;

import website.londono.roberto.adventureagent.applications.ports.in.AdventureUseCase;
import website.londono.roberto.adventureagent.applications.ports.out.AdventureRepository;
import website.londono.roberto.adventureagent.applications.ports.out.IdGeneratorPort;
import website.londono.roberto.adventureagent.applications.ports.out.PictureAnalyzer;
import website.londono.roberto.adventureagent.applications.ports.out.TitleGenerator;
import website.londono.roberto.adventureagent.domain.model.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

public class AdventureService implements AdventureUseCase {

  private static final Logger LOGGER = Logger.getLogger("AdventureService");

  private final PictureAnalyzer pictureAnalyzer;
  private final AdventureRepository adventureRepository;
  private final TitleGenerator titleGenerator;
  private final IdGeneratorPort idGenerator;
  private final ExecutorService executorService;

  public AdventureService(PictureAnalyzer pictureAnalyzer, AdventureRepository adventureRepository, TitleGenerator titleGenerator, IdGeneratorPort idGenerator) {
    this.pictureAnalyzer = pictureAnalyzer;
    this.adventureRepository = adventureRepository;
    this.titleGenerator = titleGenerator;
    this.idGenerator = idGenerator;
    this.executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
  }

  @Override
  public Result<Adventure, DomainError> createAdventure(List<ImageInput> images) {
    String adventureId = idGenerator.generateId();
    List<CompletableFuture<Result<Picture, DomainError>>> pictureFutures = images
      .stream()
      .map(imageInput -> CompletableFuture.supplyAsync(() -> pictureAnalyzer.analyzePicture(imageInput, adventureId), executorService))
      .toList();
    CompletableFuture<Void> allOf = CompletableFuture.allOf(pictureFutures.toArray(new CompletableFuture[0]));
    try {
      allOf.join();
      List<Picture> pictures = pictureFutures.stream()
          .map(CompletableFuture::join)
          .filter(Result::isSuccess)
          .map(Result::getValue)
          .toList();
      String title = titleGenerator.generateTitle(pictures);
      Result<Adventure, DomainError> result = Adventure.create(adventureId, title, pictures);
      if (result.isSuccess()) {
        return adventureRepository.save(result.getValue());
      }
      return result;
    } catch (Exception e) {
      LOGGER.severe("Error processing images asynchronously: " + e.getMessage());
      return Result.failure(DomainError.VALIDATION_ERROR.withMessage("Error processing images: " + e.getMessage()));
    }
  }

  @Override
  public Result<List<Adventure>, DomainError> getListAdventures() {
    return adventureRepository.findAll();
  }

  @Override
  public Result<Adventure, DomainError> getAdventure(String id) {
    return adventureRepository.findById(id);
  }
}
