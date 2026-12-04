package com.example.inventory_ms_api.model;


import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "items")
@EntityListeners(AuditingEntityListener.class)
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long id ;

    @Column(name = "ar_name" , nullable = false ,unique = true)
    private String arName;

    @Column(name = "en_name" , nullable = false ,unique = true)
    private String enName;

    @Column(name = "quantity" , nullable = false)
    private Long quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "category" , nullable = false)
    private Category category;

    @Column(name = "barcode" , unique = true)
    private String barcode;

    @OneToMany(mappedBy = "item" , fetch = FetchType.LAZY)
    private List<Transaction> transactions = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at" , nullable = false , updatable = false)
    private LocalDateTime createdAt;


    public Item() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getArName() {
        return arName;
    }

    public void setArName(String arName) {
        this.arName = arName;
    }

    public String getEnName() {
        return enName;
    }

    public void setEnName(String enName) {
        this.enName = enName;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
