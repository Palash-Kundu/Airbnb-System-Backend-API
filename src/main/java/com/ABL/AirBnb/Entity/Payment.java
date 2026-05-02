package com.ABL.AirBnb.Entity;

import com.ABL.AirBnb.Entity.Enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
    @Column(nullable = false, unique = true)
    private String transactionId;
    @Column(precision = 10, scale = 2,nullable = false)
    private BigDecimal amount;
    @CreationTimestamp
    private LocalDateTime createdOn;
    @UpdateTimestamp
    private LocalDateTime updatedOn;
    @OneToOne(fetch = FetchType.LAZY)
    private Payment paymentDetails;
}
