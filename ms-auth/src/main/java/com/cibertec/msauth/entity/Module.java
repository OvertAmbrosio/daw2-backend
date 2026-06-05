package com.cibertec.msauth.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tb_module")
@Data
public class Module {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50, unique = true)
    private String alias; // DASHBOARD, CLIENTES
}
