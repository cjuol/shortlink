package com.cjuol.shortlink.link;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LinkRepository extends JpaRepository<Link, Long> {

    Optional<Link> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    @Query("select l.shortCode, l.longUrl, l.createdAt, coalesce(sum(a.count), 0) " +
            "from Link l left join ClickAggregate a on a.shortCode = l.shortCode " +
            "where l.owner.id = :ownerId " +
            "group by l.shortCode, l.longUrl, l.createdAt order by l.createdAt desc")
    List<Object[]> listLinksByOwner(@Param("ownerId") Long ownerId);
}
