package com.example.command.db;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Cacheable(value = false)
public class WineEnvironmentEntity extends PanacheEntityBase {
    @Column(length = 4096, unique = true)
    @Id
    public String winePrefix;

    @ElementCollection(fetch = FetchType.EAGER)
    public List<String> dllOverrides;
}
