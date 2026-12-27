package com.asmj.marketplace.controller;

import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.advertising.AdvertisingService;
import com.asmj.marketplace.advertising.AdCampaign;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import org.springframework.ui.Model;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentUserAdvice {
    private final com.asmj.marketplace.repository.CategoryRepository categories; private final UserAccountRepository users; private final AdvertisingService advertising; private final com.asmj.marketplace.notification.NotificationService notifications;
    public CurrentUserAdvice(com.asmj.marketplace.repository.CategoryRepository categories, UserAccountRepository users, AdvertisingService advertising, com.asmj.marketplace.notification.NotificationService notifications) { this.categories = categories; this.users = users; this.advertising = advertising; this.notifications = notifications; }

    /**
     * Resolve Spring Security's deferred CSRF token while the response is still uncommitted.
     * Public pages such as the homepage contain POST forms and render the token in Thymeleaf.
     * Eager resolution here prevents Thymeleaf from triggering session creation late in view rendering.
     */
    @ModelAttribute("_csrf")
    public CsrfToken exposeCsrfToken(HttpServletRequest request) {
        Object value = request.getAttribute("_csrf");
        if (value instanceof CsrfToken csrfToken) {
            csrfToken.getToken();
            return csrfToken;
        }
        return null;
    }

    @ModelAttribute
    public void addSignedInUser(Principal principal, Model model, HttpServletRequest request) {
        model.addAttribute("navigationProductCategories", categories.findByActiveTrueOrderByNameAsc());
        Map<String,List<AdCampaign>> slots = new HashMap<>();
        // Always expose every supported placement, even when no live campaign exists.
        // Thymeleaf's map-property syntax throws when a key is absent.
        for (String code : List.of("HOME_HERO", "HOME_CARD", "CATEGORY_BANNER",
                "SEARCH_SPONSORED", "PRODUCT_DETAIL", "CART_BANNER")) {
            slots.put(code, new ArrayList<>());
        }
        String categoryId=request.getParameter("categoryId");
        jakarta.servlet.http.HttpSession session=request.getSession(false);
        String targetPin=session==null?null:(String)session.getAttribute("asmjAdTargetPin");
        for (AdCampaign campaign : advertising.allLive(targetPin,categoryId)) {
            slots.computeIfAbsent(campaign.getPlacementCode(), k -> new ArrayList<>()).add(campaign);
        }
        model.addAttribute("adTargetPin",targetPin==null?"":targetPin);
        model.addAttribute("adsByPlacement", slots);
        if (principal != null) {
            UserAccount user = users.findByEmailIgnoreCase(principal.getName()).orElse(null);
            if (user != null) { model.addAttribute("signedInUser", user); model.addAttribute("unreadNotificationCount", notifications.unread(user.getId())); }
        }
    }
}
