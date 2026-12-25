package com.agromitra;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AgroMitraApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Cookie fetchCsrfCookie(MockHttpSession session) throws Exception {
        var req = get("/api/auth/csrf");
        if (session != null) {
            req.session(session);
        }
        MvcResult result = mockMvc.perform(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
                .andExpect(jsonPath("$.cookieName").value("XSRF-TOKEN"))
                .andExpect(cookie().exists("XSRF-TOKEN"))
                .andReturn();
        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(cookie);
        return cookie;
    }

    private record AuthSession(MockHttpSession session, Cookie csrfCookie) {
    }

    private AuthSession loginAs(String username, String password, MockHttpSession preSession) throws Exception {
        Cookie csrf = fetchCsrfCookie(preSession);
        var req = post("/api/auth/login")
                .cookie(csrf)
                .header("X-XSRF-TOKEN", csrf.getValue())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"%s","password":"%s"}
                        """.formatted(username, password));
        if (preSession != null) {
            req.session(preSession);
        }
        MvcResult result = mockMvc.perform(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        // Fetch fresh CSRF token cookie after CsrfAuthenticationStrategy rotation on login
        Cookie rotatedCsrf = fetchCsrfCookie(session);
        return new AuthSession(session, rotatedCsrf);
    }

    @Test
    void seededDashboardStatsAndPublicApisWork() throws Exception {
        mockMvc.perform(get("/api/dashboard/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fertilizerCount", greaterThanOrEqualTo(6)))
                .andExpect(jsonPath("$.pestControlCount", greaterThanOrEqualTo(6)))
                .andExpect(jsonPath("$.techniqueCount", greaterThanOrEqualTo(6)))
                .andExpect(jsonPath("$.cropCount", greaterThanOrEqualTo(8)))
                .andExpect(jsonPath("$.featuredCrops", not(empty())));

        mockMvc.perform(get("/api/fertilizers").param("category", "Liquid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(get("/api/crops").param("season", "Rabi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));

        mockMvc.perform(get("/api/search").param("q", "Neem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount", greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.fertilizers", not(empty())))
                .andExpect(jsonPath("$.pestControls", not(empty())));
    }

    @Test
    void csrfAndAuthenticationAreEnforced() throws Exception {
        Cookie csrf = fetchCsrfCookie(null);

        // Mutating request without CSRF token is rejected with 403
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"TestAdmin@2026"}
                                """))
                .andExpect(status().isForbidden());

        // Authenticated endpoints reject anonymous users with 401
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/fertilizers")
                        .cookie(csrf)
                        .header("X-XSRF-TOKEN", csrf.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/crops/1")
                        .cookie(csrf)
                        .header("X-XSRF-TOKEN", csrf.getValue()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCrudLifecycleWorksEndToEnd() throws Exception {
        AuthSession auth = loginAs("admin", "TestAdmin@2026", null);

        // Create fertilizer
        String createPayload = """
                {
                  "name": "Bone Meal Test Fertilizer",
                  "category": "Mineral",
                  "description": "Slow-release organic phosphorus source for flowering crops.",
                  "ingredients": "Steamed organic bone meal.",
                  "preparationMethod": "Finely grind and blend into topsoil before planting.",
                  "applicationRate": "100 kg per acre",
                  "benefits": "Encourages strong root development and steady flowering.",
                  "bestForCrops": "Tomato, Rose, Fruit Trees"
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/fertilizers")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Bone Meal Test Fertilizer"))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long fertId = created.get("id").asLong();

        // Duplicate name returns 409 Conflict
        mockMvc.perform(post("/api/fertilizers")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isConflict());

        // Validation failure returns 400 Bad Request
        mockMvc.perform(post("/api/fertilizers")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","category":"Liquid"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());

        // Update fertilizer
        String updatePayload = """
                {
                  "name": "Bone Meal Test Fertilizer",
                  "category": "Mineral",
                  "description": "Updated organic phosphorus source for strong roots.",
                  "ingredients": "Steamed organic bone meal.",
                  "preparationMethod": "Blend evenly with compost before sowing.",
                  "applicationRate": "120 kg per acre",
                  "benefits": "Strong roots and vibrant flowering.",
                  "bestForCrops": "Tomato, Chilli, Mango"
                }
                """;

        mockMvc.perform(put("/api/fertilizers/" + fertId)
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationRate").value("120 kg per acre"));

        // Create crop linked to the new fertilizer
        String cropPayload = """
                {
                  "cropName": "Test Brinjal",
                  "cropType": "Vegetable",
                  "season": "Kharif",
                  "soilType": "Well-drained loamy soil",
                  "waterRequirement": "Moderate drip irrigation",
                  "spacing": "60 x 60 cm",
                  "durationDays": 120,
                  "organicNutrientPlan": "Apply compost and bone meal before transplanting.",
                  "pestManagementTips": "Use neem oil spray weekly if borers appear.",
                  "harvestNotes": "Harvest glossy mature fruits every 3 days.",
                  "recommendedFertilizerId": %d
                }
                """.formatted(fertId);

        MvcResult cropResult = mockMvc.perform(post("/api/crops")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cropPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recommendedFertilizerId").value(fertId))
                .andExpect(jsonPath("$.recommendedFertilizerName").value("Bone Meal Test Fertilizer"))
                .andReturn();

        long cropId = objectMapper.readTree(cropResult.getResponse().getContentAsString()).get("id").asLong();

        // Deleting linked fertilizer safely nulls the crop's FK reference
        mockMvc.perform(delete("/api/fertilizers/" + fertId)
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/crops/" + cropId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recommendedFertilizerId").doesNotExist());

        // Cleanup test crop
        mockMvc.perform(delete("/api/crops/" + cropId)
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue()))
                .andExpect(status().isNoContent());

        // Logout invalidates session
        mockMvc.perform(post("/api/auth/logout")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/me").session(auth.session()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginRotatesSessionIdToPreventSessionFixation() throws Exception {
        MockHttpSession preLoginSession = new MockHttpSession();
        Cookie preCsrf = fetchCsrfCookie(preLoginSession);
        String preLoginId = preLoginSession.getId();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .session(preLoginSession)
                        .cookie(preCsrf)
                        .header("X-XSRF-TOKEN", preCsrf.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"TestAdmin@2026"}
                                """))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession postLoginSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(postLoginSession);
        assertNotEquals(preLoginId, postLoginSession.getId(),
                "Session ID must be rotated upon authentication to prevent session fixation.");

        // New rotated session is authenticated
        mockMvc.perform(get("/api/auth/me").session(postLoginSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void adminCanChangePasswordAndSessionRotates() throws Exception {
        AuthSession auth = loginAs("admin", "TestAdmin@2026", null);
        String sessionIdBeforeChange = auth.session().getId();

        // Wrong current password -> 401
        mockMvc.perform(post("/api/auth/change-password")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"WrongPassword!","newPassword":"NewStrongPass#2026","confirmPassword":"NewStrongPass#2026"}
                                """))
                .andExpect(status().isUnauthorized());

        // Mismatched confirmation -> 400
        mockMvc.perform(post("/api/auth/change-password")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"TestAdmin@2026","newPassword":"NewStrongPass#2026","confirmPassword":"DifferentPass#2026"}
                                """))
                .andExpect(status().isBadRequest());

        // Short new password -> 400
        mockMvc.perform(post("/api/auth/change-password")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"TestAdmin@2026","newPassword":"short","confirmPassword":"short"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.newPassword").exists());

        // Same password -> 400
        mockMvc.perform(post("/api/auth/change-password")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"TestAdmin@2026","newPassword":"TestAdmin@2026","confirmPassword":"TestAdmin@2026"}
                                """))
                .andExpect(status().isBadRequest());

        // Valid change -> 200 and session ID rotated
        MvcResult changeResult = mockMvc.perform(post("/api/auth/change-password")
                        .session(auth.session())
                        .cookie(auth.csrfCookie())
                        .header("X-XSRF-TOKEN", auth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"TestAdmin@2026","newPassword":"NewStrongPass#2026","confirmPassword":"NewStrongPass#2026"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password updated successfully."))
                .andReturn();

        MockHttpSession rotatedSession = (MockHttpSession) changeResult.getRequest().getSession(false);
        assertNotNull(rotatedSession);
        assertNotEquals(sessionIdBeforeChange, rotatedSession.getId(),
                "Session ID must rotate after password change.");

        // Old password no longer works
        Cookie freshCsrf = fetchCsrfCookie(null);
        mockMvc.perform(post("/api/auth/login")
                        .cookie(freshCsrf)
                        .header("X-XSRF-TOKEN", freshCsrf.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"TestAdmin@2026"}
                                """))
                .andExpect(status().isUnauthorized());

        // New password works
        AuthSession newAuth = loginAs("admin", "NewStrongPass#2026", null);

        // Restore original test password so suite remains repeatable
        mockMvc.perform(post("/api/auth/change-password")
                        .session(newAuth.session())
                        .cookie(newAuth.csrfCookie())
                        .header("X-XSRF-TOKEN", newAuth.csrfCookie().getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"NewStrongPass#2026","newPassword":"TestAdmin@2026","confirmPassword":"TestAdmin@2026"}
                                """))
                .andExpect(status().isOk());
    }
}
