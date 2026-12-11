package com.cjuol.shortlink.stats;

import com.cjuol.shortlink.link.LinkService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class StatsService {

    private final LinkService linkService;
    private final ClickAggregateRepository clickAggregateRepository;

    public StatsService(LinkService linkService, ClickAggregateRepository clickAggregateRepository) {
        this.linkService = linkService;
        this.clickAggregateRepository = clickAggregateRepository;
    }

    @Transactional(readOnly = true)
    public ClickStats statsFor(String shortCode) {
        linkService.resolve(shortCode); // 404 if the link does not exist

        long total = clickAggregateRepository.totalClicks(shortCode);
        List<ClickStats.DailyCount> byDay = clickAggregateRepository.dailyClicks(shortCode).stream()
                .map(row -> new ClickStats.DailyCount(((LocalDate) row[0]).toString(), (long) row[1]))
                .toList();
        List<ClickStats.ReferrerCount> byReferrer = clickAggregateRepository.referrerClicks(shortCode).stream()
                .map(row -> new ClickStats.ReferrerCount((String) row[0], (long) row[1]))
                .toList();

        return new ClickStats(shortCode, total, byDay, byReferrer);
    }
}
