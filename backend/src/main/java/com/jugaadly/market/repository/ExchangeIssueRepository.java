package com.jugaadly.market.repository;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.jugaadly.market.entity.ExchangeIssue;
import com.jugaadly.market.enums.IssueStatus;

public interface ExchangeIssueRepository extends JpaRepository<ExchangeIssue, Long> {
    List<ExchangeIssue> findByReporterIdOrderByCreatedAtDesc(Long reporterId);
    List<ExchangeIssue> findByExchangeIdOrderByCreatedAtDesc(Long exchangeId);
    List<ExchangeIssue> findByStatusOrderByCreatedAtDesc(IssueStatus status);
    List<ExchangeIssue> findAllByOrderByCreatedAtDesc();
    boolean existsByExchangeIdAndReporterIdAndStatusIn(
            Long exchangeId, Long reporterId, Collection<IssueStatus> statuses);
    long countByStatusIn(Collection<IssueStatus> statuses);
    long countByStatus(IssueStatus status);
}
