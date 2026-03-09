package com.sv.payment.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Data
@ConfigurationProperties(prefix = "payment.razorpay")
@Component
@Validated
public class RazorpayProperties {
    @NotBlank(message = "Razorpay keyId is required")
    private String keyId;
    @NotBlank(message = "Razorpay keySecret is required")
    private String keySecret;
    private String webhookSecret;
}
