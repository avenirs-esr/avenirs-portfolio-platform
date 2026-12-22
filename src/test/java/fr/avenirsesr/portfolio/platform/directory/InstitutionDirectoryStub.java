package fr.avenirsesr.portfolio.platform.directory;

import fr.avenirsesr.portfolio.common.institution.domain.data.InstitutionReadModel;
import fr.avenirsesr.portfolio.common.institution.domain.model.enums.EInstitutionType;
import fr.avenirsesr.portfolio.platform.tool.domain.port.output.InstitutionDirectory;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Plays the back-office in the integration tests: two universities, each with an IUT. */
@Primary
@Component
public class InstitutionDirectoryStub implements InstitutionDirectory {
  public static final String RENNES_UAI = "0350001A";
  public static final String RENNES_IUT_UAI = "0350002B";
  public static final String BORDEAUX_UAI = "0330001C";
  public static final String BORDEAUX_IUT_UAI = "0330002D";
  public static final String RENNES_LEARNER_EPPN = "arthur.lambert@university.com";
  public static final String BORDEAUX_LEARNER_EPPN = "sophie.charpentier@university.com";
  public static final String RENNES_STAFF_EPPN = "ethan.perrin@university.com";

  private final Map<String, InstitutionReadModel> institutions = new HashMap<>();
  private final Map<String, Set<String>> learners = new HashMap<>();
  private final Map<String, Set<String>> staff = new HashMap<>();
  private final Map<String, Set<String>> administrators = new HashMap<>();

  public InstitutionDirectoryStub() {
    primary(RENNES_UAI, "Université de Rennes");
    secondary(RENNES_IUT_UAI, "Université de Rennes - IUT", RENNES_UAI);
    primary(BORDEAUX_UAI, "Université de Bordeaux");
    secondary(BORDEAUX_IUT_UAI, "Université de Bordeaux - IUT", BORDEAUX_UAI);
    reset();
  }

  public final void reset() {
    List.of(learners, staff, administrators).forEach(Map::clear);
    affiliateLearner(RENNES_LEARNER_EPPN, RENNES_UAI);
    affiliateLearner(BORDEAUX_LEARNER_EPPN, BORDEAUX_UAI);
    staff.put(RENNES_STAFF_EPPN, new LinkedHashSet<>(Set.of(RENNES_UAI)));
  }

  public InstitutionReadModel byUai(String uai) {
    return institutions.get(uai);
  }

  public void affiliateLearner(String eppn, String uai) {
    learners.computeIfAbsent(eppn, key -> new LinkedHashSet<>()).add(uai);
  }

  public void administer(String eppn, String uai) {
    administrators.computeIfAbsent(eppn, key -> new LinkedHashSet<>()).add(uai);
  }

  @Override
  public List<InstitutionReadModel> findAllById(Collection<UUID> institutionIds) {
    return institutions.values().stream().filter(i -> institutionIds.contains(i.id())).toList();
  }

  @Override
  public List<InstitutionReadModel> learnerInstitutions() {
    return ofLoggedInUser(learners)
        .flatMap(
            institution ->
                Stream.concat(
                    Stream.of(institution),
                    findAllById(
                        institution.parentId() == null
                            ? List.of()
                            : List.of(institution.parentId()))
                        .stream()))
        .distinct()
        .toList();
  }

  @Override
  public List<InstitutionReadModel> staffInstitutions() {
    return withComponents(ofLoggedInUser(staff));
  }

  @Override
  public List<InstitutionReadModel> administeredInstitutions() {
    return withComponents(ofLoggedInUser(administrators));
  }

  private Stream<InstitutionReadModel> ofLoggedInUser(Map<String, Set<String>> affiliations) {
    String eppn = SecurityContextHolder.getContext().getAuthentication().getName();
    return affiliations.getOrDefault(eppn, Set.of()).stream().map(institutions::get);
  }

  private List<InstitutionReadModel> withComponents(Stream<InstitutionReadModel> parents) {
    return parents
        .flatMap(
            parent ->
                Stream.concat(
                    Stream.of(parent),
                    institutions.values().stream().filter(i -> parent.id().equals(i.parentId()))))
        .distinct()
        .toList();
  }

  private void primary(String uai, String name) {
    institutions.put(
        uai, new InstitutionReadModel(UUID.randomUUID(), name, EInstitutionType.PRIMARY, null));
  }

  private void secondary(String uai, String name, String parentUai) {
    institutions.put(
        uai,
        new InstitutionReadModel(
            UUID.randomUUID(), name, EInstitutionType.SECONDARY, byUai(parentUai).id()));
  }
}
