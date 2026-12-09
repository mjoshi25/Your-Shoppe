package com.asmj.marketplace.tutor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TutorDiscoveryService {
    private final MongoTemplate mongo; private final TutorConnectSettingsService settings;
    public TutorDiscoveryService(MongoTemplate mongo,TutorConnectSettingsService settings){this.mongo=mongo;this.settings=settings;}
    public List<TutorProfile> search(String subject,String grade,String mode,String city,String pinCode){
        TutorConnectSettings cfg=settings.get(); if(!cfg.isEnabled()) return List.of();
        List<Criteria> criteria=new ArrayList<>(); criteria.add(Criteria.where("applicationStatus").is("APPROVED"));criteria.add(Criteria.where("registrationValidUntil").gt(Instant.now()));criteria.add(Criteria.where("identityVerificationStatus").is("VERIFIED"));
        if(cfg.isQualificationVerificationRequired()) criteria.add(Criteria.where("qualificationVerificationStatus").is("VERIFIED"));
        if(StringUtils.hasText(subject)) criteria.add(Criteria.where("subjects").in(subject.trim()));
        if(StringUtils.hasText(grade)) criteria.add(Criteria.where("grades").in(grade.trim()));
        if(StringUtils.hasText(mode) && !"BOTH".equals(mode.trim())) criteria.add(Criteria.where("teachingModes").in(mode.trim()));
        if(StringUtils.hasText(city)) criteria.add(Criteria.where("city").regex("^"+java.util.regex.Pattern.quote(city.trim())+"$","i"));
        if(StringUtils.hasText(pinCode)&&pinCode.matches("[0-9]{6}")) criteria.add(Criteria.where("pinCode").is(pinCode));
        Query q=new Query(new Criteria().andOperator(criteria.toArray(new Criteria[0]))).limit(100);
        return mongo.find(q,TutorProfile.class);
    }
}
