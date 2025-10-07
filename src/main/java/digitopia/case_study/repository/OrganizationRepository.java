package digitopia.case_study.repository;

import digitopia.case_study.entity.CompanySize;
import digitopia.case_study.entity.Organization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    Optional<Organization> findByRegistryNumber(String registryNumber);

    Page<Organization> findByNormalizedOrgNameContaining(String q, Pageable pageable);

    Page<Organization> findByYearFounded(Integer yearFounded, Pageable pageable);

    Page<Organization> findByCompanySize(CompanySize size, Pageable pageable);

    // Combined search (any filter optional)
    @Query("""
      SELECT o FROM Organization o
      WHERE (:q IS NULL OR o.normalizedOrgName LIKE CONCAT('%', :q, '%'))
        AND (:year IS NULL OR o.yearFounded = :year)
        AND (:size IS NULL OR o.companySize = :size)
    """)
    Page<Organization> search(
            @Param("q") String normalizedQuery,
            @Param("year") Integer year,
            @Param("size") CompanySize size,
            Pageable pageable
    );
}
