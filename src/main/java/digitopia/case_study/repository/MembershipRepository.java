package digitopia.case_study.repository;

import digitopia.case_study.entity.Membership;
import digitopia.case_study.entity.Organization;
import digitopia.case_study.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MembershipRepository extends JpaRepository<Membership, UUID> {

    @Query("select m.organization from Membership m where m.user.id = :userId")
    List<Organization> findOrganizationsByUserId(@Param("userId") UUID userId);

    @Query("select m.user from Membership m where m.organization.id = :orgId")
    List<User> findUsersByOrganizationId(@Param("orgId") UUID orgId);

    boolean existsByUser_IdAndOrganization_Id(UUID userId, UUID organizationId);
}
