// package com.koda.kodaweekly9.ticket.service;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertFalse;
// import static org.junit.jupiter.api.Assertions.assertThrows;
// import static org.junit.jupiter.api.Assertions.assertTrue;
// import static org.mockito.ArgumentMatchers.anyLong;
// import static org.mockito.Mockito.never;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.verifyNoInteractions;
// import static org.mockito.Mockito.when;

// import java.time.OffsetDateTime;
// import java.util.List;
// import java.util.Optional;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;

// import com.koda.kodaweekly9.ticket.config.TicketProperties;
// import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;
// import com.koda.kodaweekly9.ticket.exception.NotFoundException;
// import com.koda.kodaweekly9.ticket.models.Ticket;
// import com.koda.kodaweekly9.ticket.models.TicketPriority;
// import com.koda.kodaweekly9.ticket.models.TicketStatus;
// import com.koda.kodaweekly9.ticket.repository.TicketRepository;

// @ExtendWith(MockitoExtension.class)
// public class TicketServiceTest {
//     @Mock
//     private TicketRepository repository;

//     @Mock
//     private TicketProperties properties;

//     @InjectMocks
//     private TicketService ticketService;

//     private Ticket ticket;

//     @BeforeEach
//     void setUp() {
//         ticket = new Ticket(
//             1L,
//             "TKT-2026-0001",
//             "Upload image error",
//             "Application error when uploading image",
//             "Budi Santoso",
//             "Bug",
//             TicketPriority.HIGH,
//             TicketStatus.OPEN,
//             OffsetDateTime.parse("2026-12-07T22:15:00+07:00")
//         );
//     }

//     @Test
//     void shouldReturnAllTickets() {
//         when(repository.getAll()).thenReturn(List.of(ticket));
//         List<Ticket> result = ticketService.getAll();

//         assertEquals(1, result.size());
//         assertEquals(ticket, result.getFirst());

//         verify(repository).getAll();
//     }

//     @Test
//     void shouldThrowNotFoundWhenTicketDoesNotExist() {
//         when(repository.findById(999L)).thenReturn(Optional.empty());

//         assertThrows(
//                 NotFoundException.class,
//                 () -> ticketService.findById(999L)
//         );
//         verify(repository).findById(999L);
//     }

//     @Test
//     void shouldThrowInvalidRequestExceptionWhenIdIsNegative() {
//         assertThrows(
//                 InvalidRequestException.class,
//                 () -> ticketService.findById(-1L)
//         );
//         verifyNoInteractions(repository);
//     }

//     // coba delete test
//     @Test
//     void shouldReturnFalseWhenTicketDoesNotExist() {
//         when(repository.findById(99L)).thenReturn(Optional.empty());

//         boolean result = ticketService.deleteById(99L);

//         assertFalse(result);

//         verify(repository).findById(99L);
//         verify(repository, never()).deleteById(anyLong());
//     }
// }
