package com.opd.mini;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class OpdBackendApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void fullOpdFlowWorksEndToEnd() throws Exception {
        // 1. Validation check on invalid patient
        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","gender":"Male","age":30,"phone":"9876543210"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        // 2. Register patient
        MvcResult patientRes = mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Aarav Sharma","gender":"Male","age":32,"phone":"9876543210"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Aarav Sharma"))
                .andReturn();

        JsonNode patientJson = objectMapper.readTree(patientRes.getResponse().getContentAsString());
        long patientId = patientJson.get("id").asLong();

        // 3. Search by name and by phone
        mockMvc.perform(get("/api/patients").param("search", "Aarav"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Aarav Sharma")));

        mockMvc.perform(get("/api/patients").param("search", "98765"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].phone", hasItem("9876543210")));

        // 4. Book appointment for today
        String todayIso = LocalDateTime.now().withSecond(0).withNano(0)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        MvcResult apptRes = mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patientId":%d,"doctorName":"Dr. Meera Nair","appointmentTime":"%s"}
                                """.formatted(patientId, todayIso)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andExpect(jsonPath("$.doctorName").value("Dr. Meera Nair"))
                .andReturn();

        JsonNode apptJson = objectMapper.readTree(apptRes.getResponse().getContentAsString());
        long appointmentId = apptJson.get("id").asLong();

        // 5. List appointments for today
        mockMvc.perform(get("/api/appointments/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) appointmentId)));

        // 6. Complete consultation
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appointmentId": %d,
                                  "bloodPressure": "120/80 mmHg",
                                  "temperature": "98.6 F",
                                  "notes": "Mild seasonal fever; prescribed rest and hydration."
                                }
                                """.formatted(appointmentId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.appointmentStatus").value("COMPLETED"))
                .andExpect(jsonPath("$.bloodPressure").value("120/80 mmHg"));

        // 7. Prevent duplicate consultation on completed appointment
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appointmentId": %d,
                                  "bloodPressure": "118/78 mmHg",
                                  "temperature": "98.4 F",
                                  "notes": "Duplicate attempt"
                                }
                                """.formatted(appointmentId)))
                .andExpect(status().isConflict());

        // 8. View completed consultations for patient
        mockMvc.perform(get("/api/consultations/patient/{patientId}", patientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].notes", containsString("seasonal fever")));
    }
}
