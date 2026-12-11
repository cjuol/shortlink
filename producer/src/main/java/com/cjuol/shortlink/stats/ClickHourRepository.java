package com.cjuol.shortlink.stats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClickHourRepository extends JpaRepository<ClickHour, Long> {

    @Query("select h.hour, sum(h.count) from ClickHour h " +
            "where h.shortCode = :shortCode group by h.hour order by h.hour")
    List<Object[]> hourlyClicks(@Param("shortCode") String shortCode);

    void deleteByShortCode(String shortCode);
}
