package com.nebenprojekt.backend.benutzer;

import jakarta.persistence.*;

@Entity
@Table(name = "permission")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    protected Permission() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
