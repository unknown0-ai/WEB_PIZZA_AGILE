package com.pizzashop.service;

import com.pizzashop.model.Invoice;
import com.pizzashop.model.Order;
import com.pizzashop.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    /**
     * Tạo hóa đơn từ một đơn hàng.
     * Nếu đơn hàng đã có hóa đơn → trả về hóa đơn cũ (idempotent).
     */
    @Transactional
    public Invoice createFromOrder(Order order) {
        // Kiểm tra đã có hóa đơn chưa
        return invoiceRepository.findByOrder(order)
                .orElseGet(() -> buildAndSave(order));
    }

    private Invoice buildAndSave(Order order) {
        Invoice inv = new Invoice();
        inv.setInvoiceNumber(generateInvoiceNumber());
        inv.setOrder(order);

        // Snapshot thông tin khách
        inv.setCustomerName(order.getCustomerName());
        inv.setCustomerEmail(order.getCustomerEmail());
        inv.setCustomerPhone(order.getCustomerPhone());
        inv.setCustomerAddress(order.getDeliveryAddress());

        // Tài chính
        BigDecimal subtotal     = order.getSubtotal()     != null ? order.getSubtotal()     : BigDecimal.ZERO;
        BigDecimal deliveryFee  = order.getDeliveryFee()  != null ? order.getDeliveryFee()  : BigDecimal.ZERO;
        BigDecimal discount     = order.getDiscount()     != null ? order.getDiscount()     : BigDecimal.ZERO;

        BigDecimal taxRate      = BigDecimal.valueOf(0.10);
        BigDecimal taxable      = subtotal.subtract(discount);
        BigDecimal taxAmount    = taxable.multiply(taxRate).setScale(0, RoundingMode.HALF_UP);
        BigDecimal total        = taxable.add(taxAmount).add(deliveryFee);

        inv.setSubtotal(subtotal);
        inv.setDeliveryFee(deliveryFee);
        inv.setDiscount(discount);
        inv.setTaxRate(taxRate);
        inv.setTaxAmount(taxAmount);
        inv.setTotal(total);

        // Nếu đơn đã giao → tự động đánh dấu đã thanh toán
        if (order.getStatus() == Order.OrderStatus.DELIVERED) {
            inv.setStatus(Invoice.InvoiceStatus.PAID);
            inv.setPaymentStatus(Invoice.PaymentStatus.PAID);
            inv.setPaidAt(LocalDateTime.now());
        }

        return invoiceRepository.save(inv);
    }

    public Invoice getById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found: " + id));
    }

    public Invoice getByNumber(String number) {
        return invoiceRepository.findByInvoiceNumber(number)
                .orElseThrow(() -> new RuntimeException("Invoice not found: " + number));
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAllByOrderByIssuedAtDesc();
    }

    @Transactional
    public Invoice markPaid(Long id) {
        Invoice inv = getById(id);
        inv.setPaymentStatus(Invoice.PaymentStatus.PAID);
        inv.setStatus(Invoice.InvoiceStatus.PAID);
        inv.setPaidAt(LocalDateTime.now());
        return invoiceRepository.save(inv);
    }

    @Transactional
    public Invoice cancel(Long id) {
        Invoice inv = getById(id);
        inv.setStatus(Invoice.InvoiceStatus.CANCELLED);
        inv.setCancelledAt(LocalDateTime.now());
        return invoiceRepository.save(inv);
    }

    // Stats for dashboard
    public long countTotal()       { return invoiceRepository.count(); }
    public long countPaid()        { return invoiceRepository.countByPaymentStatus(Invoice.PaymentStatus.PAID); }
    public long countUnpaid()      { return invoiceRepository.countByPaymentStatus(Invoice.PaymentStatus.UNPAID); }
    public BigDecimal totalRevenue(){ return invoiceRepository.sumPaidRevenue(); }

    private String generateInvoiceNumber() {
        String ts   = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String rand = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "INV-" + ts + "-" + rand;
    }
}
