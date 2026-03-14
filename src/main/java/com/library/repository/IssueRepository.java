package com.library.repository;

import com.library.model.IssueRecord;
import com.library.model.IssueRecord.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<IssueRecord, Long> {

    List<IssueRecord> findByMemberId(Long memberId);

    List<IssueRecord> findByMemberIdAndStatus(Long memberId, IssueStatus status);

    List<IssueRecord> findByStatus(IssueStatus status);

    boolean existsByMemberIdAndBookIdAndStatus(Long memberId, Long bookId, IssueStatus status);

    @Query("SELECT ir FROM IssueRecord ir WHERE ir.status = 'ACTIVE' AND ir.dueDate < :today")
    List<IssueRecord> findOverdueRecords(@Param("today") LocalDate today);

    @Query("SELECT COUNT(ir) FROM IssueRecord ir WHERE ir.member.id = :memberId AND ir.status = 'ACTIVE'")
    long countActiveIssuesByMember(@Param("memberId") Long memberId);
}

