package com.cjuol.shortlink.stats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClickAggregateRepository extends JpaRepository<ClickAggregate, Long> {

    @Query("select coalesce(sum(a.count), 0) from ClickAggregate a where a.shortCode = :shortCode")
    long totalClicks(@Param("shortCode") String shortCode);

    @Query("select a.day, sum(a.count) from ClickAggregate a " +
            "where a.shortCode = :shortCode group by a.day order by a.day")
    List<Object[]> dailyClicks(@Param("shortCode") String shortCode);

    @Query("select a.referrer, sum(a.count) from ClickAggregate a " +
            "where a.shortCode = :shortCode group by a.referrer order by sum(a.count) desc")
    List<Object[]> referrerClicks(@Param("shortCode") String shortCode);

    void deleteByShortCode(String shortCode);
}
