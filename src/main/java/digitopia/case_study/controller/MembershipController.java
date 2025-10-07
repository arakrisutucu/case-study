package digitopia.case_study.controller;

import digitopia.case_study.entity.Membership;
import digitopia.case_study.repository.MembershipRepository;
import digitopia.case_study.repository.OrganizationRepository;
import digitopia.case_study.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/memberships")
@RequiredArgsConstructor
public class MembershipController {

    private final MembershipRepository membershipRepository;

    private final UserRepository userRepository;

    private final OrganizationRepository organizationRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Membership add(@RequestHeader("X-User-Id") UUID actorId,
                          @RequestParam UUID userId,
                          @RequestParam UUID organizationId) {
        var u = userRepository.findById(userId).orElseThrow();
        var o = organizationRepository.findById(organizationId).orElseThrow();
        var m = new Membership();
        m.setUser(u);
        m.setOrganization(o);
        m.setCreatedBy(actorId);
        m.setUpdatedBy(actorId);
        return membershipRepository.save(m);
    }
}
