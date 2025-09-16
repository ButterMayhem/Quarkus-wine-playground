package com.example.backend.db;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
@Cacheable(value = false)
public class WineRunnerEntity extends PanacheEntityBase {
    @Id
    @Column(length = 4096, unique = true, nullable = false)
    public String runnerName;
    @Column(unique = true, length = 4096, nullable = false)
    public String runnerPath;
    @Column(unique = true, length = 4096, nullable = false)
    public String runnerExePath;
}