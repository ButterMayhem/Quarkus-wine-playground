package com.example.backend.db;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class WineRunnerEntity extends PanacheEntityBase {
    @Id
    public String runnerName;
    @Column(unique = true, length = 4096)
    public String runnerPath;
}