package com.pure.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "genero")
public class GenderModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, unique = true, length = 50)
    private String name;

    // Constructor vacio que JPA requiere
    public GenderModel() {
    }

    public GenderModel(String name) {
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
