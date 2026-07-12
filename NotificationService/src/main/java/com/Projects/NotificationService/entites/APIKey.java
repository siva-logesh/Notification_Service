package com.Projects.NotificationService.entites;
import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data 
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "api_keys", indexes = {
        @Index(name = "idx_key_id", columnList = "key_id")
})

public class APIKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rotated_from")
    private Long rotatedFrom;   // References previous key but NOT a FK

    @Column(name = "rotation_expires_at")
    private LocalDateTime rotationExpiresAt;

    @Column(name = "IsActive", nullable = false)
    private boolean isActive = true;

    @Column(name = "key_id", length = 64, nullable = false, unique = true)
    private String keyId;

    @Column(name = "secret_hash", nullable = false)
    private String secretHash;

    @Column(name = "NickName", nullable = false)
    private String nickName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.ACTIVE;

    @Column(name = "scopes", columnDefinition = "TEXT", nullable = false)
    private String scopes;

    // -------------- RELATIONSHIP WITH USERS TABLE -----------------

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "UserId", nullable = false)
    private Users user;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;


    // -------------- ENUM -----------------

    public enum Status {
        ACTIVE,
        ROTATING,
        REVOKED
    }
}