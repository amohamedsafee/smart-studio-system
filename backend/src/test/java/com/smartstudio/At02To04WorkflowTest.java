package com.smartstudio;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartstudio.modules.accounts.Account;
import com.smartstudio.modules.accounts.AccountRepository;
import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.enquiries.ServiceType;
import com.smartstudio.modules.enquiries.ServiceTypeRepository;
import com.smartstudio.modules.reports.AuditLogRepository;
import com.smartstudio.modules.staff.AvailabilityStatus;
import com.smartstudio.modules.staff.StaffProfile;
import com.smartstudio.modules.staff.StaffProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class At02To04WorkflowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ServiceTypeRepository serviceTypeRepository;
    @Autowired private AccountRepository accountRepository;
    @Autowired private StaffProfileRepository staffProfileRepository;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Long serviceTypeId;
    private String staffEmail = "reception@studio99.lk";

    @BeforeEach
    void setup() {
        if (serviceTypeRepository.count() == 0) {
            ServiceType st = new ServiceType();
            st.setTitle("Couple Portraits");
            st.setDescription("Studio couple session");
            st.setDefaultDuration(90);
            st.setActiveFlag(true);
            serviceTypeId = serviceTypeRepository.save(st).getServiceTypeId();
        } else {
            serviceTypeId = serviceTypeRepository.findAll().get(0).getServiceTypeId();
        }

        if (!accountRepository.existsByEmailIgnoreCase(staffEmail)) {
            Account staffAcc = new Account();
            staffAcc.setFullName("Receptionist");
            staffAcc.setEmail(staffEmail);
            staffAcc.setPasswordHash(passwordEncoder.encode("Password123!"));
            staffAcc.setRole(Role.RECEPTIONIST);
            staffAcc.setActive(true);
            Account saved = accountRepository.save(staffAcc);

            StaffProfile sp = new StaffProfile();
            sp.setAccount(saved);
            sp.setJobTitle("Receptionist");
            sp.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
            staffProfileRepository.save(sp);
        }
    }

    @Test
    void at02_at03_at04_fullEnquiryAppointmentAndBookingLifecycle() throws Exception {
        // 1. Register a client and get JWT
        String clientEmail = "client_" + System.nanoTime() + "@example.com";
        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Amaya Perera","email":"%s","password":"Password123!"}
                                """.formatted(clientEmail)))
                .andExpect(status().isCreated())
                .andReturn();
        String clientToken = objectMapper.readTree(regResult.getResponse().getContentAsString()).get("token").asText();

        // 2. Login as receptionist and get JWT
        MvcResult staffLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Password123!"}
                                """.formatted(staffEmail)))
                .andExpect(status().isOk())
                .andReturn();
        String staffToken = objectMapper.readTree(staffLogin.getResponse().getContentAsString()).get("token").asText();

        // AT-02: Client submits enquiry -> unique ENQ-* referenceCode
        MvcResult enqResult = mockMvc.perform(post("/api/enquiries")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"serviceTypeId":%d,"eventDate":"2027-02-14","venue":"STUDIO 99 Colombo","details":"Evening portrait"}
                                """.formatted(serviceTypeId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andReturn();
        JsonNode enqJson = objectMapper.readTree(enqResult.getResponse().getContentAsString());
        long enquiryId = enqJson.get("enquiryId").asLong();
        assertThat(enqJson.get("referenceCode").asText()).startsWith("ENQ-");

        // AT-03: Client requests consultation, staff suggests new time, client sees result
        MvcResult apptResult = mockMvc.perform(post("/api/appointments")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enquiryId":%d,"startAt":"2027-01-10T10:00:00","endAt":"2027-01-10T11:00:00"}
                                """.formatted(enquiryId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REQUESTED"))
                .andReturn();
        long apptId = objectMapper.readTree(apptResult.getResponse().getContentAsString()).get("appointmentId").asLong();

        mockMvc.perform(post("/api/appointments/" + apptId + "/suggest")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"startAt":"2027-01-11T14:00:00","endAt":"2027-01-11T15:00:00"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESCHEDULE_SUGGESTED"));

        mockMvc.perform(get("/api/appointments")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("RESCHEDULE_SUGGESTED"));

        // AT-04: Convert enquiry -> CONFIRMED booking, valid transition + audit log, invalid transition -> 400
        MvcResult bkResult = mockMvc.perform(post("/api/enquiries/" + enquiryId + "/convert")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"eventDate":"2027-02-14","venue":"STUDIO 99 Colombo","agreedAmount":75000.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andReturn();
        long bookingId = objectMapper.readTree(bkResult.getResponse().getContentAsString()).get("bookingId").asLong();

        mockMvc.perform(patch("/api/bookings/" + bookingId + "/status")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"PRODUCTION"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PRODUCTION"));

        // Invalid jump PRODUCTION -> COMPLETED must return 400
        mockMvc.perform(patch("/api/bookings/" + bookingId + "/status")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"COMPLETED"}
                                """))
                .andExpect(status().isBadRequest());

        assertThat(auditLogRepository.findByEntityNameAndEntityIdOrderByCreatedAtDesc("BOOKING", bookingId))
                .hasSizeGreaterThanOrEqualTo(2);
    }
}
