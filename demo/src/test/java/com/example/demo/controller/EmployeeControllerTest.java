package com.example.demo.controller;



import com.example.demo.security.SecurityConfig;
import com.example.demo.dto.EmployeeDTO;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.security.JwtAuthenticationFilter;
import com.example.demo.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = EmployeeController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc(addFilters = true)
class EmployeeControllerTest {

    private static final String API = "/api/employees";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setupSecurityFilterPassThrough() throws Exception {
        doAnswer(invocation -> {
            var request = invocation.getArgument(0, jakarta.servlet.http.HttpServletRequest.class);
            var response = invocation.getArgument(1, jakarta.servlet.http.HttpServletResponse.class);
            var chain = invocation.getArgument(2, jakarta.servlet.FilterChain.class);
            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(Mockito.any(), Mockito.any(), Mockito.any());
    }

    // =========================
    // TEST GET
    // =========================

    @Test
    @DisplayName("GET /api/employees — returns 200 when ROLE_USER")
    @WithMockUser(roles = {"USER"})
    void getAllEmployees_returns200_whenRoleUser() throws Exception {
        var employees = List.of(
                new EmployeeDTO(1, "Pham", "Alice", LocalDate.of(1999,1,1), null),
                new EmployeeDTO(2, "Tran", "Bob", LocalDate.of(1998,2,2), 1)
        );
        when(employeeService.getAllEmployees()).thenReturn(employees);

        mockMvc.perform(get(API))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstname").value("Alice"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].supervisor").value(1));

        verify(employeeService).getAllEmployees();
        verifyNoMoreInteractions(employeeService);
    }

    @Test
    @DisplayName("GET /api/employees — returns 401 when unauthenticated")
    void getAllEmployees_returns401_whenUnauthenticated() throws Exception {
        mockMvc.perform(get(API))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Unauthorized: Token missing or invalid"));

        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("GET /api/employees/{id} — returns 200 when ROLE_USER")
    @WithMockUser(roles = {"USER"})
    void getEmployeeById_returns200_whenRoleUser() throws Exception {
        var employee = new EmployeeDTO(10, "Pham", "Carol", LocalDate.of(2000,3,3), null);
        when(employeeService.getEmployeeById(10)).thenReturn(employee);

        mockMvc.perform(get(API + "/10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.firstname").value("Carol"));

        verify(employeeService).getEmployeeById(10);
        verifyNoMoreInteractions(employeeService);
    }

    @Test
    @DisplayName("GET /api/employees/{id} — returns 404 when not found")
    @WithMockUser(roles = {"USER"})
    void getEmployeeById_returns404_whenNotFound() throws Exception {
        when(employeeService.getEmployeeById(999))
                .thenThrow(new ResourceNotFoundException("Employee not found 999"));

        mockMvc.perform(get(API + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Employee not found 999"));

        verify(employeeService).getEmployeeById(999);
        verifyNoMoreInteractions(employeeService);
    }

    // =========================
    // TEST POST
    // =========================

    @Test
    @DisplayName("POST /api/employees — returns 201 when ROLE_ADMIN")
    @WithMockUser(roles = {"ADMIN"})
    void createEmployee_returns201_whenRoleAdmin() throws Exception {
        EmployeeDTO request = new EmployeeDTO(null, "Pham", "Carol", LocalDate.of(2000,3,3), null);
        EmployeeDTO createdResponse = new EmployeeDTO(10, "Pham", "Carol", LocalDate.of(2000,3,3), null);

        when(employeeService.createEmployee(any(EmployeeDTO.class))).thenReturn(createdResponse);

        mockMvc.perform(post(API)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.firstname").value("Carol"));

        ArgumentCaptor<EmployeeDTO> dtoCaptor = ArgumentCaptor.forClass(EmployeeDTO.class);
        verify(employeeService).createEmployee(dtoCaptor.capture());

        EmployeeDTO sent = dtoCaptor.getValue();
        assertThat(sent.getLastName()).isEqualTo("Pham");
        assertThat(sent.getFirstName()).isEqualTo("Carol");
        assertThat(sent.getBirthDate()).isEqualTo(LocalDate.of(2000, 3, 3));
        assertThat(sent.getSupervisorId()).isNull();

        verifyNoMoreInteractions(employeeService);
    }
}
