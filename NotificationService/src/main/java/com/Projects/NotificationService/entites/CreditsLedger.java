package com.Projects.NotificationService.entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Entity
@Table(name = "credit_ledger")
@Getter
@Setter
public class CreditsLedger extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LedgerType type;

    @Column(nullable = false)
    private Integer amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReferenceType referenceType;

    @Column(nullable = false, length = 100)
    private String referenceId;

    @Column(nullable = false, length = 500)
    private String description;

    public enum LedgerType {
        CREDIT,
        DEBIT
    }

    public enum ReferenceType {
        PAYMENT,
        EMAIL,
        REFUND,
        MANUAL_ADJUSTMENT
    }
}

//@Entity
//@Table(
//    name = "credit_ledger",
//    uniqueConstraints = {
//        @UniqueConstraint(name = "uk_payment_credit", columnNames = {"payment_id", "type"})
//    }
//)
//@Getter
//@Setter
//public class CreditsLedger  extends BaseEntity{
//	
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "UserId", nullable = false)
//    private Users user;
//
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "order_id", nullable = true)
//    private Order order;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "payment_id", nullable = true)
//    private Payments payment;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private LedgerType type;
//
//    @Column(nullable = false)
//    private double amount;
//    
//    @Column(nullable = false)
//    private String reference;
//	
//	public enum LedgerType {
//	    CREDIT,
//	    DEBIT
//	}
//
//}
