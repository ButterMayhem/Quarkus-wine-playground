package com.example.command.db;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
@Cacheable(value = false)
public class WineEnvironmentEntity extends PanacheEntityBase {
    @Column(length = 4096, unique = true)
    @Id
    public String winePrefix;
}
