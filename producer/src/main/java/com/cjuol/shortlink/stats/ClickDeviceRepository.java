package com.cjuol.shortlink.stats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClickDeviceRepository extends JpaRepository<ClickDevice, Long> {

    @Query("select d.device, sum(d.count) from ClickDevice d " +
            "where d.shortCode = :shortCode group by d.device order by sum(d.count) desc")
    List<Object[]> deviceClicks(@Param("shortCode") String shortCode);

    @Query("select d.browser, sum(d.count) from ClickDevice d " +
            "where d.shortCode = :shortCode group by d.browser order by sum(d.count) desc")
    List<Object[]> browserClicks(@Param("shortCode") String shortCode);

    void deleteByShortCode(String shortCode);
}
