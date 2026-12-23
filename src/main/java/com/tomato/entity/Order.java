package com.tomato.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String item;

    private String status;

    // Default constructor
    public Order() {
    }

    // Parameterized constructor
    public Order(String item, String status) {
        this.item = item;
        this.status = status;
    }

    // Getter for id
    public Long getId() {
        return id;
    }

    // Getter for item
    public String getItem() {
        return item;
    }

    // Setter for item
    public void setItem(String item) {
        this.item = item;
    }

    // Getter for status
    public String getStatus() {
        return status;
    }

    // Setter for status
    public void setStatus(String status) {
        this.status = status;
    }
}