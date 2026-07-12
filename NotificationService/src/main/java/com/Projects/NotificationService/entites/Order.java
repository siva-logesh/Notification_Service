package com.Projects.NotificationService.entites;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "UserId", nullable = false)
    private Users user;

	    @Column(nullable = false)
	    private Double amount;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false)
	    private OrderStatus status;
	    
		public enum OrderStatus {
		    CREATED,
		    PAYMENT_PENDING,
		    COMPLETED
		}
	}
