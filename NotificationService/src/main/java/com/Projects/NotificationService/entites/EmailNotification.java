package com.Projects.NotificationService.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "email_notification",
	   indexes = {@Index(name = "idx_email_status_retry",
	                     columnList = "status,next_retry_at")},
uniqueConstraints = { @UniqueConstraint(name = "uk_user_idempotency",columnNames = {"user_id","idempotency_key"})})
//@Table()
	@Getter
	@Setter
	public class EmailNotification extends BaseEntity {

//	    @Id
//	    @GeneratedValue(strategy = GenerationType.IDENTITY)
//	    private Long id;

	    @ManyToOne(fetch = FetchType.LAZY, optional = false)
	    @JoinColumn(name = "user_id")
	    private Users user;
	    
	    @Column(name = "idempotency_key", nullable = false, length = 100, unique=true)
	    private String idempotencyKey;

	    @Column(nullable = false, length = 320)
	    private String recipient;

	    @Column(nullable = false, length = 500)
	    private String subject;

	    @Lob
	    @Column(nullable = false)
	    private String body;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false, length = 30)
	    private EmailStatus status;

	    @Column(nullable = false)
	    private Integer retryCount = 0;

	    @Column(nullable = false)
	    private Integer maxRetryCount = 3;

	    private LocalDateTime nextRetryAt;

	    private LocalDateTime lastAttemptAt;

	    private LocalDateTime sentAt;

	    @Column(length = 1000)
	    private String failureReason;

	    @Version
	    private Long version;
	    
	    @Column(name = "provider_response", length = 2000)
	    private String providerResponse;
	    
	    public enum EmailStatus {

	        PENDING,

	        PROCESSING,

	        SENT,

	        PENDING_RETRY,

	        FAILED
	    }
	}
