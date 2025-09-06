package com.example.backend.db;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Cacheable(value = false)
public class WineEnvironmentEntity extends PanacheEntityBase {
    @Column(length = 4096, unique = true)
    public String winePrefix;

    @Id
    @Column(unique = true)
    public String wineEnvironmentName;


    @ManyToOne
    @JoinColumn(name = "wine_runner_runner_name")
    public WineRunnerEntity wineRunnerEntity;

    @ElementCollection(fetch = FetchType.EAGER)
    @Column(length = 4096)
    public List<String> dllOverrides;

    @Column(columnDefinition = "json")
    public String additionalAttributes;

    public WineRunnerEntity getWineRunner() {
        return wineRunnerEntity;
    }

    public void setWineRunner(WineRunnerEntity wineRunnerEntity) {
        this.wineRunnerEntity = wineRunnerEntity;
    }
}
