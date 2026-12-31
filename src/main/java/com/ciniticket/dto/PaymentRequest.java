package com.ciniticket.dto;

import com.ciniticket.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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

    @Pattern(regexp = "^$|^[A-Za-z0-9._-]{2,}@[A-Za-z]{2,}$", message = "Enter a valid UPI ID")
    private String upiId;

    @Pattern(regexp = "^$|^[0-9]{16}$", message = "Card number must be exactly 16 digits")
    private String cardNumber;

    @Pattern(regexp = "^$|^(0[1-9]|1[0-2])/[0-9]{2}$", message = "Card expiry must be in MM/YY format")
    private String cardExpiry;

    @Pattern(regexp = "^$|^[0-9]{3,4}$", message = "CVV must be 3 or 4 digits")
    private String cardCvv;

    private String bankName;
}
