package com.asmj.marketplace.mobile.controller;

import com.asmj.marketplace.mobile.dto.MobileCategoryResponse;
import com.asmj.marketplace.mobile.dto.MobileProductResponse;
import com.asmj.marketplace.model.Category;
import com.asmj.marketplace.product.Product;
import com.asmj.marketplace.product.ProductRepository;
import com.asmj.marketplace.product.ProductStatus;
import com.asmj.marketplace.repository.CategoryRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mobile/catalog")
public class MobileCatalogController {
    private final ProductRepository products;
    private final CategoryRepository categories;

    public MobileCatalogController(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    @GetMapping("/products")
    public Map<String, Object> products(
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false, name = "q") String query) {
        List<Category> activeCategories = categories.findByActiveTrueOrderByNameAsc();
        List<String> activeCategoryIds = activeCategories.stream().map(Category::getId).toList();
        List<Product> visible = products.findByStatusOrderByCreatedAtDesc(ProductStatus.ACTIVE).stream()
                .filter(p -> p.getCategoryId() == null || activeCategoryIds.contains(p.getCategoryId()))
                .filter(p -> categoryId == null || categoryId.isBlank() || categoryId.equals(p.getCategoryId()))
                .filter(p -> query == null || query.isBlank()
                        || contains(p.getName(), query) || contains(p.getDescription(), query)
                        || contains(p.getCategoryName(), query) || contains(p.getSubcategoryName(), query))
                .collect(Collectors.toList());

        return Map.of(
                "categories", activeCategories.stream().map(MobileCategoryResponse::from).toList(),
                "products", visible.stream().map(MobileProductResponse::from).toList()
        );
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(java.util.Locale.ROOT)
                .contains(query.trim().toLowerCase(java.util.Locale.ROOT));
    }
}
