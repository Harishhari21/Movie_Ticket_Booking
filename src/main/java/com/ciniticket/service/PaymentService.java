package com.ciniticket.service;

import com.ciniticket.dto.PaymentRequest;
import com.ciniticket.entity.Booking;
import com.ciniticket.entity.Payment;

public interface PaymentService {
    Payment processPayment(Booking booking, PaymentRequest paymentRequest);
    Payment refundPayment(Booking booking);
}
