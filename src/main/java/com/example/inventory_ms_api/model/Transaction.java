package com.example.inventory_ms_api.model;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions",
        uniqueConstraints = {
        @UniqueConstraint(
                name = "un_item_batch",
                columnNames = {"item_id" , "batch_id"}
        )
}
)
@EntityListeners(AuditingEntityListener.class)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id" , nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id" , nullable = false)
    private Batch batch;

    @Column(name = "transaction_quantity" , nullable = false)
    private Long quantity;

    @Column(name = "quantity_before" , nullable = false)
    private Long quantityBefore;

    @Column(name = "quantity_after" , nullable = false)
    private Long quantityAfter;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type" , nullable = false)
    private Type type;

    @CreatedDate
    @Column(name = "created_at" , nullable = false , updatable = false)
    private LocalDateTime createdAt;


    public Transaction() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public Batch getBatch() {
        return batch;
    }

    public void setBatch(Batch batch) {
        this.batch = batch;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public Long getQuantityBefore() {
        return quantityBefore;
    }

    public void setQuantityBefore(Long quantityBefore) {
        this.quantityBefore = quantityBefore;
    }

    public Long getQuantityAfter() {
        return quantityAfter;
    }

    public void setQuantityAfter(Long quantityAfter) {
        this.quantityAfter = quantityAfter;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

