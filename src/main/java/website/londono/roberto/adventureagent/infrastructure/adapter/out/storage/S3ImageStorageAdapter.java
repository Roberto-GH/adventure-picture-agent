package website.londono.roberto.adventureagent.infrastructure.adapter.out.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import website.londono.roberto.adventureagent.applications.ports.out.ImageStoragePort;
import website.londono.roberto.adventureagent.domain.model.DomainError;
import website.londono.roberto.adventureagent.domain.model.Result;

import java.util.logging.Logger;

@Component
@Profile("prod")
public class S3ImageStorageAdapter implements ImageStoragePort {

  private static final Logger LOGGER = Logger.getLogger("S3ImageStorageAdapter");

  private final S3Client s3Client;

  @Value("${aws.s3.bucket}")
  private String bucket;

  @Value("${aws.s3.region}")
  private String region;

  public S3ImageStorageAdapter(S3Client s3Client) {
    this.s3Client = s3Client;
  }

  @Override
  public Result<String, DomainError> saveImage(byte[] imageData, String fileName, String adventureId) {
    try {
      String key = adventureId + "/" + fileName;
      s3Client.putObject(
          PutObjectRequest.builder()
              .bucket(bucket)
              .key(key)
              .contentType("image/png")
              .build(),
          RequestBody.fromBytes(imageData)
      );
      String imageUrl = String.format("https://%s.s3.%s.amazonaws.com/%s", bucket, region, key);
      LOGGER.info("Image uploaded to S3: " + imageUrl);
      return Result.success(imageUrl);
    } catch (Exception e) {
      LOGGER.severe("Failed to upload image to S3: " + e.getMessage());
      return Result.failure(DomainError.INTERNAL_ERROR);
    }
  }
}
