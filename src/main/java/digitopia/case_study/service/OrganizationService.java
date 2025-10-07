package digitopia.case_study.service;

import digitopia.case_study.entity.Organization;
import digitopia.case_study.entity.CompanySize;
import digitopia.case_study.entity.User;
import digitopia.case_study.repository.MembershipRepository;
import digitopia.case_study.repository.OrganizationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;

    private final MembershipRepository membershipRepository;

    @Transactional
    public Organization create(Organization org, UUID actorId) {
        log.info("org create name={} reg={} by={}", org.getOrganizationName(), org.getRegistryNumber(), actorId);
        sanitize(org);
        org.setCreatedBy(actorId);
        org.setUpdatedBy(actorId);
        return organizationRepository.save(org);
    }

    public Organization get(UUID id) {
        log.debug("org get id={}", id);
        return organizationRepository.findById(id).orElseThrow();
    }

    @Transactional
    public Organization update(UUID id, Organization patch,UUID actorId) {
        log.info("org update id={} by={}", id, actorId);
        var o = organizationRepository.findById(id).orElseThrow();
        if (patch.getOrganizationName() != null) o.setOrganizationName(patch.getOrganizationName());
        if (patch.getRegistryNumber() != null) o.setRegistryNumber(patch.getRegistryNumber());
        if (patch.getContactEmail() != null) o.setContactEmail(patch.getContactEmail());
        if (patch.getCompanySize() != null) o.setCompanySize(patch.getCompanySize());
        if (patch.getYearFounded() != null) o.setYearFounded(patch.getYearFounded());
        sanitize(o);
        o.setUpdatedBy(actorId);
        return organizationRepository.save(o);
    }

    @Transactional
    public void delete(UUID id, UUID actorId) {
        log.info("org delete id={} by={}", id, actorId);
        organizationRepository.deleteById(id);
    }

    public Page<Organization> search(String normalizedName, Integer year, CompanySize size, Pageable pageable) {
        log.debug("org search nrm={} year={} size={} page={} ps={}",
                normalizedName, year, size, pageable.getPageNumber(), pageable.getPageSize());
        String q = normalizedName == null ? null : normalizedName.toLowerCase(Locale.ROOT);
        return organizationRepository.search(q, year, size, pageable);
    }

    public Organization byRegistry(String registryNumber) {
        log.debug("org byRegistry reg={}", registryNumber);
        return organizationRepository.findByRegistryNumber(registryNumber).orElseThrow();
    }

    public List<User> usersOf(UUID orgId) {
        log.debug("org users id={}", orgId);
        return membershipRepository.findUsersByOrganizationId(orgId);
    }

    private void sanitize(Organization o) {
        if (o.getContactEmail() != null) o.setContactEmail(o.getContactEmail().trim());
        // normalizedOrgName computed in entity callbacks
    }
}
