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
@Table(name = "Book")
@EntityListeners(AuditingEntityListener.class)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "imagePath", columnDefinition = "VARCHAR(255) DEFAULT 'img/Book/default.png'")
    private String imagePath;

    @Column(name = "addedDay", nullable = false)
    private LocalDate addedDay;

    @Column(name = "catagory", length = 50)
    private String category;

    @Column(name = "title", nullable = false, length = 255)
    @NotBlank(message = "Title is required")
    private String title;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    @DecimalMin("0.0")
    private BigDecimal price;

    @Column(name = "pageCount",nullable = false)
    private Integer pageCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_ID")
    private Publisher publisher;

    @Column(name = "printYear")
    private Year printYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "importID")
    private Importer importer;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "Borrowable";

    @Column(name = "RemovedDate")
    private LocalDateTime removedDate;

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

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "Writes",
        joinColumns = @JoinColumn(name = "BookNo"),
        inverseJoinColumns = @JoinColumn(name = "WriterID")
    )
    private Set<Writer> writers = new HashSet<>();
//region getters and setters
    public Book(Integer id, String imagePath, LocalDate addedDay, String category, String title, BigDecimal price, Integer pageCount, Publisher publisher, Year printYear, Importer importer, String notes,Set<Writer> writers) {
        this.id = id;
        this.imagePath = imagePath;
        this.addedDay = addedDay;
        this.category = category;
        this.title = title;
        this.price = price;
        this.pageCount = pageCount;
        this.publisher = publisher;
        this.printYear = printYear;
        this.importer = importer;
        this.notes = notes;
        this.writers=writers;
    }
    public Book(String imagePath, LocalDate addedDay, String category, String title, BigDecimal price, Integer pageCount, Publisher publisher, Year printYear, Importer importer, String notes,Set<Writer> writers) {
        this.imagePath = imagePath;
        this.addedDay = addedDay;
        this.category = category;
        this.title = title;
        this.price = price;
        this.pageCount = pageCount;
        this.publisher = publisher;
        this.printYear = printYear;
        this.importer = importer;
        this.notes = notes;
        this.writers=writers;
    }
public Book(){}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public LocalDate getAddedDay() {
        return addedDay;
    }

    public void setAddedDay(LocalDate addedDay) {
        this.addedDay = addedDay;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public Publisher getPublisher() {
        return publisher;
    }

    public void setPublisher(Publisher publisher) {
        this.publisher = publisher;
    }

    public Year getPrintYear() {
        return printYear;
    }

    public void setPrintYear(Year printYear) {
        this.printYear = printYear;
    }

    public Importer getImporter() {
        return importer;
    }

    public void setImporter(Importer importer) {
        this.importer = importer;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getRemovedDate() {
        return removedDate;
    }

    public void setRemovedDate(LocalDateTime removedDate) {
        this.removedDate = removedDate;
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



    public Set<Writer> getWriters() {
        return writers;
    }

    public void setWriters(Set<Writer> writers) {
        this.writers = writers;
    }
//endregion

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