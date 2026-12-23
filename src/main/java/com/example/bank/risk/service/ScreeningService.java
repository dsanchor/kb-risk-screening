package com.example.bank.risk.service;

import com.example.bank.risk.client.CustomerClient;
import com.example.bank.risk.domain.Screening;
import com.example.bank.risk.repository.ScreeningRepository;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ScreeningService {
    private final ScreeningRepository screenings;
    private final CustomerClient customers;
    private final ScreeningPolicy policy;
    public ScreeningService(ScreeningRepository screenings, CustomerClient customers, ScreeningPolicy policy) {
        this.screenings = screenings; this.customers = customers; this.policy = policy;
    }

    @Transactional
    public Screening screen(String transferId, String customerId, BigDecimal amount, String currency) {
        var existing = screenings.findById(transferId);
        if (existing.isPresent()) {
            Screening screening = existing.get();
            if (!screening.getCustomerId().equals(customerId) || screening.getAmount().compareTo(amount) != 0
                || !screening.getCurrency().equals(currency)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Transfer ID already screened with different details");
            }
            return screening;
        }
        CustomerClient.CustomerProfile profile;
        try {
            profile = customers.get(customerId);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Customer profile unavailable", ex);
        }
        var result = policy.assess(profile, amount, currency);
        return screenings.save(new Screening(transferId, customerId, amount, currency, result.decision(), result.reason()));
    }

    @Transactional(readOnly = true)
    public Screening get(String id) {
        return screenings.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Screening not found"));
    }
}
