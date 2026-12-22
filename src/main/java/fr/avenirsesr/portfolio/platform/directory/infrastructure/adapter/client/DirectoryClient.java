package fr.avenirsesr.portfolio.platform.directory.infrastructure.adapter.client;

import fr.avenirsesr.portfolio.common.institution.application.adapter.dto.InstitutionDTO;
import fr.avenirsesr.portfolio.common.user.domain.exceptions.ExternalUserNotFoundException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/** Calls the back-office, which owns the users and the institutions. */
@Component
@RequiredArgsConstructor
public class DirectoryClient {
  private static final ParameterizedTypeReference<List<InstitutionDTO>> INSTITUTIONS =
      new ParameterizedTypeReference<>() {};

  private final RestClient directoryRestClient;

  /** Why a user is entitled to an institution: same names as in the back-office. */
  public enum Scope {
    LEARNER,
    STAFF,
    ADMINISTRATOR
  }

  private record UserId(UUID id) {}

  public List<InstitutionDTO> institutionsById(Collection<UUID> institutionIds) {
    if (institutionIds.isEmpty()) {
      return List.of();
    }
    return directoryRestClient
        .get()
        .uri(uri -> uri.path("/internal/institutions").queryParam("ids", institutionIds).build())
        .retrieve()
        .body(INSTITUTIONS);
  }

  public List<InstitutionDTO> institutionsOf(String eppn, Scope scope) {
    try {
      return directoryRestClient
          .get()
          .uri("/internal/institutions/scope?eppn={eppn}&scope={scope}", eppn, scope)
          .retrieve()
          .body(INSTITUTIONS);
    } catch (HttpClientErrorException.NotFound e) {
      throw new ExternalUserNotFoundException();
    }
  }

  public Optional<UUID> userIdOf(String eppn) {
    try {
      UserId user =
          directoryRestClient
              .get()
              .uri("/internal/users/id?eppn={eppn}", eppn)
              .retrieve()
              .body(UserId.class);
      return Optional.of(user.id());
    } catch (HttpClientErrorException.NotFound e) {
      return Optional.empty();
    }
  }
}
