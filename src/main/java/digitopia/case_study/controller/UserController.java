package digitopia.case_study.controller;

import digitopia.case_study.entity.Organization;
import digitopia.case_study.entity.User;
import digitopia.case_study.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public User create(@RequestHeader("X-User-Id") UUID actorId,
                       @Valid @RequestBody User u){
        return userService.create(u,actorId);
    }

    @GetMapping("/{id}")
    public User get(@PathVariable UUID id){
        return userService.get(id);
    }

    @PatchMapping("/{id}")
    public User update(@RequestHeader("X-User-Id") UUID actorId,
                       @PathVariable UUID id,
                       @RequestBody User p){
        return userService.update(id, p, actorId);
    }

    @DeleteMapping("/{id}")
    public void delete(@RequestHeader("X-User-Id") UUID actorId,
                       @PathVariable UUID id){
        userService.delete(id,actorId);
    }

    @GetMapping("/search/by-normalized")
    public Page<User> byNorm(@RequestParam String q, Pageable pageable){
        return userService.searchByNormalized(q, pageable);
    }

    @GetMapping("/search/by-email")
    public User byEmail(@RequestParam String email){
        return userService.findByEmail(email);
    }

    @GetMapping("/{id}/organizations")
    public List<Organization> orgs(@PathVariable UUID id){
        return userService.organizationsOf(id);
    }
}
