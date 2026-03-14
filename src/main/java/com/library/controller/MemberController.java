package com.library.controller;

import com.library.model.Member;
import com.library.service.MemberService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    // ================= GET PROFILE =================
    @GetMapping("/profile")
    public ResponseEntity<Member> getProfile(Authentication auth) {

        Member member =
                memberService.getMemberByUsernameOrEmail(auth.getName());

        return ResponseEntity.ok(member);
    }

    // ================= UPDATE PROFILE =================
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(Authentication auth,
                                           @RequestBody Member updated) {
        try {

            Member member =
                    memberService.getMemberByUsernameOrEmail(auth.getName());

            Member updatedMember =
                    memberService.updateMember(member.getId(), updated);

            return ResponseEntity.ok(updatedMember);

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // ================= ADMIN - GET ALL MEMBERS =================
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Member>> getAllMembers() {

        return ResponseEntity.ok(memberService.getAllMembers());
    }

    // ================= ADMIN - GET MEMBER BY ID =================
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Member> getMemberById(@PathVariable Long id) {

        return ResponseEntity.ok(memberService.getMemberById(id));
    }

    // ================= ADMIN - DELETE MEMBER =================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteMember(@PathVariable Long id) {

        memberService.deleteMember(id);

        return ResponseEntity.ok(
                Map.of("message", "Member deleted successfully.")
        );
    }
}