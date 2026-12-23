package com.dmart.dmart.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "Comments", schema = "dbo")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Username", length = 50, nullable = false)
    private String username;

    @Column(name = "Contents", length = 500)
    private String contents;

    @Column(name = "\"Date\"")
    private LocalDateTime date;

    @Column(name = "ProductId")
    private Integer productId;

    @Column(name = "Rating", nullable = false)
    private Integer rating = 5;

    @Column(name = "Status", nullable = false)
    private Boolean status = true;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getContents() { return contents; }
    public void setContents(String contents) { this.contents = contents; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public Boolean getStatus() { return status; }
    public void setStatus(Boolean status) { this.status = status; }
}