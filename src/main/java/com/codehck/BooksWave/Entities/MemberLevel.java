package com.codehck.BooksWave.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "MemberLevel")
@EntityListeners(AuditingEntityListener.class)
public class MemberLevel{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false, length = 50)
    @NotBlank(message = "Name is required")
    private String name;

    @Column(name = "MaxBooks", nullable = false)
    @Min(value = 0, message = "Max books cannot be negative")
    private Integer maxBooks;

    @Column(nullable = false)
    @Min(value = 0,message = "Due Dates Can't be negative")
    private Integer dueDateCount=0;
    @Column(name = "BorrowReadOnly", nullable = false)
    private Boolean borrowReadOnly = false;

    @Column(name = "FeeForDay", nullable = false, precision = 10, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Fee must be non-negative")
    private BigDecimal feeForDay;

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
    @Column(nullable = false)
    private boolean deleted = false;

    @JsonIgnore
    @OneToMany(mappedBy = "memberLevel")
    private List<Member> members;

    public MemberLevel(Integer id, String name, Integer maxBooks, Integer dueDateCount, Boolean borrowReadOnly, BigDecimal feeForDay) {
        this.id = id;
        this.name = name;
        this.maxBooks = maxBooks;
        this.dueDateCount = dueDateCount;
        this.borrowReadOnly = borrowReadOnly;
        this.feeForDay = feeForDay;
    }
public MemberLevel(){}
    public Integer getDueDateCount() {
        return dueDateCount;
    }

    public void setDueDateCount(Integer dueDateCount) {
        this.dueDateCount = dueDateCount;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public List<Member> getMembers() {
        return members;
    }

    public void setMembers(List<Member> members) {
        this.members = members;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getMaxBooks() {
        return maxBooks;
    }

    public void setMaxBooks(Integer maxBooks) {
        this.maxBooks = maxBooks;
    }

    public Boolean getBorrowReadOnly() {
        return borrowReadOnly;
    }

    public void setBorrowReadOnly(Boolean borrowReadOnly) {
        this.borrowReadOnly = borrowReadOnly;
    }

    public BigDecimal getFeeForDay() {
        return feeForDay;
    }

    public void setFeeForDay(BigDecimal feeForDay) {
        this.feeForDay = feeForDay;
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