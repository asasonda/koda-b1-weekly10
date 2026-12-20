package com.koda.kodaweekly9.ticket.service;

import java.util.Optional;
import java.util.Locale.Category;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.auth.repository.AppUserRepository;
import com.koda.kodaweekly9.category.repository.CategoryRepository;
import com.koda.kodaweekly9.common.aspect.TrackExecutionTime;
import com.koda.kodaweekly9.supportteammember.repository.SupportTeamMemberRepository;
import com.koda.kodaweekly9.ticket.config.TicketProperties;
import com.koda.kodaweekly9.ticket.dto.TicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketResponse;
import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;
import com.koda.kodaweekly9.ticket.exception.NotFoundTicketException;
import com.koda.kodaweekly9.ticket.models.Ticket;
import com.koda.kodaweekly9.ticket.repository.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository repository;
    private final TicketProperties properties;
    private final AppUserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SupportTeamMemberRepository memberRepository;

    public TicketResponse findByIdViaSelfInvocation(long id){
        return this.findById(id);
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public TicketResponse findById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Invaid ID" + id);
        }
        Ticket ticket = repository.findById(id).orElseThrow(() -> new NotFoundTicketException(id));

        return TicketResponse.from(ticket);
    }

    @TrackExecutionTime
    @Transactional
    public TicketResponse create(TicketRequest request, Long userId){
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundTicketException(userId));

        if(!Boolean.TRUE.equals()){
            
        }
        
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundTicketException(request.categoryId()));
    }   


}
