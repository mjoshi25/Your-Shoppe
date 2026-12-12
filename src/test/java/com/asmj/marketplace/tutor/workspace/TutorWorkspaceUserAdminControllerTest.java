package com.asmj.marketplace.tutor.workspace;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.asmj.marketplace.audit.AuditService;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

class TutorWorkspaceUserAdminControllerTest {
    private UserAccountRepository users;
    private PasswordEncoder passwords;
    private AuditService audit;
    private com.asmj.marketplace.tutor.TutorStudentProfileRepository studentProfiles;
    private TutorWorkspaceUserAdminController controller;
    private final java.security.Principal admin=()->"admin@example.com";
    @BeforeEach void setUp(){users=mock(UserAccountRepository.class);passwords=mock(PasswordEncoder.class);audit=mock(AuditService.class);studentProfiles=mock(com.asmj.marketplace.tutor.TutorStudentProfileRepository.class);controller=new TutorWorkspaceUserAdminController(users,passwords,audit,studentProfiles);}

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
        assertEquals("redirect:/admin/tutor-workspace/users/new",view);
        verify(users,never()).save(any());
    }

    @Test void preventsAdministratorFromDisablingOwnAccount(){
        UserAccount self=new UserAccount();self.setId("admin1");self.setEmail("admin@example.com");self.setRole(Role.ROLE_ADMIN);self.setEnabled(true);
        when(users.findById("admin1")).thenReturn(java.util.Optional.of(self));
        String view=controller.changeEnabled("admin1",false,admin,new RedirectAttributesModelMap());
        assertEquals("redirect:/admin/tutor-workspace/users",view);
        verify(users,never()).save(any());
    }

    @Test void preventsRoleEscalationToSuperAdmin(){
        UserAccount target=new UserAccount();target.setId("u2");target.setEmail("parent@example.com");target.setRole(Role.ROLE_PARENT);
        when(users.findById("u2")).thenReturn(java.util.Optional.of(target));
        String view=controller.changeRole("u2","SUPER_ADMIN",admin,new RedirectAttributesModelMap());
        assertEquals("redirect:/admin/tutor-workspace/users",view);
        verify(users,never()).save(any());
    }
    @Test void preventsChangingParentRoleWhenLearnerProfilesAreLinked(){
        UserAccount parent=new UserAccount();parent.setId("parent-1");parent.setEmail("parent@example.com");parent.setRole(Role.ROLE_PARENT);
        when(users.findById("parent-1")).thenReturn(java.util.Optional.of(parent));
        when(studentProfiles.findByGuardianUserIdOrderByCreatedAtDesc("parent-1")).thenReturn(java.util.List.of(new com.asmj.marketplace.tutor.TutorStudentProfile()));
        String view=controller.changeRole("parent-1","TEACHER",admin,new RedirectAttributesModelMap());
        assertEquals("redirect:/admin/tutor-workspace/users",view);
        verify(users,never()).save(any());
    }

}
