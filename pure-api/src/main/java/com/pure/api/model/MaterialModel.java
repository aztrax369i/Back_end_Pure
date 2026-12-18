package com.pure.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "materiales")
public class MaterialModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "composicion", length = 150)
    private String composition;

    // Constructor vacio que JPA requiere
    public MaterialModel() {
    }

    public MaterialModel(String name, String composition) {
        this.name = name;
        this.composition = composition;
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

    public String getComposition() {
        return composition;
    }

    public void setComposition(String composition) {
        this.composition = composition;
    }
}
