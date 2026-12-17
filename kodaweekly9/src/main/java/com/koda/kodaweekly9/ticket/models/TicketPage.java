package com.koda.kodaweekly9.ticket.models;

import java.util.List;


public record TicketPage(List<Ticket> items, Long nextCursor) {
    public TicketPage{
        items = items == null ? List.of() : List.copyOf(items);
    }

    public boolean hasMore(){
        return nextCursor != null;
    }
}
