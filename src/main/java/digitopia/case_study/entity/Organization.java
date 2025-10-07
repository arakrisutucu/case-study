package digitopia.case_study.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.text.Normalizer;
import java.util.Locale;

@Getter @Setter
@Entity
@Table(name = "organization")
public class Organization extends BaseEntity{

    @NotBlank
    @Pattern(regexp = "^[\\p{L}0-9 ]+$")
    @Column(name = "organization_name", nullable = false, length = 255)
    private String organizationName;

    @Column(name = "normalized_org_name", nullable = false, length = 255)
    private String normalizedOrgName;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9]+$")
    @Column(name = "registry_number", nullable = false, length = 64)
    private String registryNumber;

    @Email
    @Size(max = 255)
    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "company_size", length = 20)
    private CompanySize companySize;

    @Column(name = "year_founded")
    private Integer yearFounded;


    // AI generated code to make sure the normalized_org_name field is satisfied.
    @PrePersist @PreUpdate
    void normalize() {
        if (organizationName != null) {
            String n = Normalizer.normalize(organizationName, Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "")
                    .replaceAll("[^A-Za-z0-9]+", "")
                    .toLowerCase(Locale.ROOT);
            normalizedOrgName = n;
        }
        if (contactEmail != null) contactEmail = contactEmail.trim();
    }
}
