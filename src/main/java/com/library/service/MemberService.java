package com.library.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.model.Member;
import com.library.repository.MemberRepository;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Injection
    public MemberService(MemberRepository memberRepository,
                         PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ================= GET ALL MEMBERS =================
    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    // ================= GET MEMBER BY ID =================
    public Member getMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Member not found with id: " + id));
    }

    // ================= GET MEMBER BY USERNAME =================
    public Member getMemberByUsernameOrEmail(String value) {
        return memberRepository
                .findByUsernameOrEmail(value, value)
                .orElseThrow(() ->
                        new RuntimeException("User not found: " + value));
    }
    

    // ================= REGISTER MEMBER =================
    @Transactional
    public Member register(Member member) {

        if (member.getUsername() == null || member.getPassword() == null) {
            throw new RuntimeException("Username and password are required");
        }

        if (memberRepository.existsByUsername(member.getUsername())) {
            throw new RuntimeException(
                    "Username already taken: " + member.getUsername());
        }

        if (memberRepository.existsByEmail(member.getEmail())) {
            throw new RuntimeException(
                    "Email already registered: " + member.getEmail());
        }

        // Encrypt password
        member.setPassword(passwordEncoder.encode(member.getPassword()));

        // Default role
        member.setRole(Member.Role.MEMBER);

        return memberRepository.save(member);
    }

    // ================= UPDATE MEMBER =================
    @Transactional
    public Member updateMember(Long id, Member updatedMember) {

        Member existingMember = getMemberById(id);

        existingMember.setFirstName(updatedMember.getFirstName());
        existingMember.setLastName(updatedMember.getLastName());
        existingMember.setEmail(updatedMember.getEmail());
        existingMember.setPhone(updatedMember.getPhone());

        // Update password only if provided
        if (updatedMember.getPassword() != null &&
                !updatedMember.getPassword().isBlank()) {

            existingMember.setPassword(
                    passwordEncoder.encode(updatedMember.getPassword()));
        }

        return memberRepository.save(existingMember);
    }

    // ================= DELETE MEMBER =================
    @Transactional
    public void deleteMember(Long id) {

        if (!memberRepository.existsById(id)) {
            throw new RuntimeException("Member not found with id: " + id);
        }

        memberRepository.deleteById(id);
    }
}