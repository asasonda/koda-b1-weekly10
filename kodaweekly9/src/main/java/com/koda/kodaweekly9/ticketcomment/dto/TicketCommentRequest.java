package com.koda.kodaweekly9.ticketcomment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TicketCommentRequest(
    @NotBlank(message = "Komentar tidak boleh kosong")
    @Size(max = 5000, message = "Komentar maksimal 5000 karakter")
    String content,
    
    boolean isInternal
) {}
