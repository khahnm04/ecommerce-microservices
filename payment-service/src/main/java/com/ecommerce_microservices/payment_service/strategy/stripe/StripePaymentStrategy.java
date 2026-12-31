package com.ecommerce_microservices.payment_service.strategy.stripe;

import com.ecommerce_microservices.payment_service.exception.ErrorCode;
import com.ecommerce_microservices.payment_service.exception.PaymentServiceException;
import com.ecommerce_microservices.payment_service.enums.Currency;
import com.ecommerce_microservices.payment_service.enums.PaymentGateway;
import com.ecommerce_microservices.payment_service.dto.internal.PaymentGatewayCommand;
import com.ecommerce_microservices.payment_service.dto.response.PaymentGatewayResponse;
import com.ecommerce_microservices.payment_service.strategy.PaymentStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.StripeClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.math.RoundingMode;
import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "STRIPE-PAYMENT-STRATEGY")
public class StripePaymentStrategy implements PaymentStrategy {

    @Value("${stripe.return-url}")
    private String returnUrl;

    @Value("${stripe.cancel-url}")
    private String cancelUrl;

    private final StripeClient stripeClient;

    @Override
    public PaymentGateway getPaymentGateway() {
        return PaymentGateway.STRIPE;
    }

    @Override
    public PaymentGatewayResponse processPayment(PaymentGatewayCommand command) {
        SessionCreateParams.Builder sessionBuilder = SessionCreateParams.builder()
            .setSuccessUrl(returnUrl + "?session_id={CHECKOUT_SESSION_ID}")
            .setCancelUrl(cancelUrl)
            .setClientReferenceId(command.orderCode())
            .putMetadata("orderCode", command.orderCode())
            .setMode(SessionCreateParams.Mode.PAYMENT);

        for (PaymentGatewayCommand.LineItem lineItem : command.lineItems()) {
            Long itemAmount = toStripeAmount(lineItem.unitPrice(), command.currency());

            sessionBuilder.addLineItem(SessionCreateParams.LineItem.builder()
                .setQuantity(lineItem.quantity().longValue())
                .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                    .setCurrency(command.currency().toStripeCode())
                    .setUnitAmount(itemAmount)
                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                        .setName(lineItem.name())
                        .build())
                    .build())
                .build());
        }

        SessionCreateParams params = sessionBuilder.build();
        RequestOptions options = RequestOptions.builder()
            .setIdempotencyKey("checkout-" + command.orderCode())
            .build();

        try {
            Session session = stripeClient.v1()
                .checkout()
                .sessions()
                .create(params, options);

            return PaymentGatewayResponse.builder()
                .gatewayTransactionId(session.getId())
                .paymentUrl(session.getUrl())
                .build();

        } catch (StripeException e) {
            log.error("Stripe Checkout Session creation failed", e);
            throw new PaymentServiceException(ErrorCode.STRIPE_INTEGRATION_FAILED);
        }
    }

    private Long toStripeAmount(BigDecimal amount, Currency currency) {
        if (amount == null) {
            return 0L;
        }
        return currency.isZeroDecimal()
            ? amount.setScale(0, RoundingMode.HALF_UP).longValue()
            : amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValue();
    }

}
