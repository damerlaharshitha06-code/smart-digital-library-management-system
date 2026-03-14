package com.library.controller;

import com.library.model.IssueRecord;
import com.library.model.Member;
import com.library.service.IssueService;
import com.library.service.MemberService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueService issueService;
    private final MemberService memberService;

    public IssueController(IssueService issueService, MemberService memberService) {
        this.issueService = issueService;
        this.memberService = memberService;
    }

    // ================= ISSUE BOOK =================
    @PostMapping("/issue")
    public ResponseEntity<?> issueBook(Authentication auth,
                                       @RequestBody Map<String, Long> request) {
        try {

            Member member = memberService.getMemberByUsernameOrEmail(auth.getName());

            IssueRecord record = issueService.issueBook(member, request.get("bookId"));

            return ResponseEntity.ok(record);

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // ================= RETURN BOOK =================
    @PutMapping("/return/{issueId}")
    public ResponseEntity<?> returnBook(Authentication auth,
                                        @PathVariable Long issueId) {
        try {

            Member member = memberService.getMemberByUsernameOrEmail(auth.getName());

            IssueRecord record =
                    issueService.returnBook(issueId, member.getId());

            return ResponseEntity.ok(record);

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // ================= MEMBER ISSUE HISTORY =================
    @GetMapping("/my-history")
    public ResponseEntity<List<IssueRecord>> getMyHistory(Authentication auth) {

        Member member =
                memberService.getMemberByUsernameOrEmail(auth.getName());

        return ResponseEntity.ok(
                issueService.getIssuesByMember(member.getId()));
    }

    // ================= ACTIVE ISSUES =================
    @GetMapping("/active")
    public ResponseEntity<List<IssueRecord>> getActiveIssues(Authentication auth) {

        Member member =
                memberService.getMemberByUsernameOrEmail(auth.getName());

        return ResponseEntity.ok(
                issueService.getActiveIssuesByMember(member.getId()));
    }

    // ================= ADMIN VIEW ALL =================
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<IssueRecord>> getAllIssues() {

        return ResponseEntity.ok(issueService.getAllIssues());
    }
}