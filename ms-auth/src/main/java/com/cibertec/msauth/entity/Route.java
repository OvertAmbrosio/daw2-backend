package com.cibertec.msauth.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tb_routes")
@Data
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String alias;

    @Column(nullable = false, length = 255)
    private String route; // Ej: "/customer"

    @Column(nullable = false, length = 10)
    private String method; // Ej: "GET", "POST"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_modules", nullable = false)
    private Module module;
}
