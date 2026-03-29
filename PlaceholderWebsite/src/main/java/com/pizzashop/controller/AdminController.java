package com.pizzashop.controller;

import com.pizzashop.model.Order;
import com.pizzashop.service.InvoiceService;
import com.pizzashop.service.OrderService;
import com.pizzashop.service.PizzaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final PizzaService   pizzaService;
    private final OrderService   orderService;
    private final InvoiceService invoiceService;

    @GetMapping
    public String dashboard(Model model) {
        List<Order> allOrders   = orderService.getAllOrders();
        List<Order> recentOrders = allOrders.stream().limit(8).toList();

        model.addAttribute("pendingOrders",  orderService.getOrdersByStatus(Order.OrderStatus.PENDING).size());
        model.addAttribute("totalPizzas",    pizzaService.getAllAvailablePizzas().size());
        model.addAttribute("totalOrders",    allOrders.size());
        model.addAttribute("deliveredToday", orderService.getOrdersByStatus(Order.OrderStatus.DELIVERED).size());
        model.addAttribute("recentOrders",   recentOrders);

        // Invoice stats
        model.addAttribute("totalInvoices",  invoiceService.countTotal());
        model.addAttribute("paidInvoices",   invoiceService.countPaid());
        model.addAttribute("totalRevenue",   invoiceService.totalRevenue());
        return "admin/dashboard";
    }

    @GetMapping("/orders")
    public String listOrders(@RequestParam(required = false) Order.OrderStatus status, Model model) {
        if (status != null) {
            model.addAttribute("orders", orderService.getOrdersByStatus(status));
            model.addAttribute("selectedStatus", status);
        } else {
            model.addAttribute("orders", orderService.getAllOrders());
        }
        model.addAttribute("statuses", Order.OrderStatus.values());
        return "admin/order";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam Order.OrderStatus status,
                                    RedirectAttributes ra) {
        orderService.updateOrderStatus(id, status);
        ra.addFlashAttribute("message", "✅ Đã cập nhật trạng thái đơn hàng!");
        return "redirect:/admin/orders";
    }
}
