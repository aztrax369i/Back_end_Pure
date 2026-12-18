package com.pure.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "colores")
public class ColorModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, unique = true, length = 50)
    private String name;

    // Formato #RRGGBB
    @Column(name = "codigo_hex", length = 7)
    private String hexCode;

    // Constructor vacio que JPA requiere
    public ColorModel() {
    }

    public ColorModel(String name, String hexCode) {
        this.name = name;
        this.hexCode = hexCode;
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

    public String getHexCode() {
        return hexCode;
    }

    public void setHexCode(String hexCode) {
        this.hexCode = hexCode;
    }
}
