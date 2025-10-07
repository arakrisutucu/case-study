package digitopia.case_study.repository;

import digitopia.case_study.config.PostgresTestConfig;
import digitopia.case_study.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest extends PostgresTestConfig {

    @Autowired
    UserRepository users;

    @Test
    void searchByNormalized_contains() {
        var u = new User();
        u.setEmail("alice@ex.com");
        u.setFullName("Alice Smith");
        users.save(u);
        var page = users.findByNormalizedNameContaining("alice", PageRequest.of(0,10));
        assertThat(page.getContent()).extracting(User::getEmail).contains("alice@ex.com");
    }
}
