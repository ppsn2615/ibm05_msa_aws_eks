package com.example.msa.member.service;

import com.example.msa.member.domain.Member;
import com.example.msa.member.dto.LoginDTO;
import com.example.msa.member.dto.MemberSaveReqDTO;
import com.example.msa.member.repository.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 회원가입시점 - save() 호출시
    public Long save(MemberSaveReqDTO memberSaveReqDTO) {
        Optional<Member> optionalMember = memberRepository.findByEmail(memberSaveReqDTO.getEmail());
        if (optionalMember.isPresent()) {
            throw new IllegalStateException("기존에 존재하는 회원입니다.");
        }
        // encode (암호화전 비밀번호) => 암호화
        String password = passwordEncoder.encode(memberSaveReqDTO.getPassword());
        Member member = memberRepository.save(memberSaveReqDTO.toEntity(password));
        return member.getId();
    }

    // 로그인
    public Member login(LoginDTO dto) {
        boolean check = true;
        // email 존재여부
        Optional<Member> optionalMember = memberRepository.findByEmail(dto.getEmail());
        if (!optionalMember.isPresent()) {
            check = false;
        }
        // password 일치 여부
        if (!passwordEncoder.matches(dto.getPassword(), optionalMember.get().getPassword())) {
            check = false;
        }
        if (!check) {
            throw new IllegalStateException("email 또는 비밀번호가 일치하지 않습니다." + dto);
        }
        return optionalMember.get();
    }
}
