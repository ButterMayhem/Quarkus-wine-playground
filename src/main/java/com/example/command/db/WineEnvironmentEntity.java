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

    @Column(length = 4096, unique = true)
    public String wineEnvironmentName;

    @ElementCollection(fetch = FetchType.EAGER)
    @Column(length = 4096)
    public List<String> dllOverrides;

    @Column(columnDefinition = "json")
    public String additionalAttributes;
}
