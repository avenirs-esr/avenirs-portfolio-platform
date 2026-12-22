package fr.avenirsesr.portfolio.platform.tool.infrastructure.adapter.specification;

import fr.avenirsesr.portfolio.platform.tool.infrastructure.adapter.model.ToolEntity;
import java.util.Collection;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class ToolSpecification {
  private ToolSpecification() {}

  public static Specification<ToolEntity> isNational() {
    return (root, query, criteriaBuilder) -> criteriaBuilder.isNull(root.get("institutionId"));
  }

  public static Specification<ToolEntity> withInstitutionIds(Collection<UUID> institutionIds) {
    return (root, query, criteriaBuilder) ->
        institutionIds == null || institutionIds.isEmpty()
            ? criteriaBuilder.disjunction()
            : root.get("institutionId").in(institutionIds);
  }
}
