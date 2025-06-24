package com.codehck.BooksWave.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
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
@Table(name = "Transaction")
@EntityListeners(AuditingEntityListener.class)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "memberID")
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BookNo")
    private Book book;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "Active";

    @Column(name = "FeeForDay", nullable = false, precision = 10, scale = 2)
    @DecimalMin("0.0")
    private BigDecimal feeForDay;

    @Column(name = "DueDateCount", nullable = false)
    @Min(0)
    private Integer dueDateCount;

    @Column(name = "TotalFee", precision = 10, scale = 2)
    private BigDecimal totalFee = BigDecimal.ZERO;

    @OneToMany(mappedBy = "transaction")
    private Set<Borrow> borrows;

    @OneToOne
    @JoinColumn(name = "ActiveBorrow")
    private Borrow ActiveBorrow;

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
    public Transaction(Member member, Book book, String status, BigDecimal feeForDay, Integer dueDateCount, BigDecimal totalFee) {
        this.member = member;
        this.book = book;
        this.status = status;
        this.feeForDay = feeForDay;
        this.dueDateCount = dueDateCount;
        this.totalFee = totalFee;
    }
public Transaction(){}
    public Set<Borrow> getBorrows() {
        return borrows;
    }

    public void setBorrows(Set<Borrow> borrows) {
        this.borrows = borrows;
    }

    public Borrow getActiveBorrow() {
        return ActiveBorrow;
    }

    public void setActiveBorrow(Borrow activeBorrow) {
        ActiveBorrow = activeBorrow;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getFeeForDay() {
        return feeForDay;
    }

    public void setFeeForDay(BigDecimal feeForDay) {
        this.feeForDay = feeForDay;
    }

    public Integer getDueDateCount() {
        return dueDateCount;
    }

    public void setDueDateCount(Integer dueDateCount) {
        this.dueDateCount = dueDateCount;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(BigDecimal totalFee) {
        this.totalFee = totalFee;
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

    @PreUpdate
    private void preventEndedTransactionUpdates(){
        if (this.status.equalsIgnoreCase("ended")) throw new IllegalStateException("Cannot Modify Ended Transaction");
    }
}