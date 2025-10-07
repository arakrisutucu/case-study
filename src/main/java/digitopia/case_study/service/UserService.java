package digitopia.case_study.service;

import digitopia.case_study.entity.Organization;
import digitopia.case_study.entity.User;
import digitopia.case_study.repository.MembershipRepository;
import digitopia.case_study.repository.UserRepository;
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
public class UserService {

    private final UserRepository userRepository;

    private final MembershipRepository membershipRepository;

    @Transactional
    public User create(User u, UUID actorId) {
        log.info("user create email={} status={} by={}", u.getEmail(), u.getStatus(), actorId);
        sanitize(u);
        u.setCreatedBy(actorId);
        u.setUpdatedBy(actorId);
        return userRepository.save(u);
    }

    public User get(UUID id) {
        log.debug("user.get id={}", id);
        return userRepository.findById(id).orElseThrow();
    }

    @Transactional
    public User update(UUID id, User patch, UUID actorId) {
        log.info("user update id={} by={}", id, actorId);
        var u = userRepository.findById(id).orElseThrow();
        if (patch.getEmail() != null) u.setEmail(patch.getEmail());
        if (patch.getFullName() != null) u.setFullName(patch.getFullName());
        if (patch.getStatus() != null) u.setStatus(patch.getStatus());
        if (patch.getRole() != null) u.setRole(patch.getRole());
        sanitize(u);
        u.setUpdatedBy(actorId);
        return userRepository.save(u);
    }

    @Transactional
    public void delete(UUID id, UUID actorId) {
        log.info("user delete id={} by={}", id, actorId);
        userRepository.deleteById(id);
    }

    public Page<User> searchByNormalized(String q, Pageable pageable) {
        log.debug("user search normalized={} page={} size={}", q, pageable.getPageNumber(), pageable.getPageSize());
        String needle = q == null ? "" : q.toLowerCase(Locale.ROOT);
        return userRepository.findByNormalizedNameContaining(needle, pageable);
    }

    public User findByEmail(String email) {
        return userRepository.findFirstByEmailIgnoreCase(email.trim()).orElseThrow();
    }

    public List<Organization> organizationsOf(UUID userId) {
        log.debug("user organizations id={}", userId);
        return membershipRepository.findOrganizationsByUserId(userId);
    }

    private void sanitize(User u) {
        if (u.getEmail() != null) u.setEmail(u.getEmail().trim());
        // normalizedName is computed in @PrePersist/@PreUpdate of the entity
    }
}
