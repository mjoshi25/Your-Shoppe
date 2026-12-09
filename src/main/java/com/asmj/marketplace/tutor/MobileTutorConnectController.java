package com.asmj.marketplace.tutor;

import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Authenticated REST facade for the existing Tutor Connect domain services. */
@RestController
@RequestMapping("/api/mobile/tutor-connect")
public class MobileTutorConnectController {
    private final UserAccountRepository users;
    private final TutorConnectSettingsService settings;
    private final TutorDiscoveryService discovery;
    private final TutorStudentService students;
    private final TutorEngagementService engagements;
    private final TutorSafetyService safety;
    private final TutorProfileRepository tutorProfiles;

    public MobileTutorConnectController(UserAccountRepository users, TutorConnectSettingsService settings,
            TutorDiscoveryService discovery, TutorStudentService students, TutorEngagementService engagements,
            TutorSafetyService safety, TutorProfileRepository tutorProfiles) {
        this.users=users; this.settings=settings; this.discovery=discovery; this.students=students;
        this.engagements=engagements; this.safety=safety; this.tutorProfiles=tutorProfiles;
    }
    private UserAccount actor(Principal p) {
        if (p==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findByEmailIgnoreCase(p.getName()).filter(UserAccount::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    private UserAccount parent(Principal p) {
        UserAccount u=actor(p);
        if (u.getRole()!=Role.ROLE_CUSTOMER) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"A customer/parent account is required.");
        return u;
    }
    private Map<String,Object> tutorView(TutorProfile t) {
        Map<String,Object> m=new LinkedHashMap<>(); m.put("id",t.getId()); m.put("name",t.getFullName());
        m.put("bio",t.getBio()); m.put("qualification",t.getHighestQualification()); m.put("experience",t.getTeachingExperience());
        m.put("subjects",t.getSubjects()); m.put("grades",t.getGrades()); m.put("modes",t.getTeachingModes());
        m.put("languages",t.getLanguages()); m.put("city",t.getCity()); m.put("state",t.getState()); m.put("pinCode",t.getPinCode());
        return m;
    }
    private Map<String,Object> studentView(TutorStudentProfile s) {
        Map<String,Object> m=new LinkedHashMap<>(); m.put("id",s.getId());m.put("name",s.getStudentDisplayName());m.put("ageBand",s.getAgeBand());
        m.put("grade",s.getGrade());m.put("subjects",s.getSubjects());m.put("learningMode",s.getLearningMode());m.put("city",s.getCity());
        m.put("pinCode",s.getPinCode());m.put("guardianConsent",s.isGuardianConsent());return m;
    }
    @GetMapping("/status") public Map<String,Object> status() {
        TutorConnectSettings c=settings.get(); Map<String,Object> m=new LinkedHashMap<>();m.put("enabled",c.isEnabled());
        m.put("registrationFeePaise",c.getTeacherRegistrationFeePaise());m.put("commissionPercent",c.getDefaultMonthlyCommissionPercent());
        m.put("onlinePaymentsEnabled",c.isOnlinePaymentsEnabled());m.put("directPaymentsEnabled",c.isDirectPaymentsEnabled());return m;
    }
    @GetMapping("/tutors") public List<Map<String,Object>> tutors(@RequestParam(required=false) String subject,
            @RequestParam(required=false) String grade,@RequestParam(required=false) String mode,
            @RequestParam(required=false) String city,@RequestParam(required=false) String pinCode) {
        return discovery.search(subject,grade,mode,city,pinCode).stream().map(this::tutorView).toList();
    }
    @GetMapping("/students") public List<Map<String,Object>> students(Principal p) { return students.list(parent(p)).stream().map(this::studentView).toList(); }
    @PostMapping("/students") public Map<String,Object> saveStudent(Principal p,@RequestBody StudentRequest r) {
        TutorStudentProfile f=new TutorStudentProfile();f.setId(r.id());f.setStudentDisplayName(r.name());f.setAgeBand(r.ageBand());f.setGrade(r.grade());
        f.setSubjects(r.subjects());f.setLearningMode(r.learningMode());f.setCity(r.city());f.setPinCode(r.pinCode());f.setGuardianRelationship(r.guardianRelationship());
        return studentView(students.save(parent(p),f,r.guardianConsent()));
    }
    @DeleteMapping("/students/{id}") public Map<String,Object> deleteStudent(Principal p,@PathVariable String id) { students.delete(parent(p),id);return Map.of("success",true); }
    @PostMapping("/enquiries") public Map<String,Object> enquire(Principal p,@RequestBody EnquiryRequest r) {
        TutorEngagement e=engagements.enquire(parent(p),r.tutorId(),r.studentId(),r.subject(),r.message());return engagementView(e);
    }
    @GetMapping("/enquiries") public List<Map<String,Object>> enquiries(Principal p) {
        UserAccount u=actor(p); List<TutorEngagement> rows=tutorProfiles.findByUserId(u.getId()).isPresent()?engagements.tutorList(u):engagements.parentList(u);
        return rows.stream().map(this::engagementView).toList();
    }
    @PostMapping("/enquiries/{id}/messages") public Map<String,Object> message(Principal p,@PathVariable String id,@RequestBody MessageRequest r) {return engagementView(engagements.message(actor(p),id,r.message()));}
    @PostMapping("/safety-reports") public Map<String,Object> report(Principal p,@RequestBody SafetyRequest r) {
        TutorSafetyReport x=safety.submit(actor(p),r.agreementId(),r.category(),r.description(),r.severity());return safetyView(x);
    }
    @GetMapping("/safety-reports") public List<Map<String,Object>> reports(Principal p) {return safety.mine(actor(p)).stream().map(this::safetyView).toList();}
    private Map<String,Object> engagementView(TutorEngagement e) {Map<String,Object> m=new LinkedHashMap<>();m.put("id",e.getId());m.put("studentName",e.getStudentDisplayName());m.put("subject",e.getSubject());m.put("message",e.getMessage());m.put("status",e.getStatus());m.put("agreementStatus",e.getAgreementStatus());m.put("demoStatus",e.getDemoStatus());m.put("updatedAt",e.getUpdatedAt());m.put("messages",e.getMessages().stream().map(x -> Map.of("role",x.getSenderRole(),"body",x.getBody(),"sentAt",x.getSentAt())).toList());return m;}
    private Map<String,Object> safetyView(TutorSafetyReport r) {Map<String,Object> m=new LinkedHashMap<>();m.put("id",r.getId());m.put("agreementId",r.getAgreementId());m.put("category",r.getCategory());m.put("description",r.getDescription());m.put("severity",r.getSeverity());m.put("status",r.getStatus());m.put("createdAt",r.getCreatedAt());return m;}
    public record StudentRequest(String id,String name,String ageBand,String grade,List<String> subjects,String learningMode,String city,String pinCode,String guardianRelationship,boolean guardianConsent){}
    public record EnquiryRequest(String tutorId,String studentId,String subject,String message){}
    public record MessageRequest(String message){}
    public record SafetyRequest(String agreementId,String category,String description,String severity){}
}
