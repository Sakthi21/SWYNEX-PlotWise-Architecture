package com.plotwise;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PlotwiseWorkflowIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullEndToEndPlotWiseBackendWorkflow() throws Exception {
        // 1. Unauthenticated access to protected route returns 401; OpenAPI docs are public
        mockMvc.perform(get("/api/customer/projects"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());

        // 2. Register Customer
        String customerBody = """
                {
                  "fullName": "Aarav Sharma",
                  "email": "aarav@example.com",
                  "password": "Password123",
                  "phone": "9876543210"
                }
                """;
        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("aarav@example.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        // Duplicate registration returns 409
        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerBody))
                .andExpect(status().isConflict());

        // 3. Register two Architects (both start as PENDING)
        String architect1Body = """
                {
                  "fullName": "Meera Nair",
                  "email": "meera@arch.com",
                  "password": "ArchPassword123",
                  "phone": "9123456780",
                  "experienceYears": 8,
                  "specialization": "Modern Sustainable Villas",
                  "qualification": "B.Arch, M.Arch",
                  "portfolioUrl": "https://portfolio.example.com/meera",
                  "city": "Bengaluru"
                }
                """;
        mockMvc.perform(post("/api/architect/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(architect1Body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message", containsString("Verification pending")));

        String architect2Body = """
                {
                  "fullName": "Rohan Verma",
                  "email": "rohan@arch.com",
                  "password": "ArchPassword123",
                  "phone": "9123456781",
                  "experienceYears": 5,
                  "specialization": "Minimalist Residential",
                  "qualification": "B.Arch",
                  "portfolioUrl": "https://portfolio.example.com/rohan"
                }
                """;
        mockMvc.perform(post("/api/architect/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(architect2Body))
                .andExpect(status().isCreated());

        // 4. Login Customer, Architects, and Seeded Admin
        String customerToken = loginAndGetToken("aarav@example.com", "Password123");
        String arch1Token = loginAndGetToken("meera@arch.com", "ArchPassword123");
        String arch2Token = loginAndGetToken("rohan@arch.com", "ArchPassword123");
        String adminToken = loginAndGetToken("admin@plotwise.test", "AdminTest@123");

        // Wrong password returns 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"aarav@example.com\",\"password\":\"WrongPass\"}"))
                .andExpect(status().isUnauthorized());

        // 5. Role-based authorization checks
        mockMvc.perform(get("/api/architect/projects/available")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/customer/projects")
                        .header("Authorization", "Bearer " + arch1Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        // 6. User profile check & update
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("aarav@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());

        // 7. Customer creates project with land details & requirements
        String projectBody = """
                {
                  "title": "3BHK Eco Villa",
                  "latitude": 12.9716,
                  "longitude": 77.5946,
                  "locationAddress": "Whitefield, Bengaluru",
                  "landArea": 2400.0,
                  "landLength": 60.0,
                  "landWidth": 40.0,
                  "landType": "RESIDENTIAL",
                  "facingDirection": "EAST",
                  "budget": 6500000.00,
                  "requiredFloors": 2,
                  "numberOfBedrooms": 3,
                  "preferredArchitecturalStyle": "Modern Contemporary",
                  "additionalRequirements": "Solar roof and courtyard"
                }
                """;
        MvcResult projectResult = mockMvc.perform(post("/api/customer/projects")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.landDimensions").value("60.0 x 40.0 ft"))
                .andReturn();

        Long projectId = objectMapper.readTree(projectResult.getResponse().getContentAsString())
                .get("id").asLong();

        // 7b. Customer updates land details & project requirements separately
        String landUpdateBody = """
                {
                  "latitude": 12.9720,
                  "longitude": 77.5950,
                  "locationAddress": "Whitefield Main Rd, Bengaluru",
                  "landArea": 2500.0,
                  "landLength": 62.5,
                  "landWidth": 40.0,
                  "landType": "RESIDENTIAL",
                  "facingDirection": "NORTH_EAST"
                }
                """;
        mockMvc.perform(patch("/api/customer/projects/" + projectId + "/land-details")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(landUpdateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.landArea").value(2500.0))
                .andExpect(jsonPath("$.facingDirection").value("NORTH_EAST"));

        String reqUpdateBody = """
                {
                  "title": "3BHK Eco Villa Updated",
                  "budget": 6800000.00,
                  "requiredFloors": 2,
                  "numberOfBedrooms": 3,
                  "preferredArchitecturalStyle": "Modern Tropical",
                  "additionalRequirements": "Solar roof, rainwater harvesting, courtyard"
                }
                """;
        mockMvc.perform(patch("/api/customer/projects/" + projectId + "/requirements")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reqUpdateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferredArchitecturalStyle").value("Modern Tropical"));

        // 8. Unapproved architect CANNOT submit quotation
        String quote1Body = """
                {
                  "estimatedCost": 350000.00,
                  "estimatedCompletionDuration": "14 weeks",
                  "estimatedDurationDays": 98,
                  "description": "Complete architectural design and structural drawings",
                  "proposedDesignDetails": "Courtyard-centered 2-floor modern villa with solar canopy"
                }
                """;
        mockMvc.perform(post("/api/architect/projects/" + projectId + "/quotations")
                        .header("Authorization", "Bearer " + arch1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quote1Body))
                .andExpect(status().isForbidden());

        // 9. Admin inspects pending architects and approves both
        MvcResult pendingArchs = mockMvc.perform(get("/api/admin/architects?status=PENDING")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andReturn();

        JsonNode archArray = objectMapper.readTree(pendingArchs.getResponse().getContentAsString());
        for (JsonNode archNode : archArray) {
            long archId = archNode.get("architectId").asLong();
            mockMvc.perform(patch("/api/admin/architects/" + archId + "/verify")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"APPROVED\",\"remarks\":\"Credentials verified\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.verificationStatus").value("APPROVED"));
        }

        // 9b. Architect adds a portfolio item and customer views verified architects
        mockMvc.perform(post("/api/architect/portfolio")
                        .header("Authorization", "Bearer " + arch1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Courtyard House\",\"architecturalStyle\":\"Modern Tropical\",\"completionYear\":2025}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Courtyard House"));

        mockMvc.perform(get("/api/architects")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].verificationStatus").value("APPROVED"));

        // 10. Approved architects discover project & submit quotations
        mockMvc.perform(get("/api/architect/projects/available")
                        .header("Authorization", "Bearer " + arch1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        MvcResult q1Result = mockMvc.perform(post("/api/architect/projects/" + projectId + "/quotations")
                        .header("Authorization", "Bearer " + arch1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quote1Body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        Long quotation1Id = objectMapper.readTree(q1Result.getResponse().getContentAsString())
                .get("id").asLong();

        String quote2Body = """
                {
                  "estimatedCost": 420000.00,
                  "estimatedCompletionDuration": "12 weeks",
                  "estimatedDurationDays": 84,
                  "description": "Full design + 3D walkthrough",
                  "proposedDesignDetails": "Minimalist glass and concrete elevation"
                }
                """;
        MvcResult q2Result = mockMvc.perform(post("/api/architect/projects/" + projectId + "/quotations")
                        .header("Authorization", "Bearer " + arch2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quote2Body))
                .andExpect(status().isCreated())
                .andReturn();
        Long quotation2Id = objectMapper.readTree(q2Result.getResponse().getContentAsString())
                .get("id").asLong();

        // 11. Customer compares quotations & accepts quotation 1
        mockMvc.perform(get("/api/customer/projects/" + projectId + "/quotations/compare?sortBy=cost")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalQuotations").value(2))
                .andExpect(jsonPath("$.lowestCost").value(350000.0));

        mockMvc.perform(post("/api/customer/projects/" + projectId + "/quotations/" + quotation1Id + "/accept")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.project.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.acceptedQuotation.status").value("ACCEPTED"));

        // Verify quotation 2 was automatically rejected
        mockMvc.perform(get("/api/architect/quotations?status=REJECTED")
                        .header("Authorization", "Bearer " + arch2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(quotation2Id));

        // 12. Customer records ADVANCE payment
        String paymentBody = """
                {
                  "amount": 100000.00,
                  "paymentType": "ADVANCE",
                  "transactionReference": "TXN-PLOTWISE-1001",
                  "paymentMethod": "BANK_TRANSFER",
                  "remarks": "Initial 30% advance payment"
                }
                """;
        mockMvc.perform(post("/api/customer/projects/" + projectId + "/payments")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentType").value("ADVANCE"))
                .andExpect(jsonPath("$.paymentStatus").value("RECORDED"));

        // 13. Assigned architect logs project progress
        String progressBody = """
                {
                  "stage": "FLOOR_PLAN",
                  "milestoneTitle": "Ground & First Floor Plan Draft",
                  "description": "Completed Vastu-compliant 2D floor plan layout",
                  "progressPercentage": 35,
                  "deliverableUrl": "https://files.example.com/floorplan-v1.pdf",
                  "markCompleted": false
                }
                """;
        mockMvc.perform(post("/api/architect/projects/" + projectId + "/progress")
                        .header("Authorization", "Bearer " + arch1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(progressBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.progressPercentage").value(35));

        mockMvc.perform(get("/api/customer/projects/" + projectId + "/progress")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectStatus").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.currentProgressPercentage").value(35));

        // 14. Customer-Architect Communication & Video Call scheduling metadata
        mockMvc.perform(post("/api/projects/" + projectId + "/messages")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Please include a skylight above the staircase.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.senderRole").value("CUSTOMER"))
                .andExpect(jsonPath("$.receiverRole").value("ARCHITECT"));

        // Unassigned architect 2 cannot read or message on this project
        mockMvc.perform(get("/api/projects/" + projectId + "/messages")
                        .header("Authorization", "Bearer " + arch2Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/projects/" + projectId + "/video-calls")
                        .header("Authorization", "Bearer " + arch1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scheduledAt\":\"2026-12-01T10:30:00\",\"notes\":\"Review floor plan\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REQUESTED"));

        // 15. Admin suspends architect 2 account -> blocked from protected API & login
        MvcResult usersRes = mockMvc.perform(get("/api/admin/users?role=ARCHITECT")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode users = objectMapper.readTree(usersRes.getResponse().getContentAsString());
        long arch2UserId = -1;
        for (JsonNode u : users) {
            if ("rohan@arch.com".equals(u.get("email").asText())) {
                arch2UserId = u.get("id").asLong();
            }
        }

        mockMvc.perform(patch("/api/admin/users/" + arch2UserId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountStatus\":\"SUSPENDED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountStatus").value("SUSPENDED"));

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + arch2Token))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"rohan@arch.com\",\"password\":\"ArchPassword123\"}"))
                .andExpect(status().isForbidden());

        // 16. Admin views payments and dashboard summary
        mockMvc.perform(get("/api/admin/payments")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(1))
                .andExpect(jsonPath("$.totalArchitects").value(2))
                .andExpect(jsonPath("$.totalProjects").value(1))
                .andExpect(jsonPath("$.totalPayments").value(1));
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("token").asText();
    }
}

