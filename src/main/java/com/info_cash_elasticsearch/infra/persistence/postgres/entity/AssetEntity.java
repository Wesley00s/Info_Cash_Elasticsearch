package com.info_cash_elasticsearch.infra.persistence.postgres.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "assets")
public class AssetEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ticker;
    private String companyName;

}
