package fr.avenirsesr.portfolio.platform.websitecontent.domain.port.input;

import fr.avenirsesr.portfolio.common.language.domain.model.enums.ELanguage;
import fr.avenirsesr.portfolio.platform.websitecontent.domain.model.AlertConfiguration;
import fr.avenirsesr.portfolio.platform.websitecontent.domain.model.BuildLifeProjectConfiguration;
import java.util.Map;
import java.util.Optional;

public interface WebsiteContentConfigurationService {
  BuildLifeProjectConfiguration getLifeProjectConfiguration();

  Map<ELanguage, BuildLifeProjectConfiguration> getLifeProjectConfigurationWithAllTranslations();

  void postLifeProjectConfiguration(Map<ELanguage, BuildLifeProjectConfiguration> configuration);

  Optional<AlertConfiguration> getAlertConfiguration();

  AlertConfiguration putAlertConfiguration(AlertConfiguration alertConfiguration);

  Optional<String> getDisplayedAlertMessage();
}
