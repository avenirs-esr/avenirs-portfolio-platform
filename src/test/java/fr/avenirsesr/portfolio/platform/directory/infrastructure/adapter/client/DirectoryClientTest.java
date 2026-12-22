package fr.avenirsesr.portfolio.platform.directory.infrastructure.adapter.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.avenirsesr.portfolio.common.institution.domain.model.enums.EInstitutionType;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.common.user.domain.exceptions.ExternalUserNotFoundException;
import fr.avenirsesr.portfolio.platform.directory.infrastructure.configuration.DirectoryClientConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

class DirectoryClientTest {
  private static final UUID RENNES_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final String RENNES =
      """
      [{"id":"%s","name":"Université de Rennes","type":"PRIMARY","parentId":null}]
      """
          .formatted(RENNES_ID);
  private static final String EPPN = "arthur.lambert+test@university.com";

  private MockWebServer backOffice;
  private DirectoryClient client;
  private HttpInstitutionDirectory directory;

  @BeforeEach
  void setUp() throws IOException {
    backOffice = new MockWebServer();
    backOffice.start();
    client =
        new DirectoryClient(
            new DirectoryClientConfig()
                .directoryRestClient(
                    backOffice.url("/back-office").toString(), "key", Duration.ofMillis(500)));
    directory = new HttpInstitutionDirectory(client);
    SecurityContextHolder.getContext()
        .setAuthentication(new TestingAuthenticationToken(EPPN, null));
  }

  @AfterEach
  void tearDown() throws IOException {
    SecurityContextHolder.clearContext();
    backOffice.shutdown();
  }

  private void answers(int status, String body) {
    backOffice.enqueue(
        new MockResponse()
            .setResponseCode(status)
            .setHeader("Content-Type", "application/json")
            .setBody(body));
  }

  @Test
  void shouldAskForTheInstitutionsOfTheLoggedInUserWithTheApiKey() throws Exception {
    BddLogger.given("a back-office which knows the learner");
    answers(200, RENNES);

    BddLogger.when("asking for the institutions of the logged-in learner");
    var institutions = directory.learnerInstitutions();

    BddLogger.then("it sends the encoded eppn, the scope and the key, and reads the institutions");
    var request = backOffice.takeRequest(1, TimeUnit.SECONDS);
    assertThat(request.getRequestUrl().encodedPath())
        .isEqualTo("/back-office/internal/institutions/scope");
    assertThat(request.getRequestUrl().queryParameter("scope")).isEqualTo("LEARNER");
    assertThat(request.getPath()).contains("%2Btest");
    assertThat(request.getHeader("X-API-Key")).isEqualTo("key");
    assertThat(institutions)
        .singleElement()
        .satisfies(
            institution -> {
              assertThat(institution.id()).isEqualTo(RENNES_ID);
              assertThat(institution.name()).isEqualTo("Université de Rennes");
              assertThat(institution.type()).isEqualTo(EInstitutionType.PRIMARY);
            });
  }

  @Test
  void shouldAskForSeveralInstitutionsAtOnce() throws Exception {
    BddLogger.given("two ids of which one exists");
    UUID unknown = UUID.randomUUID();
    answers(200, RENNES);

    BddLogger.when("asking for both");
    var institutions = directory.findAllById(List.of(RENNES_ID, unknown));

    BddLogger.then("a single call returns the existing one");
    assertThat(
            backOffice.takeRequest(1, TimeUnit.SECONDS).getRequestUrl().queryParameterValues("ids"))
        .containsExactly(RENNES_ID.toString(), unknown.toString());
    assertThat(institutions).hasSize(1);
  }

  @Test
  void shouldNotCallTheBackOffice_whenNoInstitutionIsAsked() {
    BddLogger.when("asking for no institution");
    var institutions = directory.findAllById(List.of());

    BddLogger.then("nothing is called");
    assertThat(institutions).isEmpty();
    assertThat(backOffice.getRequestCount()).isZero();
  }

  @Test
  void shouldReportAnUnknownUser() {
    BddLogger.given("a back-office which does not know the user");
    answers(404, "{}");

    BddLogger.when("asking for the institutions they administer");

    BddLogger.then("the user is reported as not found");
    assertThrows(ExternalUserNotFoundException.class, () -> directory.administeredInstitutions());
  }

  @Test
  void shouldFail_whenTheBackOfficeFails() {
    BddLogger.given("a back-office in error, then one which does not answer");
    answers(500, "{}");

    BddLogger.when("asking for the institutions of the staff");

    BddLogger.then("the call fails: no access is granted nor refused by default");
    assertThrows(HttpServerErrorException.class, () -> directory.staffInstitutions());
    assertThrows(ResourceAccessException.class, () -> directory.staffInstitutions());
  }

  @Test
  void shouldRecordTheUploaderByTheirId() throws Exception {
    BddLogger.given("a back-office which knows the user");
    answers(200, "{\"id\":\"%s\"}".formatted(RENNES_ID));

    BddLogger.when("resolving the author of an upload");
    var uploader = new DirectoryFileUploaderProvider(client).currentUploaderId();

    BddLogger.then("it is the id of the user");
    assertThat(uploader).isEqualTo(RENNES_ID);
    var request = backOffice.takeRequest(1, TimeUnit.SECONDS).getRequestUrl();
    assertThat(request.encodedPath()).isEqualTo("/back-office/internal/users/id");
    assertThat(request.queryParameter("eppn")).isEqualTo(EPPN);
  }

  @Test
  void shouldRecordAStableId_whenTheUploaderIsNotAUser() {
    BddLogger.given("a back-office which does not know the uploader");
    answers(404, "{}");

    BddLogger.when("resolving the author of an upload");
    var uploader = new DirectoryFileUploaderProvider(client).currentUploaderId();

    BddLogger.then("it is an id derived from their name");
    assertThat(uploader).isEqualTo(UUID.nameUUIDFromBytes(EPPN.getBytes(StandardCharsets.UTF_8)));
  }
}
