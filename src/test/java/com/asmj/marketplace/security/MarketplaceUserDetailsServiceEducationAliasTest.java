package com.asmj.marketplace.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

class MarketplaceUserDetailsServiceEducationAliasTest {
    @Test void legacyCustomerKeepsCustomerAuthorityAndReceivesParentAlias() {
        UserAccountRepository repository = mock(UserAccountRepository.class);
        UserAccount account = new UserAccount();
        account.setEmail("legacy@example.com"); account.setPassword("hash"); account.setRole(Role.ROLE_CUSTOMER);
        when(repository.findByEmailIgnoreCase("legacy@example.com")).thenReturn(Optional.of(account));

        UserDetails details = new MarketplaceUserDetailsService(repository).loadUserByUsername("legacy@example.com");

        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PARENT")));
    }
}
