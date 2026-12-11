package com.cjuol.shortlink.stats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClickCountryRepository extends JpaRepository<ClickCountry, Long> {

    @Query("select c.country, sum(c.count) from ClickCountry c " +
            "where c.shortCode = :shortCode group by c.country order by sum(c.count) desc")
    List<Object[]> countryClicks(@Param("shortCode") String shortCode);

    void deleteByShortCode(String shortCode);
}
