package com.example.bank.risk.service;

import com.example.bank.risk.client.CustomerClient.CustomerProfile;
import com.example.bank.risk.domain.Screening.Decision;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class ScreeningPolicy {
    public record Result(Decision decision, String reason) {}
    public Result assess(CustomerProfile customer, BigDecimal amount, String currency) {
        if (!"EUR".equals(currency)) return new Result(Decision.REJECTED, "UNSUPPORTED_CURRENCY");
        if (!"ACTIVE".equals(customer.status()) || !"VERIFIED".equals(customer.kycStatus())) {
            return new Result(Decision.REJECTED, "CUSTOMER_NOT_ELIGIBLE");
        }
        if ("HIGH".equals(customer.riskLevel())) return new Result(Decision.REVIEW, "HIGH_CUSTOMER_RISK");
        if ("MEDIUM".equals(customer.riskLevel()) && amount.compareTo(new BigDecimal("1000.00")) > 0) {
            return new Result(Decision.REVIEW, "MEDIUM_RISK_THRESHOLD");
        }
        if (!"LOW".equals(customer.riskLevel()) && !"MEDIUM".equals(customer.riskLevel())) {
            return new Result(Decision.REVIEW, "UNKNOWN_CUSTOMER_RISK");
        }
        if (amount.compareTo(new BigDecimal("5000.00")) > 0) return new Result(Decision.REVIEW, "TRANSFER_THRESHOLD");
        return new Result(Decision.APPROVED, "CHECKS_PASSED");
    }
}
