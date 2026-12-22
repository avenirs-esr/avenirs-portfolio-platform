package fr.avenirsesr.portfolio.platform.configuration.domain.port.output.repository;

import fr.avenirsesr.portfolio.common.data.domain.port.output.repository.GenericRepositoryPort;
import fr.avenirsesr.portfolio.platform.configuration.domain.model.Configuration;
import fr.avenirsesr.portfolio.platform.configuration.domain.model.EConfigurationScope;
import java.util.List;

public interface ConfigurationRepository extends GenericRepositoryPort<Configuration> {
  List<Configuration> inScope(EConfigurationScope scope);

  long countAllInScope(EConfigurationScope scope);
}
