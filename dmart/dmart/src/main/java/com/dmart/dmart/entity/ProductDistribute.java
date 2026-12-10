package com.dmart.dmart.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "Product_Distribute", schema = "dbo")
public class ProductDistribute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Manu_id", nullable = false)
    private Integer manufactureId;

    @Column(name = "Product_id", nullable = false)
    private Integer productId;

    @Column(name = "Product_image", length = 50, nullable = false)
    private String productImage;

    @Column(name = "Description", length = 50, nullable = false)
    private String description;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getManufactureId() { return manufactureId; }
    public void setManufactureId(Integer manufactureId) { this.manufactureId = manufactureId; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getProductImage() { return productImage; }
    public void setProductImage(String productImage) { this.productImage = productImage; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
