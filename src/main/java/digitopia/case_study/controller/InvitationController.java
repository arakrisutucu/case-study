package digitopia.case_study.controller;

import digitopia.case_study.entity.Invitation;
import digitopia.case_study.entity.InvitationStatus;
import digitopia.case_study.entity.Organization;
import digitopia.case_study.entity.User;
import digitopia.case_study.repository.InvitationRepository;
import digitopia.case_study.repository.OrganizationRepository;
import digitopia.case_study.repository.UserRepository;
import digitopia.case_study.service.InvitationService;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/invitations")
@RequiredArgsConstructor
public class InvitationController {

    private final InvitationRepository invitationRepository;

    private final UserRepository userRepository;

    private final OrganizationRepository organizationRepository;

    private final InvitationService invitationService;

    @PostMapping
    public Invitation create(@RequestHeader("X-User-Id") UUID actorId,
                             @RequestParam UUID userId,
                             @RequestParam UUID organizationId,
                             @RequestParam(required = false) @Size(max = 1000) String message) {
        User u = userRepository.findById(userId).orElseThrow();
        Organization o = organizationRepository.findById(organizationId).orElseThrow();
        return invitationService.create(u, o, message,actorId);
    }

    @GetMapping("/{id}")
    public Invitation get(@PathVariable UUID id) {
        return invitationRepository.findById(id).orElseThrow();
    }

    @PatchMapping("/{id}/status")
    public Invitation setStatus(@RequestHeader("X-User-Id") UUID actorId,
                                @PathVariable UUID id,
                                @RequestParam InvitationStatus status) {
        return invitationService.setStatus(id, status, actorId);
    }

    @GetMapping
    public Page<Invitation> list(@RequestParam(required = false) UUID userId,
                                 @RequestParam(required = false) UUID organizationId,
                                 @RequestParam(required = false) InvitationStatus status,
                                 Pageable pageable) {
        if (userId != null) return invitationRepository.findByUser_Id(userId, pageable);
        if (organizationId != null) return invitationRepository.findByOrganization_Id(organizationId, pageable);
        if (status != null) return new PageImpl<>(invitationRepository.findByStatus(status)); // simple
        return invitationRepository.findAll(pageable);
    }
}