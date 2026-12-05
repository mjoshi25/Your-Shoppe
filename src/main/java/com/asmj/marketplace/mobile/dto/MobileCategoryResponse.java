package com.asmj.marketplace.mobile.dto;

import com.asmj.marketplace.model.Category;
import java.util.List;

public record MobileCategoryResponse(String id, String name, List<String> subcategories) {
    public static MobileCategoryResponse from(Category category) {
        return new MobileCategoryResponse(category.getId(), category.getName(), category.getActiveSubcategories());
    }
}
