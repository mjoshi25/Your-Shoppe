package com.asmj.marketplace.rental;

import java.time.Instant;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Driver identity and compliance profile; authentication remains in the shared users collection. */
@Document(collection = "rental_driver_profiles")
public class RentalDriverProfile {
    @Id private String id;
    @Indexed(unique = true) private String userId;
    @Indexed private String ownerUserId;
    private String fullName;
    private String mobile;
    private String licenceNumber;
    private LocalDate licenceValidUntil;
    private String licenceDocumentUrl;
    private String status = "PENDING";
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
    public String getOwnerUserId(){return ownerUserId;} public void setOwnerUserId(String v){ownerUserId=v;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getMobile(){return mobile;} public void setMobile(String v){mobile=v;}
    public String getLicenceNumber(){return licenceNumber;} public void setLicenceNumber(String v){licenceNumber=v;}
    public LocalDate getLicenceValidUntil(){return licenceValidUntil;} public void setLicenceValidUntil(LocalDate v){licenceValidUntil=v;}
    public String getLicenceDocumentUrl(){return licenceDocumentUrl;} public void setLicenceDocumentUrl(String v){licenceDocumentUrl=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
