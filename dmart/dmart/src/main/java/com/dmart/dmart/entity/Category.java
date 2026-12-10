package com.dmart.dmart.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "Categories", schema = "dbo")
public class Category {
    @Id
    @Column(name = "Id", length = 4, nullable = false)
    private String id;

    @Column(name = "Name", length = 50, nullable = false)
    private String name;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
