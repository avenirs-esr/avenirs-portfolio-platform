package fr.avenirsesr.portfolio.platform.configuration.domain.model;

import fr.avenirsesr.portfolio.common.configuration.domain.model.EConfiguration;

public interface ETypedConfiguration extends EConfiguration {
  EConfigurationValueType getValueType();
}
