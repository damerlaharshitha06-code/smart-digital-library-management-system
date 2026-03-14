package com.library.service;

import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.IssueRecord.IssueStatus;
import com.library.model.Member;
import com.library.repository.IssueRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class IssueService {

    private static final int LOAN_PERIOD_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0;
    private static final int MAX_BOOKS_PER_MEMBER = 3;

    private IssueRepository issueRepository;
    private BookService bookService;

    // Constructor Injection (instead of Lombok)
    public IssueService(IssueRepository issueRepository, BookService bookService) {
        this.issueRepository = issueRepository;
        this.bookService = bookService;
    }

    public List<IssueRecord> getAllIssues() {
        return issueRepository.findAll();
    }

    public List<IssueRecord> getIssuesByMember(Long memberId) {
        return issueRepository.findByMemberId(memberId);
    }

    public List<IssueRecord> getActiveIssuesByMember(Long memberId) {
        return issueRepository.findByMemberIdAndStatus(memberId, IssueStatus.ACTIVE);
    }

    @Transactional
    public IssueRecord issueBook(Member member, Long bookId) {

        long activeCount = issueRepository.countActiveIssuesByMember(member.getId());

        if (activeCount >= MAX_BOOKS_PER_MEMBER) {
            throw new RuntimeException(
                    "Maximum borrow limit (" + MAX_BOOKS_PER_MEMBER + " books) reached.");
        }

        boolean alreadyBorrowed =
                issueRepository.existsByMemberIdAndBookIdAndStatus(
                        member.getId(), bookId, IssueStatus.ACTIVE);

        if (alreadyBorrowed) {
            throw new RuntimeException("You have already borrowed this book.");
        }

        Book book = bookService.getBookById(bookId);

        // decrease available copies
        bookService.decrementAvailableCopies(bookId);

        IssueRecord record = new IssueRecord();
        record.setMember(member);
        record.setBook(book);
        record.setIssueDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(LOAN_PERIOD_DAYS));
        record.setStatus(IssueStatus.ACTIVE);
        record.setFine(0.0);

        return issueRepository.save(record);
    }

    @Transactional
    public IssueRecord returnBook(Long issueId, Long memberId) {

        IssueRecord record = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue record not found"));

        if (!record.getMember().getId().equals(memberId)) {
            throw new RuntimeException("Unauthorized: This is not your issue record");
        }

        if (record.getStatus() == IssueStatus.RETURNED) {
            throw new RuntimeException("This book has already been returned");
        }

        LocalDate today = LocalDate.now();

        record.setReturnDate(today);
        record.setStatus(IssueStatus.RETURNED);

        if (today.isAfter(record.getDueDate())) {

            long overdueDays =
                    ChronoUnit.DAYS.between(record.getDueDate(), today);

            record.setFine(overdueDays * FINE_PER_DAY);
        }

        // increase available copies
        bookService.incrementAvailableCopies(record.getBook().getId());

        return issueRepository.save(record);
    }

    // Runs every day at midnight
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void updateOverdueRecords() {

        List<IssueRecord> overdueRecords =
                issueRepository.findOverdueRecords(LocalDate.now());

        for (IssueRecord record : overdueRecords) {

            record.setStatus(IssueStatus.OVERDUE);

            long overdueDays =
                    ChronoUnit.DAYS.between(record.getDueDate(), LocalDate.now());

            record.setFine(overdueDays * FINE_PER_DAY);
        }

        issueRepository.saveAll(overdueRecords);
    }
}