package com.example.topic.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// [GIỮ] Như entity Topic của bản modular (topic.internal.Topic).
@Entity
@Table(name = "topics")
public class Topic {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    protected Topic() {
    }

    public Topic(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
