package com.codehck.BooksWave.Entities;

import com.codehck.BooksWave.DTO.BeanHolder;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.*;
import java.util.List;

@Entity
@Table(name = "Importer")
@EntityListeners(AuditingEntityListener.class)
public class Importer{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false, length = 255)
    @NotBlank(message = "Name is required")
    private String name;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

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
    private boolean deleted=false;

    @JsonIgnore
    @OneToMany(mappedBy = "importer")
    List<Book> books;

    public List<Book> getBooks() {
        return books;
    }

    public Importer(Integer id,String name, String notes,boolean deleted) {
        this.id = id;
        this.name = name;
        this.notes = notes;
        this.deleted = deleted;
    }

    public Importer(Integer id, String name, String notes, LocalDateTime createdAt, LocalDateTime updatedAt, Integer createdBy, Integer updatedBy, boolean deleted) {
        this.id = id;
        this.name = name;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdByID = createdBy;
        this.updatedByID = updatedBy;
        this.deleted = deleted;
    }

    public Importer() {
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

    public Importer(Integer id) {
        Importer importer = BeanHolder.instance().importerRepository.findById(id).orElse(new Importer());
        this.setId(importer.getId());
        this.setName(importer.getName());
        this.setNotes(importer.getNotes());
        this.setCreatedAt(importer.getCreatedAt());
        this.setUpdatedAt(importer.getUpdatedAt());
        this.setCreatedByID(importer.getCreatedByID());
        this.setUpdatedByID(importer.getUpdatedByID());
        this.setDeleted(importer.isDeleted());
    }

    public void setBooks(List<Book> books) {
        this.books = books;
    }

    public boolean isDeleted() {
        return deleted;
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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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