package fr.avenirsesr.portfolio.platform.tool.domain.port.output.repository;

import fr.avenirsesr.portfolio.common.data.domain.model.PageCriteria;
import fr.avenirsesr.portfolio.common.data.domain.model.PagedResult;
import fr.avenirsesr.portfolio.common.data.domain.port.output.repository.GenericRepositoryPort;
import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReadModel;
import fr.avenirsesr.portfolio.platform.tool.domain.model.EToolType;
import fr.avenirsesr.portfolio.platform.tool.domain.model.Tool;
import java.util.Collection;

public interface ToolRepository extends GenericRepositoryPort<Tool> {
  PagedResult<Tool> findAllNational(PageCriteria pageCriteria);

  PagedResult<Tool> findAllOfInstitutions(
      Collection<InstitutionReadModel> institutions, EToolType type, PageCriteria pageCriteria);

  PagedResult<Tool> findAllNationalOrOfInstitutions(
      Collection<InstitutionReadModel> institutions, EToolType type, PageCriteria pageCriteria);
}
