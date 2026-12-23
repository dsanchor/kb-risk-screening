package com.example.bank.risk;

import static org.assertj.core.api.Assertions.assertThat;
import com.example.bank.risk.client.CustomerClient.CustomerProfile;
import com.example.bank.risk.domain.Screening.Decision;
import com.example.bank.risk.service.ScreeningPolicy;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ScreeningPolicyTest {
    @Test
    void distinguishesVerifiedLowRiskFromHighRiskAndSuspendedCustomers() {
        var policy = new ScreeningPolicy();
        assertThat(policy.assess(new CustomerProfile("C1", "ACTIVE", "VERIFIED", "LOW", "ES"),
            new BigDecimal("100.00"), "EUR").decision()).isEqualTo(Decision.APPROVED);
        assertThat(policy.assess(new CustomerProfile("C2", "ACTIVE", "VERIFIED", "HIGH", "ES"),
            new BigDecimal("100.00"), "EUR").decision()).isEqualTo(Decision.REVIEW);
        assertThat(policy.assess(new CustomerProfile("C3", "SUSPENDED", "VERIFIED", "LOW", "ES"),
            new BigDecimal("100.00"), "EUR").decision()).isEqualTo(Decision.REJECTED);
    }
}
