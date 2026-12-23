package com.example.bank.risk.api;

import com.example.bank.risk.domain.Screening;
import com.example.bank.risk.service.ScreeningService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/screenings")
public class ScreeningController {
    public record ScreeningRequest(@NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String transferId,
                                   @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String customerId,
                                   @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
                                   @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency) {}
    private final ScreeningService service;
    public ScreeningController(ScreeningService service) { this.service = service; }
    @PostMapping
    public Screening screen(@Valid @RequestBody ScreeningRequest request) {
        return service.screen(request.transferId(), request.customerId(), request.amount(), request.currency());
    }
    @GetMapping("/{id}")
    public Screening get(@PathVariable String id) { return service.get(id); }
}
