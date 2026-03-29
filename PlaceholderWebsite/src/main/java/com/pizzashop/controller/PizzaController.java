package com.pizzashop.controller;

import com.pizzashop.model.Pizza;
import com.pizzashop.repository.CategoryRepository;
import com.pizzashop.repository.PizzaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class PizzaController {

    @Autowired PizzaRepository pizzaRepo;
    @Autowired CategoryRepository categoryRepo;

    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    // ── Lưu file upload, trả về đường dẫn web ──
    private String saveUploadedFile(MultipartFile file) throws Exception {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Files.write(uploadPath.resolve(filename), file.getBytes());
        return "/uploads/" + filename;
    }

    // ── LIST ──
    @GetMapping("/pizza")
    public String list(Model model,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long categoryId) {

        List<Pizza> pizzas;

        if (keyword != null && !keyword.isBlank()) {
            pizzas = pizzaRepo.findByNameContainingOrDescriptionContaining(keyword, keyword);
        } else if (categoryId != null) {
            pizzas = pizzaRepo.findByCategoryId(categoryId);
        } else {
            pizzas = pizzaRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
        }

        // ❗ tránh null
        if (pizzas == null) pizzas = new ArrayList<>();

        model.addAttribute("list", pizzas);
        model.addAttribute("allList", pizzaRepo.findAll());
        model.addAttribute("availablecount",
                pizzaRepo.findAll().stream().filter(Pizza::isAvailable).count());
        model.addAttribute("availablecountfeatured",
                pizzaRepo.findAll().stream().filter(Pizza::isFeatured).count());
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", categoryId);

        return "List";
    }

    // ── ADD FORM ──
    @GetMapping("/pizza/add")
    public String showAddForm(Model model) {
        model.addAttribute("pizza", new Pizza());
        model.addAttribute("categories", categoryRepo.findAll());
        return "fragments/Form";
    }

    // ── ADD SAVE ──
    @PostMapping("/pizza/add")
    public String add(@RequestParam String name,
                      @RequestParam(required = false) String description,
                      @RequestParam BigDecimal priceSmall,
                      @RequestParam BigDecimal priceMedium,
                      @RequestParam BigDecimal priceLarge,
                      @RequestParam(required = false) MultipartFile imageFile,
                      @RequestParam(required = false) String ingredients,
                      @RequestParam(required = false) Long categoryId,
                      @RequestParam(defaultValue = "true") boolean available,
                      @RequestParam(defaultValue = "false") boolean featured,
                      RedirectAttributes ra) {
        try {
            Pizza pizza = new Pizza();
            pizza.setName(name);
            pizza.setDescription(description);
            pizza.setPriceSmall(priceSmall);
            pizza.setPriceMedium(priceMedium);
            pizza.setPriceLarge(priceLarge);
            pizza.setIngredients(ingredients);
            pizza.setAvailable(available);
            pizza.setFeatured(featured);

            if (imageFile != null && !imageFile.isEmpty()) {
                pizza.setImageUrl(saveUploadedFile(imageFile));
            }
            if (categoryId != null) {
                pizza.setCategory(categoryRepo.findById(categoryId).orElse(null));
            }
            pizzaRepo.save(pizza);
            ra.addFlashAttribute("message", "✅ Đã thêm pizza \"" + name + "\" thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "❌ Lỗi: " + e.getMessage());
        }
        return "redirect:/pizza";
    }

    // ── EDIT FORM ──
    @GetMapping("/pizza/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Pizza pizza = pizzaRepo.findById(id).orElse(null);
        if (pizza == null) return "redirect:/pizza";
        model.addAttribute("pizza", pizza);
        model.addAttribute("categories", categoryRepo.findAll());
        return "fragments/Form";
    }

    // ── EDIT SAVE ──
    @PostMapping("/pizza/edit/{id}")
    public String edit(@PathVariable Long id,
                       @RequestParam String name,
                       @RequestParam(required = false) String description,
                       @RequestParam BigDecimal priceSmall,
                       @RequestParam BigDecimal priceMedium,
                       @RequestParam BigDecimal priceLarge,
                       @RequestParam(required = false) MultipartFile imageFile,
                       @RequestParam(required = false) String existingImageUrl,
                       @RequestParam(required = false) String ingredients,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "false") boolean available,
                       @RequestParam(defaultValue = "false") boolean featured,
                       RedirectAttributes ra) {
        try {
            Pizza pizza = pizzaRepo.findById(id).orElse(null);
            if (pizza == null) return "redirect:/pizza";

            pizza.setName(name);
            pizza.setDescription(description);
            pizza.setPriceSmall(priceSmall);
            pizza.setPriceMedium(priceMedium);
            pizza.setPriceLarge(priceLarge);
            pizza.setIngredients(ingredients);
            pizza.setAvailable(available);
            pizza.setFeatured(featured);

            // Upload ảnh mới nếu có, không thì giữ ảnh cũ
            if (imageFile != null && !imageFile.isEmpty()) {
                pizza.setImageUrl(saveUploadedFile(imageFile));
            } else if (existingImageUrl != null && !existingImageUrl.isBlank()) {
                pizza.setImageUrl(existingImageUrl);
            }

            if (categoryId != null) {
                pizza.setCategory(categoryRepo.findById(categoryId).orElse(null));
            }
            pizzaRepo.save(pizza);
            ra.addFlashAttribute("message", "✅ Đã cập nhật pizza \"" + name + "\"!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "❌ Lỗi: " + e.getMessage());
        }
        return "redirect:/pizza";
    }

    // ── DELETE ──
    @PostMapping("/pizza/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Pizza p = pizzaRepo.findById(id).orElse(null);
        String name = p != null ? p.getName() : "Pizza";
        pizzaRepo.deleteById(id);
        ra.addFlashAttribute("message", "🗑️ Đã xóa \"" + name + "\"");
        return "redirect:/pizza";
    }
}
