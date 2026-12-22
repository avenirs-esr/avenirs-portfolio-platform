package fr.avenirsesr.portfolio.platform;

import fr.avenirsesr.portfolio.platform.directory.InstitutionDirectoryStub;
import java.security.Principal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
public abstract class ContainerConfigurationTest {
  @Autowired protected InstitutionDirectoryStub institutionDirectory;

  @BeforeEach
  void resetDirectory() {
    institutionDirectory.reset();
  }

  protected static Principal uuidPrincipal() {
    return () -> UUID.randomUUID().toString();
  }
}
