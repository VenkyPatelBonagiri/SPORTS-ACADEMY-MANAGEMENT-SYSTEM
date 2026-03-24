package com.sportsacademy.service;

import com.sportsacademy.exception.ResourceNotFoundException;
import com.sportsacademy.model.Payment;
import com.sportsacademy.model.Payment.PaymentStatus;
import com.sportsacademy.model.Student;
import com.sportsacademy.model.Sport;
import com.sportsacademy.repository.PaymentRepository;
import com.sportsacademy.repository.StudentRepository;
import com.sportsacademy.repository.SportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service layer for Payment business logic.
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final SportRepository sportRepository;

    // ─── CREATE ────────────────────────────────────────────────────────────
    public Payment createPayment(Long studentId, Long sportId, Payment payment) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Student not found with id: " + studentId));

        Sport sport = sportRepository.findById(sportId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Sport not found with id: " + sportId));

        // Check for duplicate transactionId
        if (payment.getTransactionId() != null
                && paymentRepository.findByTransactionId(payment.getTransactionId()).isPresent()) {
            throw new IllegalArgumentException(
                "Transaction ID '" + payment.getTransactionId() + "' already exists.");
        }

        payment.setStudent(student);
        payment.setSport(sport);
        return paymentRepository.save(payment);
    }

    // ─── READ ALL ──────────────────────────────────────────────────────────
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // ─── READ BY ID ────────────────────────────────────────────────────────
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Payment not found with id: " + id));
    }

    // ─── READ BY STUDENT ──────────────────────────────────────────────────
    public List<Payment> getPaymentsByStudent(Long studentId) {
        return paymentRepository.findByStudentId(studentId);
    }

    // ─── READ BY STATUS ────────────────────────────────────────────────────
    public List<Payment> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }

    // ─── TOTAL PAID BY STUDENT ────────────────────────────────────────────
    public Double getTotalPaidByStudent(Long studentId) {
        Double total = paymentRepository.sumPaidAmountByStudentId(studentId);
        return total != null ? total : 0.0;
    }

    // ─── UPDATE ────────────────────────────────────────────────────────────
    public Payment updatePayment(Long id, Payment updatedPayment) {
        Payment existing = getPaymentById(id);
        existing.setAmount(updatedPayment.getAmount());
        existing.setPaymentDate(updatedPayment.getPaymentDate());
        existing.setDueDate(updatedPayment.getDueDate());
        existing.setPaymentMethod(updatedPayment.getPaymentMethod());
        existing.setMonthYear(updatedPayment.getMonthYear());
        existing.setStatus(updatedPayment.getStatus());
        existing.setRemarks(updatedPayment.getRemarks());
        return paymentRepository.save(existing);
    }

    // ─── DELETE ────────────────────────────────────────────────────────────
    public void deletePayment(Long id) {
        if (!paymentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Payment not found with id: " + id);
        }
        paymentRepository.deleteById(id);
    }
}
