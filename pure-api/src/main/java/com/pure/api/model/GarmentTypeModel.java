package com.pure.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tipos_prendas")
public class GarmentTypeModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String name;

    // Constructor vacio que JPA requiere
    public GarmentTypeModel() {
    }

    public GarmentTypeModel(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
