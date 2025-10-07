package digitopia.case_study.service;

import digitopia.case_study.entity.Invitation;
import digitopia.case_study.entity.InvitationStatus;
import digitopia.case_study.entity.Organization;
import digitopia.case_study.entity.User;
import digitopia.case_study.repository.InvitationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvitationService {

    private final InvitationRepository invitationRepository;

    @Transactional
    public Invitation create(User user, Organization org, String message,UUID actorId) {
        log.info("Creating invitation user={} org={} by={}", user.getId(), org.getId(), actorId);

        // 1) Only one PENDING per (user, org)
        if (invitationRepository.existsByUser_IdAndOrganization_IdAndStatus(user.getId(), org.getId(), InvitationStatus.PENDING)) {
            throw new IllegalStateException("A pending invitation already exists for this user and organization");
        }

        // 2) Check last invitation to enforce reinvite rules
        var last = invitationRepository.findFirstByUser_IdAndOrganization_IdOrderByCreatedAtDesc(user.getId(), org.getId());

        if (last.isPresent()) {
            var li = last.get();
            if (li.getStatus() == InvitationStatus.REJECTED) {
                throw new IllegalStateException("Cannot re-invite: last invitation was REJECTED");
            }
            // EXPIRED is allowed; ACCEPTED typically makes membership and you may block further invites if desired
        }

        var inv = new Invitation();
        inv.setUser(user);
        inv.setOrganization(org);
        inv.setInvitationMessage(message);
        inv.setStatus(InvitationStatus.PENDING);
        inv.setCreatedBy(actorId);
        inv.setUpdatedBy(actorId);
        return invitationRepository.save(inv);
    }

    // daily expiry (also exposed via @Scheduled somewhere)
    @Transactional
    public int expireOldPending() {
        Instant threshold = Instant.now().minus(7, ChronoUnit.DAYS);
        int changed = invitationRepository.expireOlderThan(threshold, Instant.now(),
                InvitationStatus.EXPIRED, InvitationStatus.PENDING);
        log.debug("Expired {} invitations older than {}", changed, threshold);
        return changed;
    }

    @Transactional
    public Invitation setStatus(UUID id, InvitationStatus status, UUID actorId) {
        var inv = invitationRepository.findById(id).orElseThrow();
        inv.setStatus(status);
        inv.setUpdatedBy(actorId);
        return invitationRepository.save(inv);
    }
}
