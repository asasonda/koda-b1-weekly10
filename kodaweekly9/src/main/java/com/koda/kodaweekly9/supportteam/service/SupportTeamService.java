package com.koda.kodaweekly9.supportteam.service;

import java.security.SecureRandom;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaweekly9.common.aspect.TrackExecutionTime;
import com.koda.kodaweekly9.supportteam.dto.SupportTeamRequest;
import com.koda.kodaweekly9.supportteam.dto.SupportTeamResponse;
import com.koda.kodaweekly9.supportteam.dto.UpdateSupportTeamRequest;
import com.koda.kodaweekly9.supportteam.exception.SupportTeamNotFoundCodeException;
import com.koda.kodaweekly9.supportteam.exception.SupportTeamNotFoundIdException;
import com.koda.kodaweekly9.supportteam.models.SupportTeam;
import com.koda.kodaweekly9.supportteam.repository.SupportTeamRepository;
import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupportTeamService {
    private final SupportTeamRepository repository;

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public List<SupportTeamResponse> getAll() {
        return repository.findAllByOrderByIdAsc()
                .stream()
                .map(SupportTeamResponse::from)
                .toList();
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public SupportTeamResponse findByCode(String code) {
        SupportTeam getCode = repository.findByCode(code)
                .orElseThrow(() -> new SupportTeamNotFoundCodeException(code));

        return SupportTeamResponse.from(getCode);
    }

    @TrackExecutionTime
    @Transactional
    public SupportTeamResponse create(SupportTeamRequest request){
        String code;
        do{
            code = generateCode();
        }while(repository.existsByCode(code));

        SupportTeam supportTeam = new SupportTeam(
            code, 
            request.name(), 
            request.description()
        );

        SupportTeam save = repository.save(supportTeam);
        return SupportTeamResponse.from(save);
    }

    @TrackExecutionTime
    @Transactional
    public SupportTeamResponse update(long id, UpdateSupportTeamRequest request){
        SupportTeam supportTeam = repository.findById(id).orElseThrow(
            () -> new SupportTeamNotFoundIdException(id));
        
        supportTeam.updated(
            request.name(), 
            request.description(), 
            request.isActive());

        return SupportTeamResponse.from(supportTeam);
    }

    @TrackExecutionTime
    @Transactional
    public void delete(long id){
        if(id <= 0){
            throw new InvalidRequestException("ID harus positive");
        }

        SupportTeam supportTeam = repository.findById(id)
            .orElseThrow(() -> new SupportTeamNotFoundIdException(id));
        
        repository.delete(supportTeam);
    }

    private String generateCode(){
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();

        StringBuilder code = new StringBuilder("SUP-");
        for(int i = 0; i < 5; i++){
            int index = random.nextInt(characters.length());
            code.append(characters.charAt(index));
        }
        return code.toString();
    }
}

