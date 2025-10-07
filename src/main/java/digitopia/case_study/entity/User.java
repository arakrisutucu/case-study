package digitopia.case_study.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.text.Normalizer;
import java.util.Locale;


@Getter @Setter
@Entity
@Table(name = "\"user\"")
public class User extends BaseEntity{

    @NotBlank
    @Email
    @Column(nullable = false, length = 255)
    private String email;

    @Pattern(regexp = "^[\\p{L} ]+$")
    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    @Column(name = "normalized_name", nullable = false, length = 255)
    private String normalizedName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    @Enumerated(EnumType.STRING)
    @Column
    private Role role;

    // AI generated code to make sure the normalized_name field is satisfied.
    @PrePersist @PreUpdate
    void computeNormalizedName() {
        if (fullName != null) {
            String n = Normalizer.normalize(fullName, Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "");   // strip diacritical marks (accents)
            n = n.replaceAll("[^A-Za-z0-9]+", "");              // keep only ASCII letters & digits
            this.normalizedName = n.toLowerCase(Locale.ROOT);   // lowercase result
        }
    }
}