package com.gmatsika.forexservice.model;

import com.gmatsika.forexservice.enums.CurrencyPair;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "forex_rates",
        indexes = {
                @Index(name = "idx_forex_pair_created", columnList = "currency_pair, created_at"),
                @Index(name = "idx_forex_created", columnList = "created_at")
        })
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ForexRate extends BaseModel {

    @Enumerated(EnumType.STRING)
    @Column(name = "currency_pair", nullable = false)
    CurrencyPair currencyPair;

    @Column(name = "average_rate", nullable = false)
    BigDecimal averageRate;

    @Column(name = "customer_rate", nullable = false)
    BigDecimal customerRate;

    @Column(name = "sources_count", nullable = false)
    @Builder.Default
    Integer sourcesCount = 0;

}
