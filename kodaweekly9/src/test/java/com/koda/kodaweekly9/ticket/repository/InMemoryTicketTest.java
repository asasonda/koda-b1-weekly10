// package com.koda.kodaweekly9.ticket.repository;

// import static org.junit.jupiter.api.Assertions.assertAll;
// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertFalse;
// import static org.junit.jupiter.api.Assertions.assertThrows;
// import static org.junit.jupiter.api.Assertions.assertTrue;

// import java.time.OffsetDateTime;
// import java.util.List;
// import java.util.Optional;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;

// import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;
// import com.koda.kodaweekly9.ticket.models.Ticket;
// import com.koda.kodaweekly9.ticket.models.TicketPriority;
// import com.koda.kodaweekly9.ticket.models.TicketStatus;

// public class InMemoryTicketTest {
//     private InMemoryTicketRepository repository;
//     private Ticket ticket;

//     @BeforeEach
//     void setUp() {
//         repository = new InMemoryTicketRepository();

//         ticket = new Ticket(
//             1L,
//             "TKT-2026-0001",
//             "Aplikasi sering Error saat upload gambar",
//             "Pada saat upload gambar > 2mb, aplikasi sering close otomatis",
//             "Budi Santoso",
//             "Bug",
//             TicketPriority.HIGH,
//             TicketStatus.OPEN,
//             OffsetDateTime.parse("2026-12-07T22:15:00+07:00"));
//     }

//     @Test
//     void shouldReturnAllTickets() {
//         List<Ticket> result = repository.getAll();

//         assertEquals(1, result.size());
//         assertEquals(ticket, result.getFirst());
//     }

//     @Test
//     void shouldReturnTicketWhenExists() {
//         Optional<Ticket> result = repository.findById(1L);

//         assertTrue(result.isPresent());
//         assertEquals(ticket, result.get());
//     }

//     @Test
//     void shouldGenerateIncrementalIds() {
//         Ticket first = createNewTicket("TKT-2026-0002");
//         Ticket second = createNewTicket("TKT-2026-0003");

//         Ticket resultFirst = repository.createTicket(first);
//         Ticket resultSecond = repository.createTicket(second);

//         assertEquals(2L, resultFirst.id());
//         assertEquals(3L, resultSecond.id());
//     }

//     @Test
//     void shouldReplaceExistingTicket() {
//         Ticket updated = new Ticket(
//             1L,
//             "TKT-2026-0001",
//             "Updated title",
//             "Updated description",
//             "Budi Santoso",
//             "Bug",
//             TicketPriority.LOW,
//             TicketStatus.CLOSE,
//             ticket.createdAt());

//         Optional<Ticket> result = repository.update(updated);

//         assertTrue(result.isPresent());
//         assertEquals(updated, result.get());
//         assertEquals(updated, repository.findById(1L).orElseThrow());
//     }

//     @Test
//     void shouldDeleteExistingTicket() {
//         boolean result = repository.deleteById(1L);

//         assertTrue(result);
//         assertTrue(repository.findById(1L).isEmpty());
//     }




//     @Test
//     void findById_shouldReturnEmptyWhenTicketDoesNotExist() {
//         Optional<Ticket> result = repository.findById(999L);

//         assertTrue(result.isEmpty());
//     }

//     @Test
//     void update_shouldReturnEmptyWhenTicketDoesNotExist() {
//         Ticket updated = createNewTicket("TKT-2026-0099");

//         Ticket replacement = new Ticket(
//             999L,
//             updated.reportNumber(),
//             updated.title(),
//             updated.description(),
//             updated.reporter(),
//             updated.category(),
//             updated.priority(),
//             updated.status(),
//             updated.createdAt());

//         Optional<Ticket> result = repository.update(replacement);

//         assertTrue(result.isEmpty());
//     }

//     @Test
//     void update_shouldThrowExceptionWhenTicketIsNull() {
//         assertThrows(
//             NullPointerException.class,
//             () -> repository.update(null));
//     }

//     @Test
//     void deleteById_shouldReturnFalseWhenTicketDoesNotExist() {
//         boolean result = repository.deleteById(999L);

//         assertFalse(result);
//     }

//     @Test
//     void findAfter_shouldThrowExceptionWhenParametersAreInvalid() {
//         assertAll(
//             () -> assertThrows(
//                 InvalidRequestException.class,
//                 () -> repository.findAfter(-1L, 2)),
//             () -> assertThrows(
//                 InvalidRequestException.class,
//                 () -> repository.findAfter(0L, -1)),
//             () -> assertThrows(
//                 InvalidRequestException.class,
//                 () -> repository.findAfter(0L, 101)));
//     }

//     private Ticket createNewTicket(String reportNumber) {
//         return new Ticket(
//             0L,
//             reportNumber,
//             "Test title",
//             "Test description",
//             "Andi",
//             "Bug",
//             TicketPriority.HIGH,
//             TicketStatus.OPEN,
//             OffsetDateTime.now());
//     }
// }