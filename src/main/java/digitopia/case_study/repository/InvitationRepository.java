package digitopia.case_study.repository;

import digitopia.case_study.entity.Invitation;
import digitopia.case_study.entity.InvitationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {

    Optional<Invitation> findFirstByUser_IdAndOrganization_IdOrderByCreatedAtDesc(UUID userId, UUID orgId);

    boolean existsByUser_IdAndOrganization_IdAndStatus(UUID userId, UUID orgId, InvitationStatus status);

    Page<Invitation> findByUser_Id(UUID userId, Pageable pageable);

    Page<Invitation> findByOrganization_Id(UUID orgId, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
  UPDATE Invitation i
     SET i.status = :expired,
         i.updatedAt = :now
   WHERE i.status = :pending
     AND i.createdAt < :threshold
""")
    int expireOlderThan(@Param("threshold") Instant threshold,
                        @Param("now") Instant now,
                        @Param("expired") InvitationStatus expired,
                        @Param("pending") InvitationStatus pending);

    List<Invitation> findByStatus(InvitationStatus status);
}
