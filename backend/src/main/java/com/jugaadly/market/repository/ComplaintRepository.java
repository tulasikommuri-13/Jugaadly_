package com.jugaadly.market.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.jugaadly.market.entity.Complaint;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
public interface ComplaintRepository extends JpaRepository<Complaint,Long> {
 List<Complaint> findByReporterIdOrderByCreatedAtDesc(Long id);
 List<Complaint> findAllByOrderByCreatedAtDesc();
 List<Complaint> findByStatusOrderByCreatedAtDesc(String status);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Complaint c where c.id=:id") Optional<Complaint> findByIdForUpdate(@Param("id") Long id);
}
