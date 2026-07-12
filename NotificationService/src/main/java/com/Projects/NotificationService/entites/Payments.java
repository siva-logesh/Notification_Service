package com.Projects.NotificationService.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "payments",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_idempotency_key", columnNames = "idempotency_key")
    }
)
@Getter
@Setter
public class Payments extends BaseEntity{
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false)
    private Integer attemptNumber;

    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    @Column(name = "simulation_mode")
    private String simulationMode; // SUCCESS / FAILED
	public enum PaymentStatus {
	    CREATED,
	    PENDING,
	    SUCCESS,
	    FAILED
	}

}
