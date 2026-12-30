package com.ciniticket.dto;

import com.ciniticket.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequest {

    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    @NotNull(message = "Select a payment method")
    private PaymentMethod paymentMethod;

    // Simulation parameter: 'SUCCESS' or 'FAILED'
    @Builder.Default
    private String simulatedOutcome = "SUCCESS";

    private String upiId;
    private String cardNumber;
    private String cardExpiry;
    private String cardCvv;
    private String bankName;
}
