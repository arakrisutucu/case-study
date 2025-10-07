package digitopia.case_study.repository;

import digitopia.case_study.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Page<User> findByNormalizedNameContaining(String normalized, Pageable pageable);

    Optional<User> findFirstByEmailIgnoreCase(String email);
}
