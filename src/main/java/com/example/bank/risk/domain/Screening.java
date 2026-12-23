package com.example.bank.risk.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfer_screenings")
public class Screening {
    public enum Decision { APPROVED, REVIEW, REJECTED }
    @Id @Column(length = 40) private String transferId;
    @Column(nullable = false, length = 40) private String customerId;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 3) private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Decision decision;
    @Column(nullable = false) private String reason;
    @Column(nullable = false) private Instant screenedAt;

    protected Screening() {}
    public Screening(String transferId, String customerId, BigDecimal amount, String currency, Decision decision, String reason) {
        this.transferId = transferId; this.customerId = customerId; this.amount = amount; this.currency = currency;
        this.decision = decision; this.reason = reason; this.screenedAt = Instant.now();
    }
    public String getTransferId() { return transferId; }
    public String getCustomerId() { return customerId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public Decision getDecision() { return decision; }
    public String getReason() { return reason; }
    public Instant getScreenedAt() { return screenedAt; }
}
