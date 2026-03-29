package com.pizzashop.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String invoiceNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Thông tin khách hàng snapshot (lưu tại thời điểm xuất hóa đơn)
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerAddress;

    // Tài chính
    private BigDecimal subtotal;
    private BigDecimal deliveryFee;
    private BigDecimal discount   = BigDecimal.ZERO;
    private BigDecimal taxRate    = BigDecimal.valueOf(0.10); // 10% VAT
    private BigDecimal taxAmount;
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status  = InvoiceStatus.ISSUED;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    private String notes;

    private LocalDateTime issuedAt  = LocalDateTime.now();
    private LocalDateTime paidAt;
    private LocalDateTime cancelledAt;

    public enum InvoiceStatus {
        ISSUED, PAID, CANCELLED
    }

    public enum PaymentStatus {
        UNPAID, PAID, REFUNDED
    }
}
