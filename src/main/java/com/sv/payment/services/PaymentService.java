package com.sv.payment.services;

import com.sv.payment.entity.PaymentTransaction;
import com.sv.payment.gateway.PaymentGatewayProvider;
import com.sv.payment.models.GatewayType;
import com.sv.payment.models.PaymentOrder;
import com.sv.payment.models.PaymentResult;
import com.sv.payment.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentTransactionRepository transactionRepository;
    private final PaymentGatewayFactory paymentGatewayFactory;

    public PaymentResult initiatePayment(PaymentOrder order){
        PaymentGatewayProvider provider = paymentGatewayFactory.getProvider(order.preferredGateway());
        PaymentResult result = provider.createOrder(order);

        PaymentTransaction transaction = PaymentTransaction.builder()
                .internalOrderId(order.internalOrderId())
                .gatewayType(order.preferredGateway())
                .gatewayOrderId(result.gatewayOrderId())
                .amountInSmallestUnit(order.amountInSmallestUnit())
                .currency(order.currency())
                .status(result.status())
                .customerEmail(order.customerEmail())
                .createdAt(Instant.now())
                .build();

        transactionRepository.save(transaction);
        return result;
    }

    public PaymentResult confirmPayment(GatewayType gatewayType, String gatewayOrderId, String gatewayPaymentId, String signature){
        PaymentGatewayProvider provider = paymentGatewayFactory.getProvider(gatewayType);
        PaymentResult result = provider.verifyPayment(gatewayOrderId, gatewayPaymentId, signature);

        transactionRepository.findByGatewayOrderId(gatewayOrderId).ifPresent(transaction -> {
            transaction.setStatus(result.status());
            transaction.setGatewayPaymentId(gatewayPaymentId);
            transaction.setUpdatedAt(Instant.now());
            transactionRepository.save(transaction);
        });
        return result;
    }

    public PaymentResult processRefund(String gatewayPaymentId, long amount, String reason, GatewayType gatewayType){
        PaymentGatewayProvider provider = paymentGatewayFactory.getProvider(gatewayType);
        return provider.refund(gatewayPaymentId, amount, reason);
    }
}
