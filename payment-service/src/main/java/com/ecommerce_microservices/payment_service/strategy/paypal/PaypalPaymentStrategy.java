package com.ecommerce_microservices.payment_service.strategy.paypal;

import com.ecommerce_microservices.payment_service.exception.ErrorCode;
import com.ecommerce_microservices.payment_service.exception.PaymentServiceException;
import com.ecommerce_microservices.payment_service.enums.Currency;
import com.ecommerce_microservices.payment_service.enums.PaymentGateway;
import com.ecommerce_microservices.payment_service.dto.internal.PaymentGatewayCommand;
import com.ecommerce_microservices.payment_service.dto.response.PaymentGatewayResponse;
import com.ecommerce_microservices.payment_service.strategy.PaymentStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.paypal.sdk.models.PaypalWalletContextShippingPreference;
import com.paypal.sdk.models.PaypalWalletExperienceContext;
import com.paypal.sdk.models.PaypalExperienceUserAction;
import com.paypal.sdk.models.CheckoutPaymentIntent;
import com.paypal.sdk.models.PurchaseUnitRequest;
import com.paypal.sdk.models.AmountWithBreakdown;
import com.paypal.sdk.models.CreateOrderInput;
import com.paypal.sdk.models.LinkDescription;
import com.paypal.sdk.models.AmountBreakdown;
import com.paypal.sdk.models.PaymentSource;
import com.paypal.sdk.models.OrderRequest;
import com.paypal.sdk.models.PaypalWallet;
import com.paypal.sdk.models.ItemRequest;
import com.paypal.sdk.models.Money;
import com.paypal.sdk.models.Order;
import com.paypal.sdk.exceptions.ApiException;
import com.paypal.sdk.PaypalServerSdkClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.math.RoundingMode;
import java.math.BigDecimal;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "PAYPAL-PAYMENT-STRATEGY")
public class PaypalPaymentStrategy implements PaymentStrategy {

    @Value("${paypal.return-url}")
    private String returnUrl;

    @Value("${paypal.cancel-url}")
    private String cancelUrl;

    private final PaypalServerSdkClient paypalServerSdkClient;

    @Override
    public PaymentGateway getPaymentGateway() {
        return PaymentGateway.PAYPAL;
    }

    @Override
    public PaymentGatewayResponse processPayment(PaymentGatewayCommand command) {
        Currency currency = command.currency();
        String code = currency.name();

        List<ItemRequest> items = new ArrayList<>();
        BigDecimal itemTotal = BigDecimal.ZERO;

        for (PaymentGatewayCommand.LineItem itemLine : command.lineItems()) {
            BigDecimal unitPrice = itemLine.unitPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemLine.quantity())).setScale(2, RoundingMode.HALF_UP);
            itemTotal = itemTotal.add(lineTotal);

            ItemRequest item = new ItemRequest.Builder(
                itemLine.name(),
                new Money(code, unitPrice.toPlainString()),
                itemLine.quantity().toString()
            ).build();
            items.add(item);
        }

        String itemTotalValue = itemTotal.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String orderAmountValue = command.totalPrice().setScale(2, RoundingMode.HALF_UP).toPlainString();

        if (!itemTotalValue.equals(orderAmountValue)) {
            log.error("Payment amount mismatch: calculated itemTotal={}, command totalPrice={}", itemTotalValue, orderAmountValue);
            throw new PaymentServiceException(ErrorCode.PAYMENT_AMOUNT_MISMATCH);
        }

        PurchaseUnitRequest purchaseUnitRequest = new PurchaseUnitRequest.Builder()
            .amount(new AmountWithBreakdown.Builder()
                .value(itemTotalValue)
                .currencyCode(code)
                .breakdown(new AmountBreakdown.Builder()
                    .itemTotal(new Money.Builder()
                        .value(itemTotalValue)
                        .currencyCode(code)
                        .build())
                    .build())
                .build())
            .items(items)
            .customId(command.orderCode())
            .build();

        OrderRequest orderRequest = new OrderRequest.Builder()
            .intent(CheckoutPaymentIntent.CAPTURE)
            .purchaseUnits(List.of(purchaseUnitRequest))
            .paymentSource(new PaymentSource.Builder()
                .paypal(new PaypalWallet.Builder()
                    .experienceContext(new PaypalWalletExperienceContext.Builder()
                        .brandName("JavaBuilder")
                        .shippingPreference(PaypalWalletContextShippingPreference.NO_SHIPPING)
                        .returnUrl(returnUrl)
                        .cancelUrl(cancelUrl)
                        .userAction(PaypalExperienceUserAction.PAY_NOW)
                        .build())
                    .build())
                .build())
            .build();

        CreateOrderInput createOrderInput = new CreateOrderInput.Builder()
            .body(orderRequest)
            .paypalRequestId("checkout-" + command.orderCode())
            .build();

        try {
            Order order = paypalServerSdkClient.getOrdersController()
                .createOrder(createOrderInput)
                .getResult();

            String approveUrl = order.getLinks().stream()
                .filter(l -> "payer-action".equals(l.getRel()))
                .map(LinkDescription::getHref)
                .findFirst()
                .orElseThrow(() -> new PaymentServiceException(ErrorCode.PAYPAL_INTEGRATION_FAILED));

            return PaymentGatewayResponse.builder()
                .gatewayTransactionId(order.getId())
                .paymentUrl(approveUrl)
                .build();

        } catch (IOException | ApiException exception) {
            log.error("PayPal order creation failed", exception);
            throw new PaymentServiceException(ErrorCode.PAYPAL_INTEGRATION_FAILED);
        }
    }

}
