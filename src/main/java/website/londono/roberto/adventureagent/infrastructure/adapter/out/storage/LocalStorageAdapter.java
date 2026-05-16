package website.londono.roberto.adventureagent.infrastructure.adapter.out.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import website.londono.roberto.adventureagent.applications.ports.out.ImageStoragePort;
import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Result;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

@Component
@Profile("dev")
public class LocalStorageAdapter implements ImageStoragePort {

  private static final Logger LOGGER = Logger.getLogger("LocalStorageAdapter");

  @Value("${adventures.local.images-dir}")
  String imagesDir;

  @Override
  public Result<String, DomainError> saveImage(byte[] imageData, String fileName, String adventureId) {
    try {
      LOGGER.info("Saving image to local storage");
      Path picturesDirectory = Path.of(imagesDir, adventureId);
      Files.createDirectories(picturesDirectory);
      Path imagePath = picturesDirectory.resolve(fileName);
      Files.write(imagePath, imageData);
      String imageUrl = "/local-images/" + adventureId + "/" + fileName;
      LOGGER.info("Image saved locally: " + imagePath);
      LOGGER.info("Local image URL: " + imageUrl);
      return Result.success(imageUrl);
    } catch (IOException e) {
      LOGGER.severe("Failed to save image locally. ImageId= " + fileName);
      LOGGER.severe("Error: " + e);
      return Result.failure(DomainError.VALIDATION_ERROR);
    }
  }

}
