package com.koda.kodaweekly9.supportteam.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaweekly9.common.aspect.TrackExecutionTime;
import com.koda.kodaweekly9.supportteam.dto.SupportTeamRequest;
import com.koda.kodaweekly9.supportteam.dto.SupportTeamResponse;
import com.koda.kodaweekly9.supportteam.exception.SupportTeamNotFoundCodeException;
import com.koda.kodaweekly9.supportteam.models.SupportTeam;
import com.koda.kodaweekly9.supportteam.repository.SupportTeamRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupportTeamService {
    private final SupportTeamRepository repository;

    @TrackExecutionTime
    @Transactional(readOnly = true)
    List<SupportTeamResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(SupportTeamResponse::from)
                .toList();
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public SupportTeamResponse findByCode(String code) {
        SupportTeam getId = repository.findByCode(code)
                .orElseThrow(() -> new SupportTeamNotFoundCodeException(code));

        return SupportTeamResponse.from(getId);
    }

    @TrackExecutionTime
    @Transactional
    public SupportTeamResponse create(SupportTeamRequest request){
        var duplicate = repository.
    }
}
