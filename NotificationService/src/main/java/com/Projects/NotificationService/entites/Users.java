package com.Projects.NotificationService.entites;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Data // generates getters/setters/toString/equals/hashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "UserDetails")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // INT AUTO_INCREMENT
    @Column(name = "UserId")
    private long userId;

    @Column(name = "UserName", nullable = false, length = 50)
    private String userName; // Note: CHAR(50) in DB will pad with spaces; consider VARCHAR

    @Column(name = "UserEmail", nullable = false, length = 50, unique = true)
    private String userEmail;

	@Column(name = "UserPassword", nullable = false, length = 255)
    private String userPassword; // store ONLY a BCrypt/Argon2 hash

    @Column(name = "CreditsBalance", nullable = false)
    private Integer creditsBalance;

    @Column(name = "JoinedDate", nullable = false)
    private LocalDateTime joinedDate; // DATETIME

    @Column(name = "IsActive", nullable = false, columnDefinition = "TINYINT(1)")
    private Boolean isActive; // maps tinyint(1) to Boolean

    @Enumerated(EnumType.STRING)
    @Column(name = "Role", nullable = false, length = 20) // allow USER/ADMIN strings
    private Role role;
    

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<APIKey> apiKeys = new ArrayList<>();

    @PrePersist
    public void prePersistDefaults() {
        if (joinedDate == null) joinedDate = LocalDateTime.now();
        if (creditsBalance == null) creditsBalance = 0;
        if (isActive == null) isActive = true;
        if (role == null) role = Role.USER; // <-- fix: use enum type, not instance field
    }

    public void addApiKey(APIKey key) {
        apiKeys.add(key);
        key.setUser(this);
    }

}
