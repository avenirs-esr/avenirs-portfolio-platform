package fr.avenirsesr.portfolio.platform.additionalskill.domain.port.input;

import fr.avenirsesr.portfolio.common.language.domain.model.enums.ELanguage;
import fr.avenirsesr.portfolio.platform.additionalskill.domain.model.AdditionalSkillConfiguration;
import java.util.Map;

public interface AdditionalSkillConfigurationService {
  AdditionalSkillConfiguration getConfiguration();

  Map<ELanguage, AdditionalSkillConfiguration> getConfigurationWithAllTranslations();

  void postConfiguration(Map<ELanguage, AdditionalSkillConfiguration> configurations);
}
