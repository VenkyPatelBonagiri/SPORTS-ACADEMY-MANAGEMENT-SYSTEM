package com.sportsacademy.controller;

import com.sportsacademy.model.Payment;
import com.sportsacademy.model.Payment.PaymentStatus;
import com.sportsacademy.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Payment management.
 * Base URL: /api/payments
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * POST /api/payments?studentId=1&sportId=2
     * Record a new payment.
     */
    @PostMapping
    public ResponseEntity<Payment> createPayment(
            @RequestParam Long studentId,
            @RequestParam Long sportId,
            @Valid @RequestBody Payment payment) {
        return new ResponseEntity<>(
            paymentService.createPayment(studentId, sportId, payment),
            HttpStatus.CREATED);
    }

    // ─── GET /api/payments ──────────────────────────── READ ALL ───────────
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    // ─── GET /api/payments/{id} ─────────────────────── READ BY ID ─────────
//    @GetMapping("/{id}")
//    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
//        return ResponseEntity.ok(paymentService.getPaymentById(id));
//    }

    // ─── GET /api/payments/student/{studentId} ──────── BY STUDENT ─────────
//    @GetMapping("/student/{studentId}")
//    public ResponseEntity<List<Payment>> getPaymentsByStudent(@PathVariable Long studentId) {
//        return ResponseEntity.ok(paymentService.getPaymentsByStudent(studentId));
//    }

    // ─── GET /api/payments/status/{status} ─────────── BY STATUS ───────────
//    @GetMapping("/status/{status}")
//    public ResponseEntity<List<Payment>> getByStatus(@PathVariable PaymentStatus status) {
//        return ResponseEntity.ok(paymentService.getPaymentsByStatus(status));
//    }

    /**
     * GET /api/payments/student/{studentId}/total
     * Get total amount paid by a student.
     */
//    @GetMapping("/student/{studentId}/total")
//    public ResponseEntity<Map<String, Object>> getTotalPaidByStudent(
//            @PathVariable Long studentId) {
//        Double total = paymentService.getTotalPaidByStudent(studentId);
//        return ResponseEntity.ok(Map.of(
//            "studentId", studentId,
//            "totalPaid", total
//        ));
//    }

    // ─── PUT /api/payments/{id} ─────────────────────── UPDATE ─────────────
    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(@PathVariable Long id,
                                                 @Valid @RequestBody Payment payment) {
        return ResponseEntity.ok(paymentService.updatePayment(id, payment));
    }

    // ─── DELETE /api/payments/{id} ──────────────────── DELETE ─────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return ResponseEntity.ok("Payment with id " + id + " deleted successfully.");
    }
}
