// package com.koda.kodaweekly9.ticket.repository;

// import java.time.OffsetDateTime;
// import java.time.ZoneOffset;
// import java.util.List;
// import java.util.Map;
// import java.util.Objects;
// import java.util.Optional;
// import java.util.concurrent.ConcurrentNavigableMap;
// import java.util.concurrent.ConcurrentSkipListMap;
// import java.util.concurrent.atomic.AtomicLong;

// import org.springframework.stereotype.Repository;

// import com.koda.kodaweekly9.Exception.DuplicateException;
// import com.koda.kodaweekly9.Exception.InvalidRequestException;
// import com.koda.kodaweekly9.ticket.models.Ticket;
// import com.koda.kodaweekly9.ticket.models.TicketPriority;
// import com.koda.kodaweekly9.ticket.models.TicketStatus;

// import jakarta.annotation.PostConstruct;
// import jakarta.annotation.PreDestroy;
// import lombok.extern.slf4j.Slf4j;

// @Repository 
// @Slf4j
// public class InMemoryTicketRepository implements TicketRepository {
//     // private final Logger log = LoggerFactory.getLogger(InMemoryTicketRepository.class);
    
//     private final ConcurrentNavigableMap<Long, Ticket> tickets = new ConcurrentSkipListMap<>(
//         Map.of(
//             1L, new Ticket(
//                 1, 
//                 "TKT-2026-0001", 
//                 "Aplikasi sering Error saat upload gambar", 
//                 "Pada saat upload gambar > 2mb, aplikasi sering close otomatis", 
//                 "Budi Santoso", 
//                 "Bug", 
//                 TicketPriority.HIGH, 
//                 TicketStatus.OPEN,
//                 OffsetDateTime.of(2026,12,7, 22, 15,0,0, ZoneOffset.ofHours(7))
//             )
//         )
//     );
    
//     private final AtomicLong lastId = new AtomicLong(tickets.lastKey());

//     @PostConstruct
//     void initSeedData(){
//         log.info("Ticketing di repository di initialization", tickets.size());
//     }

//     @PreDestroy
//     public void shutDown(){
//         log.info("Ticket di berhentikan");
//     }


//     @Override
//     public List<Ticket> getAll() {
//         return tickets.values().stream().toList();
//     }

//     @Override
//     public Optional<Ticket> findById(long id) {
//         return Optional.ofNullable(tickets.get(id));
//     }

//     @Override
//     public Ticket createTicket(Ticket ticket) {
//         long newId = lastId.incrementAndGet();

//         Ticket newTicket = new Ticket(
//             newId, 
//             ticket.reportNumber(), 
//             ticket.title(),
//             ticket.description(), 
//             ticket.reporter(), 
//             ticket.category(), 
//             ticket.priority(), 
//             ticket.status(), 
//             ticket.createdAt()
//         );
//         tickets.put(newId, newTicket);
//         return newTicket;
//     }

//     @Override
//     public Optional<Ticket> update(Ticket ticket) {
//         Objects.requireNonNull(ticket, "Ticket is required");

//         Ticket prev = tickets.replace(ticket.id(), ticket);
//         return prev == null ? Optional.empty() : Optional.of(ticket);
//     }

//     @Override
//     public boolean deleteById(long id) {
//         return tickets.remove(id) != null;
//     }

//     @Override
//     public List<Ticket> findAfter(long afterId, int limit) {
//         if(afterId < 0 || limit < 0 || limit > 100) throw new InvalidRequestException("Invalid pagination parameter");

//         return tickets.tailMap(afterId, false)
//                         .values()
//                         .stream()
//                         .limit(limit)
//                         .toList();
//     }
    
// }
