package com.MEALONE.KIYUM.repository;

import com.MEALONE.KIYUM.model.Opportunity;
import com.MEALONE.KIYUM.model.OpportunityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface OpportunityRepository extends JpaRepository<Opportunity, Long> {
    List<Opportunity> findByStatusOrderByDeadlineAsc(OpportunityStatus status);
    List<Opportunity> findByStatusInOrderByDeadlineAsc(List<OpportunityStatus> statuses);
}
