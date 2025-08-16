package com.gmatsika.forexservice.repository;


import com.gmatsika.forexservice.enums.CurrencyPair;
import com.gmatsika.forexservice.model.ForexRate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ForexRateRepository extends JpaRepository<ForexRate, Long> {

    @Query("""
            SELECT fr FROM ForexRate fr 
            WHERE fr.currencyPair = :currencyPair 
            ORDER BY fr.createdAt DESC 
            LIMIT 1
            """)
    ForexRate findLatestRateForPair(@Param("currencyPair") CurrencyPair currencyPair);

    @Query("""
            SELECT fr FROM ForexRate fr 
            WHERE fr.id IN (
                SELECT MAX(fr2.id) 
                FROM ForexRate fr2 
                GROUP BY fr2.currencyPair
            )
            ORDER BY fr.currencyPair, fr.createdAt DESC
            """)
    List<ForexRate> findLatestRatesForAllPairs();

    List<ForexRate> findByCurrencyPair(CurrencyPair currencyPair, Pageable pageable);

    List<ForexRate> findByCurrencyPairAndCreatedAtBetween(CurrencyPair currencyPair, LocalDateTime from, LocalDateTime to,
                                                          Pageable pageable);

    List<ForexRate> findByCurrencyPairAndCreatedAtAfter(CurrencyPair currencyPair, LocalDateTime from, Pageable pageable);

    List<ForexRate> findByCurrencyPairAndCreatedAtBefore(CurrencyPair currencyPair, LocalDateTime to, Pageable pageable);

    List<ForexRate> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);

    List<ForexRate> findByCreatedAtAfter(LocalDateTime from, Pageable pageable);

    List<ForexRate> findByCreatedAtBefore(LocalDateTime to, Pageable pageable);

    List<ForexRate> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime since);

    @Query("SELECT MAX(fr.createdAt) FROM ForexRate fr")
    Optional<LocalDateTime> findLatestTimestamp();

    @Query("""
            SELECT COUNT(fr) FROM ForexRate fr 
            WHERE fr.currencyPair = :currencyPair 
            AND fr.createdAt >= :since
            """)
    long countByCurrencyPairSince(@Param("currencyPair") CurrencyPair currencyPair, @Param("since") LocalDateTime since);

    @Query("""
            SELECT fr.currencyPair, COUNT(fr) 
            FROM ForexRate fr 
            WHERE fr.createdAt >= :since 
            GROUP BY fr.currencyPair
            """)
    List<Object[]> countByPairSince(@Param("since") LocalDateTime since);
}
