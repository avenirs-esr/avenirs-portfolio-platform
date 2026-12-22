package fr.avenirsesr.portfolio.platform.cgu.domain.port.output.repository;

import fr.avenirsesr.portfolio.common.data.domain.port.output.repository.GenericRepositoryPort;
import fr.avenirsesr.portfolio.platform.cgu.domain.model.Cgu;
import java.util.Optional;

public interface CguRepository extends GenericRepositoryPort<Cgu> {
  Optional<Cgu> findLatest();
}
