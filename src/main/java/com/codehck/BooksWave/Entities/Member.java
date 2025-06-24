package com.codehck.BooksWave.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Member")
@EntityListeners(AuditingEntityListener.class)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "imageURL", columnDefinition = "VARCHAR(255) DEFAULT 'members/default.png'")
    private String imageUrl;

    @Column(name = "isTeacher", nullable = false)
    private Boolean isTeacher = false;

    @Column(name = "SchoolID", length = 20)
    private String schoolId;

    @Column(name = "name", length = 255)
    private String name;

    @Column(name = "Address", length = 255)
    private String address;

    @Column(name = "MobileNo", length = 20)
    private String mobileNo;

    @Column(name = "SecretaryName", length = 255)
    private String secretaryName;

    @Column(name = "leaved_in")
    private LocalDate leavedIn;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_level_id")
    private MemberLevel memberLevel;
    @Column(name = "CreatedAt", updatable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    @Column(name = "UpdatedAt")
    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Column(name = "CreatedBy")
    @CreatedBy
    private Integer createdByID;

    @Column(name = "UpdatedBy")
    @LastModifiedBy
    private Integer updatedByID;
    public Member(Integer id, String imageUrl, Boolean isTeacher, String schoolId, String name, String address, String mobileNo, String secretaryName, MemberLevel memberLevel) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.isTeacher = isTeacher;
        this.schoolId = schoolId;
        this.name = name;
        this.address = address;
        this.mobileNo = mobileNo;
        this.secretaryName = secretaryName;
        this.memberLevel = memberLevel;
    }
public Member(){}

    public MemberLevel getMemberLevel() {
        return memberLevel;
    }

    public void setMemberLevel(MemberLevel memberLevel) {
        this.memberLevel = memberLevel;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Boolean getTeacher() {
        return isTeacher;
    }

    public void setTeacher(Boolean teacher) {
        isTeacher = teacher;
    }

    public String getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(String schoolId) {
        this.schoolId = schoolId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getSecretaryName() {
        return secretaryName;
    }

    public void setSecretaryName(String secretaryName) {
        this.secretaryName = secretaryName;
    }

    public LocalDate getLeavedIn() {
        return leavedIn;
    }

    public void setLeavedIn(LocalDate leavedIn) {
        this.leavedIn = leavedIn;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getCreatedByID() {
        return createdByID;
    }

    public void setCreatedByID(Integer createdByID) {
        this.createdByID = createdByID;
    }

    public Integer getUpdatedByID() {
        return updatedByID;
    }

    public void setUpdatedByID(Integer updatedByID) {
        this.updatedByID = updatedByID;
    }
}