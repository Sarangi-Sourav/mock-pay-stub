package com.sv.payment.services;

import com.sv.payment.exception.PaymentException;
import com.sv.payment.gateway.PaymentGatewayProvider;
import com.sv.payment.models.GatewayType;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PaymentGatewayFactory {

    private final List<PaymentGatewayProvider> gatewayProviders;

    private Map<GatewayType, PaymentGatewayProvider> providerMap;

    @PostConstruct
    public void init(){
        providerMap = gatewayProviders.stream()
                .collect(Collectors.toMap(
                        PaymentGatewayProvider::getGatewayType,
                         p -> p
                ));
    }

    public PaymentGatewayProvider getProvider(GatewayType gatewayType){
        return Optional.ofNullable(providerMap.get(gatewayType))
                .orElseThrow(() -> new PaymentException(
                        "Gateway not configured: " + gatewayType,
                        "GATEWAY_NOT_FOUND"
                ));
    }
}
