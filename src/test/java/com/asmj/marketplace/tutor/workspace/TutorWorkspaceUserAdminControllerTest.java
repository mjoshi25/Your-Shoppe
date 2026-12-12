package com.asmj.marketplace.tutor.workspace;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.asmj.marketplace.audit.AuditService;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import com.asmj.marketplace.tutor.TutorStudentProfile;
import com.asmj.marketplace.tutor.TutorStudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

class TutorWorkspaceUserAdminControllerTest {
    private UserAccountRepository users;
    private PasswordEncoder passwords;
    private AuditService audit;
    private TutorStudentProfileRepository studentProfiles;
    private TutorWorkspaceUserAdminController controller;
    private final java.security.Principal admin=()->"admin@example.com";

    @BeforeEach void setUp(){
        users=mock(UserAccountRepository.class); passwords=mock(PasswordEncoder.class); audit=mock(AuditService.class);
        studentProfiles=mock(TutorStudentProfileRepository.class);
        controller=new TutorWorkspaceUserAdminController(users,passwords,audit,studentProfiles);
    }

    @Test void createsTeacherWithEncodedPasswordAndAudit(){
        when(users.existsByEmailIgnoreCase("teacher@example.com")).thenReturn(false);
        when(passwords.encode("StrongPass123!")).thenReturn("bcrypt-hash");
        when(users.save(any(UserAccount.class))).thenAnswer(inv->{UserAccount u=inv.getArgument(0);u.setId("u1");return u;});
        String view=controller.create("Teacher One","teacher@example.com","1234567890","StrongPass123!","StrongPass123!","TEACHER",admin,new RedirectAttributesModelMap());
        assertEquals("redirect:/admin/tutor-workspace/users",view);
        verify(users).save(argThat(u->u.getRole()==Role.ROLE_TEACHER && "bcrypt-hash".equals(u.getPassword()) && u.isEnabled()));
        verify(audit).record(eq("admin@example.com"),eq("ADMIN"),eq("TUTOR_WORKSPACE_USER_CREATED"),eq("USER_ACCOUNT"),eq("u1"),contains("ROLE_TEACHER"));
    }

    @Test void rejectsMarketplaceAndAdminRoles(){
        RedirectAttributesModelMap flash=new RedirectAttributesModelMap();
        String view=controller.create("Bad Role","bad@example.com","","StrongPass123!","StrongPass123!","ADMIN",admin,flash);
        assertEquals("redirect:/admin/tutor-workspace/users/new",view); verify(users,never()).save(any());
    }

    @Test void preventsAdministratorFromDisablingOwnAccount(){
        UserAccount self=new UserAccount();self.setId("admin1");self.setEmail("admin@example.com");self.setRole(Role.ROLE_ADMIN);self.setEnabled(true);
        when(users.findById("admin1")).thenReturn(java.util.Optional.of(self));
        assertEquals("redirect:/admin/tutor-workspace/users",controller.changeEnabled("admin1",false,admin,new RedirectAttributesModelMap()));
        verify(users,never()).save(any());
    }

    @Test void preventsRoleEscalationToSuperAdmin(){
        UserAccount target=new UserAccount();target.setId("u2");target.setEmail("parent@example.com");target.setRole(Role.ROLE_PARENT);
        when(users.findById("u2")).thenReturn(java.util.Optional.of(target));
        assertEquals("redirect:/admin/tutor-workspace/users",controller.changeRole("u2","SUPER_ADMIN",admin,new RedirectAttributesModelMap()));
        verify(users,never()).save(any());
    }

    @Test void preventsChangingParentRoleWhenLearnerProfilesAreLinked(){
        UserAccount parent=new UserAccount();parent.setId("parent-1");parent.setEmail("parent@example.com");parent.setRole(Role.ROLE_PARENT);
        when(users.findById("parent-1")).thenReturn(java.util.Optional.of(parent));
        when(studentProfiles.findByGuardianUserIdOrderByCreatedAtDesc("parent-1")).thenReturn(java.util.List.of(new TutorStudentProfile()));
        assertEquals("redirect:/admin/tutor-workspace/users",controller.changeRole("parent-1","TEACHER",admin,new RedirectAttributesModelMap()));
        verify(users,never()).save(any());
    }

    @Test void legacyCustomerWithLearnersIsLabelledAsParentWithoutMutatingStoredRole(){
        UserAccount legacy=new UserAccount();legacy.setId("legacy-parent");legacy.setEmail("parent@example.com");legacy.setFullName("Parent A");legacy.setRole(Role.ROLE_CUSTOMER);
        when(users.findAllByOrderByCreatedAtDesc()).thenReturn(java.util.List.of(legacy));
        when(studentProfiles.findByGuardianUserIdOrderByCreatedAtDesc("legacy-parent")).thenReturn(java.util.List.of(new TutorStudentProfile()));
        ExtendedModelMap model=new ExtendedModelMap();
        assertEquals("tutor-workspace/admin-users",controller.list("ALL","",admin,model));
        java.util.List<?> rows=(java.util.List<?>)model.get("accountRows");
        TutorWorkspaceUserAdminController.UserRow row=(TutorWorkspaceUserAdminController.UserRow)rows.get(0);
        assertEquals("Parent (legacy account)",row.displayRole()); assertTrue(row.hasLearners());
        assertEquals(Role.ROLE_CUSTOMER,legacy.getRole());
    }

    @Test void legacyCustomerWithoutLearnersIsMarkedForReview(){
        UserAccount legacy=new UserAccount();legacy.setId("legacy");legacy.setEmail("old@example.com");legacy.setRole(Role.ROLE_CUSTOMER);
        when(users.findAllByOrderByCreatedAtDesc()).thenReturn(java.util.List.of(legacy));
        when(studentProfiles.findByGuardianUserIdOrderByCreatedAtDesc("legacy")).thenReturn(java.util.List.of());
        ExtendedModelMap model=new ExtendedModelMap(); controller.list("ALL","",admin,model);
        java.util.List<?> rows=(java.util.List<?>)model.get("accountRows");
        TutorWorkspaceUserAdminController.UserRow row=(TutorWorkspaceUserAdminController.UserRow)rows.get(0);
        assertEquals("Legacy customer — review role",row.displayRole()); assertFalse(row.hasLearners());
    }

    @Test void preventsAdministratorFromChangingOwnRole(){
        UserAccount self=new UserAccount();self.setId("admin1");self.setEmail("admin@example.com");self.setRole(Role.ROLE_ADMIN);
        when(users.findById("admin1")).thenReturn(java.util.Optional.of(self));
        assertEquals("redirect:/admin/tutor-workspace/users",controller.changeRole("admin1","TEACHER",admin,new RedirectAttributesModelMap()));
        verify(users,never()).save(any());
    }
}
