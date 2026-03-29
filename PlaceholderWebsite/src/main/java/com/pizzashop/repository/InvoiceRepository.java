package com.pizzashop.repository;

import com.pizzashop.model.Invoice;
import com.pizzashop.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    Optional<Invoice> findByOrder(Order order);
    Optional<Invoice> findByOrderId(Long orderId);

    List<Invoice> findAllByOrderByIssuedAtDesc();

    List<Invoice> findByStatus(Invoice.InvoiceStatus status);
    List<Invoice> findByPaymentStatus(Invoice.PaymentStatus paymentStatus);

    List<Invoice> findByIssuedAtBetween(LocalDateTime from, LocalDateTime to);

    @Query("SELECT COALESCE(SUM(i.total), 0) FROM Invoice i WHERE i.paymentStatus = 'PAID'")
    BigDecimal sumPaidRevenue();

    long countByStatus(Invoice.InvoiceStatus status);
    long countByPaymentStatus(Invoice.PaymentStatus paymentStatus);
}
