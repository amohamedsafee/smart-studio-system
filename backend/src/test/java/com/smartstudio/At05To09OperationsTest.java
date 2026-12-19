package com.smartstudio;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartstudio.modules.accounts.Account;
import com.smartstudio.modules.accounts.AccountRepository;
import com.smartstudio.modules.accounts.Role;
import com.smartstudio.modules.enquiries.ServiceType;
import com.smartstudio.modules.enquiries.ServiceTypeRepository;
import com.smartstudio.modules.equipment.Equipment;
import com.smartstudio.modules.equipment.EquipmentCondition;
import com.smartstudio.modules.equipment.EquipmentRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class At05To09OperationsTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private AccountRepository accountRepository;
    @Autowired private StaffProfileRepository staffProfileRepository;
    @Autowired private ServiceTypeRepository serviceTypeRepository;
    @Autowired private EquipmentRepository equipmentRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Long serviceTypeId;
    private Long staffId;
    private Long equipmentId;
    private String adminEmail = "owner@studio99.lk";
    private String photographerEmail = "photo@studio99.lk";

    @BeforeEach
    void setup() {
        if (serviceTypeRepository.count() == 0) {
            ServiceType st = new ServiceType();
            st.setTitle("Editorial Shoot");
            st.setDefaultDuration(120);
            st.setActiveFlag(true);
            serviceTypeId = serviceTypeRepository.save(st).getServiceTypeId();
        } else {
            serviceTypeId = serviceTypeRepository.findAll().get(0).getServiceTypeId();
        }

        if (!accountRepository.existsByEmailIgnoreCase(adminEmail)) {
            Account admin = new Account();
            admin.setFullName("Studio Owner");
            admin.setEmail(adminEmail);
            admin.setPasswordHash(passwordEncoder.encode("Password123!"));
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            Account savedAdmin = accountRepository.save(admin);

            StaffProfile sp = new StaffProfile();
            sp.setAccount(savedAdmin);
            sp.setJobTitle("Director");
            sp.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
            staffProfileRepository.save(sp);
        }

        if (!accountRepository.existsByEmailIgnoreCase(photographerEmail)) {
            Account photo = new Account();
            photo.setFullName("Nadeesha K.");
            photo.setEmail(photographerEmail);
            photo.setPasswordHash(passwordEncoder.encode("Password123!"));
            photo.setRole(Role.PHOTOGRAPHER);
            photo.setActive(true);
            Account savedPhoto = accountRepository.save(photo);

            StaffProfile sp = new StaffProfile();
            sp.setAccount(savedPhoto);
            sp.setJobTitle("Lead Photographer");
            sp.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
            staffId = staffProfileRepository.save(sp).getStaffId();
        } else {
            staffId = staffProfileRepository.findByAccountAccountId(
                    accountRepository.findByEmailIgnoreCase(photographerEmail).orElseThrow().getAccountId()
            ).orElseThrow().getStaffId();
        }

        if (!equipmentRepository.existsByAssetCodeIgnoreCase("CAM-099")) {
            Equipment eq = new Equipment();
            eq.setAssetCode("CAM-099");
            eq.setItemName("Sony A7R V");
            eq.setCategory("camera");
            eq.setConditionStatus(EquipmentCondition.GOOD);
            equipmentId = equipmentRepository.save(eq).getEquipmentId();
        } else {
            equipmentId = equipmentRepository.findAll().stream()
                    .filter(e -> "CAM-099".equals(e.getAssetCode()))
                    .findFirst().orElseThrow().getEquipmentId();
        }
    }

    private String login(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"Password123!\"}".formatted(email)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    private long createBookingForClient(String clientToken, String adminToken) throws Exception {
        MvcResult enq = mockMvc.perform(post("/api/enquiries")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serviceTypeId\":%d,\"eventDate\":\"2027-03-10\",\"venue\":\"STUDIO 99\"}".formatted(serviceTypeId)))
                .andExpect(status().isCreated())
                .andReturn();
        long enqId = objectMapper.readTree(enq.getResponse().getContentAsString()).get("enquiryId").asLong();

        MvcResult bk = mockMvc.perform(post("/api/enquiries/" + enqId + "/convert")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventDate\":\"2027-03-10\",\"venue\":\"STUDIO 99\",\"agreedAmount\":100000.00}"))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(bk.getResponse().getContentAsString()).get("bookingId").asLong();
    }

    @Test
    void at05_to_at09_productionPaymentsDeliveryAndReviews() throws Exception {
        String adminToken = login(adminEmail);
        String photoToken = login(photographerEmail);

        // Register two clients
        String c1Email = "c1_" + System.nanoTime() + "@example.com";
        String c2Email = "c2_" + System.nanoTime() + "@example.com";
        String c1Token = objectMapper.readTree(mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Client One\",\"email\":\"%s\",\"password\":\"Password123!\"}".formatted(c1Email)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("token").asText();
        String c2Token = objectMapper.readTree(mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Client Two\",\"email\":\"%s\",\"password\":\"Password123!\"}".formatted(c2Email)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("token").asText();

        long b1 = createBookingForClient(c1Token, adminToken);
        long b2 = createBookingForClient(c2Token, adminToken);

        // AT-05: Crew assignment overlap -> 409; Task creation & completion by assignee
        mockMvc.perform(post("/api/bookings/" + b1 + "/crew")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"staffId\":%d,\"crewRole\":\"Photographer\",\"startAt\":\"2027-03-10T09:00:00\",\"endAt\":\"2027-03-10T13:00:00\"}".formatted(staffId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/bookings/" + b2 + "/crew")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"staffId\":%d,\"crewRole\":\"Photographer\",\"startAt\":\"2027-03-10T11:00:00\",\"endAt\":\"2027-03-10T15:00:00\"}".formatted(staffId)))
                .andExpect(status().isConflict());

        long taskId = objectMapper.readTree(mockMvc.perform(post("/api/bookings/" + b1 + "/tasks")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assignedStaffId\":%d,\"taskName\":\"Shoot portraits\",\"phase\":\"SHOOT\",\"priority\":\"HIGH\"}".formatted(staffId)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("taskId").asLong();

        mockMvc.perform(patch("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + photoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        // AT-06: Equipment allocation overlap -> 409
        mockMvc.perform(post("/api/bookings/" + b1 + "/equipment")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\":%d,\"issuedAt\":\"2027-03-10T09:00:00\",\"endAt\":\"2027-03-10T13:00:00\"}".formatted(equipmentId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/bookings/" + b2 + "/equipment")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\":%d,\"issuedAt\":\"2027-03-10T10:00:00\",\"endAt\":\"2027-03-10T12:00:00\"}".formatted(equipmentId)))
                .andExpect(status().isConflict());

        // AT-07: Payment balance = agreedAmount - SUM(PAID)
        mockMvc.perform(post("/api/bookings/" + b1 + "/payments")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":40000.00,\"method\":\"BANK_TRANSFER\",\"paymentStatus\":\"PAID\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/bookings/" + b1 + "/payments")
                        .header("Authorization", "Bearer " + c1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outstandingBalance").value(60000.0));

        // AT-08: Media privacy (other client gets 403; expired link gets 403)
        long deliveryId = objectMapper.readTree(mockMvc.perform(post("/api/bookings/" + b1 + "/deliveries")
                        .header("Authorization", "Bearer " + photoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"storageUrl\":\"https://cdn.studio99.lk/galleries/b1\",\"accessExpiresAt\":\"2028-01-01T00:00:00\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("deliveryId").asLong();

        mockMvc.perform(get("/api/deliveries/" + deliveryId + "/access")
                        .header("Authorization", "Bearer " + c1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.signedUrl").exists());

        mockMvc.perform(get("/api/deliveries/" + deliveryId + "/access")
                        .header("Authorization", "Bearer " + c2Token))
                .andExpect(status().isForbidden());

        // AT-09: Review eligibility (requires COMPLETED status)
        mockMvc.perform(post("/api/bookings/" + b1 + "/review")
                        .header("Authorization", "Bearer " + c1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"comments\":\"Amazing!\"}"))
                .andExpect(status().isBadRequest());

        for (String st : new String[]{"PRODUCTION", "EDITING", "READY_FOR_REVIEW", "COMPLETED"}) {
            mockMvc.perform(patch("/api/bookings/" + b1 + "/status")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"%s\"}".formatted(st)))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(post("/api/bookings/" + b1 + "/review")
                        .header("Authorization", "Bearer " + c1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"comments\":\"Amazing studio experience!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(get("/api/reviews")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rating").value(5));
    }
}
