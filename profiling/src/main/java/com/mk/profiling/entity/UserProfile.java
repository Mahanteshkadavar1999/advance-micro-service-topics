package com.mk.profiling.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false, length = 10)
    private String mobileNumber;

    private String firstName;
    private String lastName;
    private String email;

    @Column(unique = true, length = 10)
    private String panNumber;

    @Column(precision = 15, scale = 2)
    private BigDecimal annualIncome;

    @Enumerated(EnumType.STRING)
    private EmploymentType employmentType;

    private String employerName;

    @OneToOne(mappedBy = "userProfile", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Address address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileStatus status = ProfileStatus.INCOMPLETE;

    @Column(nullable = false)
    private boolean panVerified = false;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum EmploymentType {
        SALARIED, SELF_EMPLOYED, BUSINESS_OWNER, FREELANCER
    }

    public enum ProfileStatus {
        INCOMPLETE, COMPLETE, VERIFIED
    }
}
