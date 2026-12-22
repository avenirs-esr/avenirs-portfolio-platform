package fr.avenirsesr.portfolio.platform.configuration.domain.port.input.service;

import fr.avenirsesr.portfolio.common.language.domain.model.enums.ELanguage;
import fr.avenirsesr.portfolio.platform.configuration.domain.model.Configuration;
import fr.avenirsesr.portfolio.platform.configuration.domain.model.EConfigurationScope;
import java.util.List;
import java.util.Map;

public interface ConfigurationTranslationService {
  Map<ELanguage, List<Configuration>> findInScopeWithAllTranslations(EConfigurationScope scope);

  void buildAndSaveTranslatedEntities(
      Map<ELanguage, List<Configuration>> domains, EConfigurationScope scope);
}
