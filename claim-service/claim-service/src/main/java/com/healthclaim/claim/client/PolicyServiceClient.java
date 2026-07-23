package com.healthclaim.claim.client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.healthclaim.claim.client.dto.PolicySearchResponse;
import com.healthclaim.claim.client.dto.PolicyUsedAmountResponse;
import com.healthclaim.claim.shared.exception.PolicyServiceException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class PolicyServiceClient {

    private static final Logger log = LoggerFactory.getLogger(PolicyServiceClient.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String policyServiceUrl;

    public PolicyServiceClient(RestTemplate restTemplate,
                                ObjectMapper objectMapper,
                                @Value("${policy-service.url}") String policyServiceUrl) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.policyServiceUrl = policyServiceUrl;
    }

    public PolicySearchResponse searchPolicy(String q, LocalDate incidentDate) {
        String url = UriComponentsBuilder.fromUriString(policyServiceUrl + "/api/v1/policies/search")
                .queryParam("q", q)
                .queryParam("incidentDate", incidentDate)
                .toUriString();

        try {
            return restTemplate.getForObject(url, PolicySearchResponse.class);
        } catch (RestClientException ex) {
            throw new PolicyServiceException("Không thể lấy thông tin hợp đồng từ Policy Service", HttpStatus.BAD_GATEWAY);
        }
    }

    public PolicyUsedAmountResponse patchUsedAmount(String policyNumber, BigDecimal amount) {
        String url = UriComponentsBuilder.fromUriString(policyServiceUrl + "/api/v1/policies/{policyNumber}/used-amount")
                .buildAndExpand(policyNumber)
                .toUriString();

        HttpEntity<Map<String, BigDecimal>> requestEntity = new HttpEntity<>(Map.of("amount", amount));

        try {
            return restTemplate.exchange(url, HttpMethod.PATCH, requestEntity, PolicyUsedAmountResponse.class)
                    .getBody();
        } catch (HttpClientErrorException.UnprocessableEntity ex) {
            throw new PolicyServiceException(
                    extractMessage(ex, "Số tiền duyệt vượt quá hạn mức còn lại của hợp đồng"),
                    HttpStatus.UNPROCESSABLE_ENTITY);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new PolicyServiceException(
                    extractMessage(ex, "Không tìm thấy hợp đồng trên Policy Service"),
                    HttpStatus.NOT_FOUND);
        } catch (RestClientException ex) {
            log.error("Lỗi gọi Policy Service patchUsedAmount: ", ex);
            throw new PolicyServiceException("Không thể cập nhật hạn mức hợp đồng tại Policy Service",
                    HttpStatus.BAD_GATEWAY);
        }
    }

    private String extractMessage(HttpClientErrorException ex, String fallback) {
        try {
            JsonNode node = objectMapper.readTree(ex.getResponseBodyAsString());
            String message = node.path("message").asText(null);
            return (message == null || message.isBlank()) ? fallback : message;
        } catch (Exception parseEx) {
            return fallback;
        }
    }
}
