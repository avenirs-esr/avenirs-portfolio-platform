package fr.avenirsesr.portfolio.platform.trace.domain.port.input;

import fr.avenirsesr.portfolio.common.configuration.domain.model.TraceConfiguration;

public interface TraceConfigurationService {
  TraceConfiguration getTraceConfiguration();

  void postTraceConfiguration(TraceConfiguration traceConfiguration);
}
