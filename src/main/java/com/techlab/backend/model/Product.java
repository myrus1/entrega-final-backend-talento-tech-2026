package com.techlab.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Producto persistido en la base de datos.
 * Mantiene los mismos atributos y el mismo formato que el proyecto original,
 * sumando descripción e imagen para el catálogo del e-commerce.
 */
@Entity
@Table(name = "products")
public class Product {

    // El id lo genera la base de datos al insertar el producto
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double price;
    private int stock;
    private String category;

    @Column(length = 1000)
    private String description;

    @Column(length = 500)
    private String imageUrl;

    // Constructor vacío requerido por JPA
    public Product() {
    }

    public Product(String name, double price, int stock, String category) {
        this(name, price, stock, category, null, null);
    }

    public Product(String name, double price, int stock, String category, String description, String imageUrl) {
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    @Override
    public String toString() {
        return "Id: " + id +
               " | Nombre: " + name +
               " | Precio: $" + price +
               " | Stock: " + stock +
               " | Categoría: " + category;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
