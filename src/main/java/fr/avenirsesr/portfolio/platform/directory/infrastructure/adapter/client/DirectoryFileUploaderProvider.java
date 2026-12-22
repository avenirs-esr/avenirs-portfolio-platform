package fr.avenirsesr.portfolio.platform.directory.infrastructure.adapter.client;

import fr.avenirsesr.portfolio.common.error.domain.exception.UserNotFoundException;
import fr.avenirsesr.portfolio.common.file.domain.port.output.service.FileUploaderProvider;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DirectoryFileUploaderProvider implements FileUploaderProvider {
  private final DirectoryClient directoryClient;

  @Override
  public UUID currentUploaderId() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null) {
      throw new UserNotFoundException();
    }
    String principal = authentication.getName();
    return directoryClient
        .userIdOf(principal)
        .orElseGet(() -> UUID.nameUUIDFromBytes(principal.getBytes(StandardCharsets.UTF_8)));
  }
}
