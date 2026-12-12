package com.asmj.marketplace.tutor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TutorStudentServiceOwnershipTest {
    private TutorStudentProfileRepository repository;
    private TutorConnectSettingsService settings;
    private TutorStudentService service;
    @BeforeEach void setUp(){repository=mock(TutorStudentProfileRepository.class);settings=mock(TutorConnectSettingsService.class);service=new TutorStudentService(repository,settings);}

    @Test void cannotEditAnotherGuardiansStudentProfile(){
        TutorStudentProfile profile=new TutorStudentProfile();profile.setId("student-1");profile.setGuardianUserId("guardian-A");
        when(repository.findById("student-1")).thenReturn(Optional.of(profile));
        com.asmj.marketplace.model.UserAccount guardian=new com.asmj.marketplace.model.UserAccount();guardian.setId("guardian-B");
        TutorStudentProfile form=new TutorStudentProfile();form.setId("student-1");
        assertThrows(IllegalArgumentException.class,()->service.save(guardian,form,true));
        verify(repository,never()).save(any());
    }

    @Test void cannotDeleteAnotherGuardiansStudentProfile(){
        TutorStudentProfile profile=new TutorStudentProfile();profile.setId("student-1");profile.setGuardianUserId("guardian-A");
        when(repository.findById("student-1")).thenReturn(Optional.of(profile));
        com.asmj.marketplace.model.UserAccount guardian=new com.asmj.marketplace.model.UserAccount();guardian.setId("guardian-B");
        assertThrows(IllegalArgumentException.class,()->service.delete(guardian,"student-1"));
        verify(repository,never()).delete(any(TutorStudentProfile.class));
    }

    @Test void requiresGuardianConsentBeforeSavingStudent(){
        TutorConnectSettings config=new TutorConnectSettings();config.setEnabled(true);when(settings.get()).thenReturn(config);
        com.asmj.marketplace.model.UserAccount guardian=new com.asmj.marketplace.model.UserAccount();guardian.setId("guardian-A");
        assertThrows(IllegalArgumentException.class,()->service.save(guardian,new TutorStudentProfile(),false));
        verify(repository,never()).save(any());
    }
}
