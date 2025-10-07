package digitopia.case_study.controller;

import digitopia.case_study.entity.CompanySize;
import digitopia.case_study.entity.Organization;
import digitopia.case_study.entity.User;
import digitopia.case_study.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService service;

    @PostMapping
    public Organization create(@RequestHeader("X-User-Id") UUID actorId,
                               @Valid @RequestBody Organization org){
        return service.create(org,actorId);
    }

    @GetMapping("/{id}")
    public Organization get(@PathVariable UUID id){
        return service.get(id);
    }

    @PatchMapping("/{id}")
    public Organization update(@RequestHeader("X-User-Id") UUID actorId,
                               @PathVariable UUID id,
                               @RequestBody Organization p){
        return service.update(id, p, actorId);
    }

    @DeleteMapping("/{id}")
    public void delete(@RequestHeader("X-User-Id") UUID actorId,
                       @PathVariable UUID id){
        service.delete(id, actorId);
    }

    @GetMapping("/{id}/users")
    public List<User> users(@PathVariable UUID id){
        return service.usersOf(id);
    }

    @GetMapping("/search")
    public Page<Organization> search(@RequestParam(required=false) String normalizedName,
                                     @RequestParam(required=false) Integer year,
                                     @RequestParam(required=false) CompanySize size,
                                     Pageable pageable) {
        return service.search(normalizedName, year, size, pageable);
    }

    @GetMapping("/by-registry")
    public Organization byRegistry(@RequestParam String registryNumber) {
        return service.byRegistry(registryNumber);
    }
}
