package com.asmj.marketplace.security;

import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MarketplaceUserDetailsService implements UserDetailsService {
    private final UserAccountRepository users;

    public MarketplaceUserDetailsService(UserAccountRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount account = users.findByEmailIgnoreCase(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
        String[] authorities;
        if (account.getRole() == com.asmj.marketplace.model.Role.ROLE_SUPER_ADMIN) {
            authorities = new String[] {"ROLE_SUPER_ADMIN", "ROLE_ADMIN"};
        } else if (account.getRole() == com.asmj.marketplace.model.Role.ROLE_CUSTOMER) {
            // Backward-compatible education alias: legacy customers continue to use their
            // existing role for old APIs while receiving Parent navigation/authorization.
            authorities = new String[] {"ROLE_CUSTOMER", "ROLE_PARENT"};
        } else {
            authorities = new String[] {account.getRole().name()};
        }
        return User.withUsername(account.getEmail())
                .password(account.getPassword())
                .authorities(authorities)
                .disabled(!account.isEnabled())
                .build();
    }
}
