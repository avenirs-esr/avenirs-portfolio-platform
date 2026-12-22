package fr.avenirsesr.portfolio.platform.directory;

import fr.avenirsesr.portfolio.common.file.domain.port.output.service.FileUploaderProvider;
import java.util.UUID;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** Author of the files uploaded by the integration tests, without calling the back-office. */
@Primary
@Component
public class FileUploaderProviderStub implements FileUploaderProvider {
  private static final UUID UPLOADER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000aa");

  @Override
  public UUID currentUploaderId() {
    return UPLOADER_ID;
  }
}
