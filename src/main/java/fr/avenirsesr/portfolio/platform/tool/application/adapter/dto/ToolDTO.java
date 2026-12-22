package fr.avenirsesr.portfolio.platform.tool.application.adapter.dto;

import fr.avenirsesr.portfolio.common.file.application.adapter.dto.FileDTO;
import fr.avenirsesr.portfolio.common.institution.application.adapter.dto.InstitutionReferenceDTO;
import fr.avenirsesr.portfolio.platform.tool.domain.model.EToolType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

@Schema(requiredProperties = {"id", "name", "description", "url", "type", "createdAt", "updatedAt"})
public record ToolDTO(
    UUID id,
    String name,
    String description,
    String url,
    @Schema(ref = "#/components/schemas/EToolType") EToolType type,
    InstitutionReferenceDTO institution,
    FileDTO banner,
    Instant createdAt,
    Instant updatedAt) {}
