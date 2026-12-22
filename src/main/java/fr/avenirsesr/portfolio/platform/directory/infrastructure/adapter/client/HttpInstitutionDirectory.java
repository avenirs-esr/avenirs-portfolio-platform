package fr.avenirsesr.portfolio.platform.directory.infrastructure.adapter.client;

import fr.avenirsesr.portfolio.common.error.domain.exception.UserNotFoundException;
import fr.avenirsesr.portfolio.common.institution.application.adapter.dto.InstitutionDTO;
import fr.avenirsesr.portfolio.common.institution.application.adapter.mapper.InstitutionDTOMapper;
import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReadModel;
import fr.avenirsesr.portfolio.platform.directory.infrastructure.adapter.client.DirectoryClient.Scope;
import fr.avenirsesr.portfolio.platform.tool.domain.port.output.InstitutionDirectory;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HttpInstitutionDirectory implements InstitutionDirectory {
  private final DirectoryClient directoryClient;

  @Override
  public List<InstitutionReadModel> findAllById(Collection<UUID> institutionIds) {
    return toReadModels(directoryClient.institutionsById(institutionIds));
  }

  @Override
  public List<InstitutionReadModel> learnerInstitutions() {
    return institutionsOf(Scope.LEARNER);
  }

  @Override
  public List<InstitutionReadModel> staffInstitutions() {
    return institutionsOf(Scope.STAFF);
  }

  @Override
  public List<InstitutionReadModel> administeredInstitutions() {
    return institutionsOf(Scope.ADMINISTRATOR);
  }

  private List<InstitutionReadModel> institutionsOf(Scope scope) {
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null) {
      throw new UserNotFoundException();
    }
    return toReadModels(directoryClient.institutionsOf(authentication.getName(), scope));
  }

  private static List<InstitutionReadModel> toReadModels(List<InstitutionDTO> institutions) {
    return institutions.stream().map(InstitutionDTOMapper::toReadModel).toList();
  }
}
