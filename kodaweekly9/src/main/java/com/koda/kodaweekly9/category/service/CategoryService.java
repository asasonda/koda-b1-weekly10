package com.koda.kodaweekly9.category.service;

import java.security.SecureRandom;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaweekly9.category.dto.CategoryRequest;
import com.koda.kodaweekly9.category.dto.CategoryResponse;
import com.koda.kodaweekly9.category.dto.UpdateCategoryRequest;
import com.koda.kodaweekly9.category.exception.CategoryIdNotFoundException;
import com.koda.kodaweekly9.category.models.Category;
import com.koda.kodaweekly9.category.repository.CategoryRepository;
import com.koda.kodaweekly9.common.aspect.TrackExecutionTime;
import com.koda.kodaweekly9.supportteam.exception.SupportInactiveException;
import com.koda.kodaweekly9.supportteam.exception.SupportTeamNotFoundIdException;
import com.koda.kodaweekly9.supportteam.models.SupportTeam;
import com.koda.kodaweekly9.supportteam.repository.SupportTeamRepository;
import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository repository;
    private final SupportTeamRepository supportTeamRepository;

    // public void findByIdViaSelfInvocation(long id){
    //     this.findById(id);
    // }
    
    @TrackExecutionTime
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return repository.findAllByOrderByIdAsc()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }
    
    @TrackExecutionTime
    @Transactional(readOnly = true)
    public CategoryResponse findById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Category ID harus positive");
        }
        Category category = repository.findById(id).orElseThrow(() -> new CategoryIdNotFoundException(id));
        return CategoryResponse.from(category);
    }

    @TrackExecutionTime
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Category request is required");
        }

        SupportTeam supportTeam = findActiveSupportTeam(request.supportTeamId());

        String code;
        do{
            code = generateCode();
        }while(repository.existsByCode(code));

        Category category = new Category(
            supportTeam, 
            code,
            request.name(), 
            request.description()
        );

        Category save = repository.save(category);
        return CategoryResponse.from(save);
    }

    @TrackExecutionTime
    @Transactional
    public void delete(long id){
        if(id <= 0){
            throw new InvalidRequestException("Id harus positive");
        }
        Category category = repository.findById(id)
                .orElseThrow(() -> new CategoryIdNotFoundException(id));
        
        repository.delete(category);
    }

    @TrackExecutionTime
    @Transactional
    public CategoryResponse update(long id, UpdateCategoryRequest request){
        if(id <= 0){
            throw new InvalidRequestException("Id harus positive");
        }
        SupportTeam supportTeam = findActiveSupportTeam(request.supportTeamId());

        Category category = repository.findById(id)
            .orElseThrow(() -> new CategoryIdNotFoundException(id));

        category.updated(
            supportTeam, 
            request.name(), 
            request.description(), 
            request.isActive()
        );
        return CategoryResponse.from(category);
    }

    private String generateCode(){
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();

        StringBuilder code = new StringBuilder("CT-");
        for(int i = 0; i < 5; i++){
            int index = random.nextInt(characters.length());
            code.append(characters.charAt(index));
        }
        return code.toString();
    }

    private SupportTeam findActiveSupportTeam(long supportTeamId){
        SupportTeam supportTeam = supportTeamRepository.findById(supportTeamId)
                .orElseThrow(() -> new SupportTeamNotFoundIdException(supportTeamId));
        
        if(!Boolean.TRUE.equals(supportTeam.getIsActive())){
            throw new SupportInactiveException("Tidak dapat menambahkan support team non active");
        }
        return supportTeam;
    }
}
