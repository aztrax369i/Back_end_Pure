package com.pure.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sizes")
public class SizeModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, unique = true, length = 20)
    private String name;

    // Constructor vacio que JPA requiere
    public SizeModel() {
    }

    public SizeModel(String name) {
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
