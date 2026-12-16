package com.tutorhub.tutor.subject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    protected Subject() {
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}