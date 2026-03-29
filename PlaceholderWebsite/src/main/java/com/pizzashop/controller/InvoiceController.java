package com.pizzashop.controller;

import com.pizzashop.model.Invoice;
import com.pizzashop.model.Order;
import com.pizzashop.service.InvoiceService;
import com.pizzashop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/invoices")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final OrderService   orderService;

    /** Danh sách tất cả hóa đơn */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("invoices",      invoiceService.getAllInvoices());
        model.addAttribute("totalCount",    invoiceService.countTotal());
        model.addAttribute("paidCount",     invoiceService.countPaid());
        model.addAttribute("unpaidCount",   invoiceService.countUnpaid());
        model.addAttribute("totalRevenue",  invoiceService.totalRevenue());
        return "admin/invoices";
    }

    /** Tạo hóa đơn từ đơn hàng (idempotent) */
    @PostMapping("/create/{orderId}")
    public String createFromOrder(@PathVariable Long orderId, RedirectAttributes ra) {
        Order order = orderService.getAllOrders().stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        Invoice inv = invoiceService.createFromOrder(order);
        ra.addFlashAttribute("message", "✅ Đã tạo hóa đơn " + inv.getInvoiceNumber());
        return "redirect:/admin/invoices/" + inv.getId();
    }

    /** Chi tiết + xem/in hóa đơn */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Invoice inv = invoiceService.getById(id);
        model.addAttribute("invoice", inv);
        return "admin/invoice-detail";
    }

    /** Đánh dấu đã thanh toán */
    @PostMapping("/{id}/paid")
    public String markPaid(@PathVariable Long id, RedirectAttributes ra) {
        invoiceService.markPaid(id);
        ra.addFlashAttribute("message", "✅ Đã đánh dấu thanh toán!");
        return "redirect:/admin/invoices/" + id;
    }

    /** Hủy hóa đơn */
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes ra) {
        invoiceService.cancel(id);
        ra.addFlashAttribute("message", "🚫 Hóa đơn đã bị hủy.");
        return "redirect:/admin/invoices/" + id;
    }

    /** Tạo hóa đơn hàng loạt cho tất cả đơn DELIVERED chưa có hóa đơn */
    @PostMapping("/generate-all")
    public String generateAll(RedirectAttributes ra) {
        long count = orderService.getAllOrders().stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.DELIVERED)
                .peek(invoiceService::createFromOrder)
                .count();
        ra.addFlashAttribute("message", "✅ Đã tạo hóa đơn cho " + count + " đơn hàng đã giao.");
        return "redirect:/admin/invoices";
    }
}
