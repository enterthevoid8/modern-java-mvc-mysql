package com.example.modernmvcmysql.controller;

import com.example.modernmvcmysql.exception.DuplicateSkuException;
import com.example.modernmvcmysql.model.Product;
import com.example.modernmvcmysql.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/products")
public class ProductController {

    private static final int PAGE_SIZE = 8;

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String listProducts(@RequestParam(defaultValue = "") String keyword,
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
        Page<Product> products = productService.searchProducts(keyword, page, PAGE_SIZE);
        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        return "products/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Product product = new Product();
        product.setActive(true);
        product.setPrice(BigDecimal.ZERO);
        product.setStockQuantity(0);
        model.addAttribute("product", product);
        model.addAttribute("pageTitle", "Create Product");
        model.addAttribute("formAction", "/products");
        return "products/form";
    }

    @PostMapping
    public String createProduct(@Valid @ModelAttribute("product") Product product,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Create Product");
            model.addAttribute("formAction", "/products");
            return "products/form";
        }

        try {
            Product savedProduct = productService.createProduct(product);
            redirectAttributes.addFlashAttribute("successMessage", "Product created successfully.");
            return "redirect:/products/" + savedProduct.getId();
        } catch (DuplicateSkuException exception) {
            bindingResult.rejectValue("sku", "duplicate", exception.getMessage());
            model.addAttribute("pageTitle", "Create Product");
            model.addAttribute("formAction", "/products");
            return "products/form";
        }
    }

    @GetMapping("/{id}")
    public String showProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getProduct(id));
        return "products/detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getProduct(id));
        model.addAttribute("pageTitle", "Edit Product");
        model.addAttribute("formAction", "/products/" + id);
        return "products/form";
    }

    @PostMapping("/{id}")
    public String updateProduct(@PathVariable Long id,
                                @Valid @ModelAttribute("product") Product product,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Product");
            model.addAttribute("formAction", "/products/" + id);
            return "products/form";
        }

        try {
            productService.updateProduct(id, product);
            redirectAttributes.addFlashAttribute("successMessage", "Product updated successfully.");
            return "redirect:/products/" + id;
        } catch (DuplicateSkuException exception) {
            bindingResult.rejectValue("sku", "duplicate", exception.getMessage());
            model.addAttribute("pageTitle", "Edit Product");
            model.addAttribute("formAction", "/products/" + id);
            return "products/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("successMessage", "Product deleted successfully.");
        return "redirect:/products";
    }
}
