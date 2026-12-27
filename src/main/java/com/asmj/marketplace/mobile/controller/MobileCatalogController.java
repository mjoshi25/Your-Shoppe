package com.asmj.marketplace.mobile.controller;

import com.asmj.marketplace.mobile.dto.MobileCategoryResponse;
import com.asmj.marketplace.mobile.dto.MobileProductResponse;
import com.asmj.marketplace.mobile.dto.MobileProductDetailResponse;
import com.asmj.marketplace.repository.VendorProfileRepository;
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
    @org.springframework.beans.factory.annotation.Autowired private com.asmj.marketplace.product.PublicProductEligibility publicEligibility;

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final VendorProfileRepository vendorProfiles;

    public MobileCatalogController(ProductRepository products, CategoryRepository categories, VendorProfileRepository vendorProfiles) {
        this.products = products;
        this.categories = categories;
        this.vendorProfiles = vendorProfiles;
    }

    @GetMapping("/products")
    public Map<String, Object> products(
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false, name = "q") String query) {
        List<Category> activeCategories = categories.findByActiveTrueOrderByNameAsc();
        String selectedCategoryName = (categoryId == null || categoryId.isBlank()) ? null
                : activeCategories.stream()
                    .filter(c -> categoryId.equals(c.getId()))
                    .map(Category::getName)
                    .findFirst().orElse(null);
        List<Product> visible = products.findByStatusAndVendorUserIdInOrderByCreatedAtDesc(ProductStatus.ACTIVE,publicEligibility.vendorIds(),org.springframework.data.domain.Pageable.unpaged()).stream()
                .filter(p -> categoryId == null || categoryId.isBlank()
                        || categoryId.equals(p.getCategoryId())
                        || (selectedCategoryName != null && selectedCategoryName.equalsIgnoreCase(p.getCategoryName())))
                .filter(p -> query == null || query.isBlank()
                        || contains(p.getName(), query) || contains(p.getDescription(), query)
                        || contains(p.getCategoryName(), query) || contains(p.getSubcategoryName(), query))
                .collect(Collectors.toList());

        return Map.of(
                "categories", activeCategories.stream().map(MobileCategoryResponse::from).toList(),
                "products", visible.stream().map(MobileProductResponse::from).toList()
        );
    }


    @GetMapping("/products/{id}")
    public MobileProductDetailResponse productDetail(@org.springframework.web.bind.annotation.PathVariable String id) {
        Product product = products.findById(id)
                .filter(publicEligibility::allowed)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Product not found."));
        var profile = vendorProfiles.findByUserId(product.getVendorUserId()).orElse(null);
        return MobileProductDetailResponse.from(product, profile);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(java.util.Locale.ROOT)
                .contains(query.trim().toLowerCase(java.util.Locale.ROOT));
    }
}
