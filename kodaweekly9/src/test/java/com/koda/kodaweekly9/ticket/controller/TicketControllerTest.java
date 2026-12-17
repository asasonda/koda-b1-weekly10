// package com.koda.kodaweekly9.ticket.controller;

// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.verifyNoInteractions;
// import static org.mockito.Mockito.when;

// import java.time.OffsetDateTime;
// import java.util.List;
// import java.util.Optional;

// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.context.properties.EnableConfigurationProperties;
// import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
// import org.springframework.http.MediaType;
// import org.springframework.test.context.ActiveProfiles;
// import org.springframework.test.context.bean.override.mockito.MockitoBean;
// import org.springframework.test.web.servlet.MockMvc;

// import com.koda.kodaweekly9.config.CorsProperties;
// import com.koda.kodaweekly9.ticket.dto.TicketRequest;
// import com.koda.kodaweekly9.ticket.dto.TicketResponse;
// import com.koda.kodaweekly9.ticket.exception.DuplicateException;
// import com.koda.kodaweekly9.ticket.models.Ticket;
// import com.koda.kodaweekly9.ticket.models.TicketPriority;
// import com.koda.kodaweekly9.ticket.models.TicketStatus;
// import com.koda.kodaweekly9.ticket.service.TicketService;

// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @WebMvcTest(TicketController.class)
// @ActiveProfiles("test")
// @EnableConfigurationProperties(CorsProperties.class)
// class TicketControllerTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockitoBean
//     private TicketService service;
    
//     @Test
//     void shouldReturnAllTickets() throws Exception {

//         Ticket ticket = new Ticket(
//             1L,
//             "TKT-2026-0001",
//             "Aplikasi sering Error saat upload gambar",
//             "Pada saat upload gambar > 2mb, aplikasi sering close otomatis",
//             "Budi Santoso",
//             "Bug",
//             TicketPriority.HIGH,
//             TicketStatus.OPEN,
//             OffsetDateTime.parse("2026-12-07T22:15:00+07:00"));

//         when(service.getAll()).thenReturn(List.of(ticket));

//         mockMvc.perform(get("/api/v1/ticket")
//             .accept(MediaType.APPLICATION_JSON))
//             .andExpect(status().isOk())
//             .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
//             .andExpect(jsonPath("$[0].id").value(1))
//             .andExpect(jsonPath("$[0].reportNumber").value("TKT-2026-0001"))
//             .andExpect(jsonPath("$[0].title")
//                     .value("Aplikasi sering Error saat upload gambar"));

//         verify(service).getAll();
//     }

//     @Test
//     void shouldReturn404WhenTicketDoesNotExist()
//             throws Exception {
    
//         when(service.findById(999L)).thenReturn(Optional.empty());
    
//         mockMvc.perform(
//                 get("/api/v1/ticket/999"))
//                 .andExpect(status().isNotFound());
    
//         verify(service).findById(999L);
//     }

//     @Test
//     void shouldReturn400WhenTicketIdIsInvalid()
//             throws Exception {
    
//         mockMvc.perform(
//                 get("/api/v1/ticket/abc"))
//                 .andExpect(status().isBadRequest());
    
//         verifyNoInteractions(service);
//     }

//     @Test
//     void shouldCreateTicket() throws Exception {

//         Ticket ticket = new Ticket(
//                 4L,
//                 "TKT-2026-0004",
//                 "Upload image error",
//                 "Image upload failed",
//                 "Ucup Ucup",
//                 "Bug",
//                 TicketPriority.HIGH,
//                 TicketStatus.OPEN,
//                 OffsetDateTime.parse("2026-12-07T22:15:00+07:00"));

//         when(service.createTicket(any(TicketRequest.class)))
//                 .thenReturn(TicketResponse.from(ticket));

//         String requestBody = """
//                 {
//                     "reportNumber": "TKT-2026-0004",
//                     "title": "Upload image error",
//                     "description": "Image upload failed",
//                     "reporter": "Ucup Ucup",
//                     "category": "Bug",
//                     "priority": "HIGH"
//                 }
//                 """;

//         mockMvc.perform(
//                 post("/api/v1/ticket")
//                         .contentType(MediaType.APPLICATION_JSON)
//                         .content(requestBody))
//                 .andExpect(status().isCreated())
//                 .andExpect(jsonPath("$.id").value(4))
//                 .andExpect(jsonPath("$.reportNumber").value("TKT-2026-0004"))
//                 .andExpect(jsonPath("$.title").value("Upload image error"));

//         verify(service).createTicket(any(TicketRequest.class));
//     }

//     @Test
//     void shouldReturn409WhenReportNumberAlreadyExists() throws Exception {

//         when(service.createTicket(any(TicketRequest.class)))
//                 .thenThrow(new DuplicateException("Report number already exists"));

//         String requestBody = """
//                 {
//                     "reportNumber": "TKT-2026-0001",
//                     "title": "Upload image error",
//                     "description": "Image upload failed",
//                     "reporter": "Budi Santoso",
//                     "category": "Bug",
//                     "priority": "HIGH"
//                 }
//                 """;

//         mockMvc.perform(
//                 post("/api/v1/ticket")
//                         .contentType(MediaType.APPLICATION_JSON)
//                         .content(requestBody))
//                 .andExpect(status().isConflict());

//         verify(service).createTicket(any(TicketRequest.class));
//     }

//     @Test
//     void shouldReturn404WhenDeleteTicketNotFound() throws Exception {

//         when(service.deleteById(999L)).thenReturn(false);

//         mockMvc.perform(delete("/api/v1/ticket/999"))
//                 .andExpect(status().isNotFound());

//         verify(service).deleteById(999L);
//     }

// }
