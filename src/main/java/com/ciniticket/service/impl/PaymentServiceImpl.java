package com.ciniticket.service.impl;

import com.ciniticket.dto.PaymentRequest;
import com.ciniticket.entity.Booking;
import com.ciniticket.entity.Payment;
import com.ciniticket.enums.PaymentStatus;
import com.ciniticket.exception.PaymentFailedException;
import com.ciniticket.repository.PaymentRepository;
import com.ciniticket.service.PaymentService;
import com.ciniticket.util.BookingNumberUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public Payment processPayment(Booking booking, PaymentRequest request) {
        String outcome = (request.getSimulatedOutcome() != null) ? request.getSimulatedOutcome().trim().toUpperCase() : "SUCCESS";
        String txnId = BookingNumberUtil.generateTransactionId();

        if ("FAILED".equals(outcome)) {
            log.warn("Payment simulation resulted in FAILED for booking {}", booking.getBookingNumber());
            Payment failedPayment = Payment.builder()
                    .booking(booking)
                    .transactionId(txnId)
                    .amount(booking.getTotalAmount())
                    .paymentMethod(request.getPaymentMethod())
                    .paymentStatus(PaymentStatus.FAILED)
                    .paymentDate(LocalDateTime.now())
                    .build();
            paymentRepository.save(failedPayment);
            throw new PaymentFailedException("Payment processing failed or was declined by the issuing bank. Please try again.");
        }

        // Successful payment
        Payment payment = Payment.builder()
                .booking(booking)
                .transactionId(txnId)
                .amount(booking.getTotalAmount())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.SUCCESS)
                .paymentDate(LocalDateTime.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment SUCCESS for booking {} with txnId {}", booking.getBookingNumber(), txnId);
        return savedPayment;
    }

    @Override
    public Payment refundPayment(Booking booking) {
        Payment payment = paymentRepository.findByBookingId(booking.getId())
                .orElse(null);

        if (payment != null) {
            payment.setPaymentStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(payment);
            log.info("Refund processed for booking {} on txnId {}", booking.getBookingNumber(), payment.getTransactionId());
            return payment;
        }
        return null;
    }
}
