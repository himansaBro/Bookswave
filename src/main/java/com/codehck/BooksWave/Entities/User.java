package com.codehck.BooksWave.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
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
@Table(name = "User")
@EntityListeners(AuditingEntityListener.class)
public class User{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userLevelID")
    private UserLevel userLevel;

    @Column(name = "username", unique = true, nullable = false, length = 50)
    @NotBlank(message = "Username is required")
    private String username;

    @Column(name = "passwordHash", nullable = false, length = 255)
    @NotBlank(message = "Password hash is required")
    private String passwordHash;

    @Column(name = "nonce", length = 255)
    private String nonce;

    @Column(name = "BannedUntil")
    private LocalDateTime bannedUntil;

    @Column(name = "SuspendedAt")
    private LocalDateTime suspendedAt;

    @Column(name = "lastLogin")
    private LocalDateTime lastLogin;

    @Column(name = "PassHint", length = 255)
    private String passHint;

    @Column(name = "RecovoryEmail", length = 255)
    private String recoveryEmail;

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
    public User(Integer id, UserLevel userLevel, String username, String passwordHash, String nonce, String passHint, String recoveryEmail) {
        this.id = id;
        this.userLevel = userLevel;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nonce = nonce;
        this.passHint = passHint;
        this.recoveryEmail = recoveryEmail;
    }
public User(){}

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

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public UserLevel getUserLevel() {
        return userLevel;
    }

    public void setUserLevel(UserLevel userLevel) {
        this.userLevel = userLevel;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    public LocalDateTime getBannedUntil() {
        return bannedUntil;
    }

    public void setBannedUntil(LocalDateTime bannedUntil) {
        this.bannedUntil = bannedUntil;
    }

    public LocalDateTime getSuspendedAt() {
        return suspendedAt;
    }

    public void setSuspendedAt(LocalDateTime suspendedAt) {
        this.suspendedAt = suspendedAt;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public String getPassHint() {
        return passHint;
    }

    public void setPassHint(String passHint) {
        this.passHint = passHint;
    }

    public String getRecoveryEmail() {
        return recoveryEmail;
    }

    public void setRecoveryEmail(String recoveryEmail) {
        this.recoveryEmail = recoveryEmail;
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


}