package fr.avenirsesr.portfolio.platform.directory.infrastructure.configuration;

import fr.avenirsesr.portfolio.common.security.infrastructure.adapter.model.AvenirsSecurityHeaders;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class DirectoryClientConfig {

  /** Short timeouts: the tools are read within a transaction, which holds a database connection. */
  @Bean
  public RestClient directoryRestClient(
      @Value("${avenirs.back-office.base-url}") String baseUrl,
      @Value("${avenirs.back-office.api-key}") String apiKey,
      @Value("${avenirs.back-office.timeout:5s}") Duration timeout) {
    var requestFactory =
        new JdkClientHttpRequestFactory(
            HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(timeout)
                .build());
    requestFactory.setReadTimeout(timeout);
    return RestClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader(AvenirsSecurityHeaders.API_KEY, apiKey)
        .requestFactory(requestFactory)
        .build();
  }
}
