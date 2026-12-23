package com.example.bank.risk.client;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CustomerClient {
    public record CustomerProfile(String id, String status, String kycStatus, String riskLevel, String countryCode) {}
    private final RestClient client;

    public CustomerClient(RestClient.Builder builder, @Value("${bank.services.customer-url}") String baseUrl) {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build());
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.client = builder.baseUrl(baseUrl).requestFactory(factory).build();
    }

    public CustomerProfile get(String customerId) {
        CustomerProfile profile = client.get().uri("/api/v1/customers/{id}", customerId).retrieve().body(CustomerProfile.class);
        if (profile == null || profile.id() == null || profile.status() == null
            || profile.kycStatus() == null || profile.riskLevel() == null) {
            throw new RestClientException("Invalid customer profile response");
        }
        return profile;
    }
}
