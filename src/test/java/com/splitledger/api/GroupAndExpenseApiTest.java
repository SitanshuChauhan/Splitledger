package com.splitledger.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

/**
 * MockMvc sends fake HTTP requests straight into Spring MVC (no real network),
 * so we test the whole path: JSON -> controller -> service -> database -> JSON.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class GroupAndExpenseApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void createGroupJoinItAndAddAnExpense() throws Exception {
        long asha = createUser("Asha", "asha@example.com");
        long ravi = createUser("Ravi", "ravi@example.com");

        MvcResult group = mvc.perform(post("/api/groups").header("X-User-Id", asha)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"name": "Goa trip"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.members.length()").value(1))
                .andReturn();
        long groupId = idOf(group);
        String inviteCode = JsonPath.read(group.getResponse().getContentAsString(), "$.inviteCode");

        mvc.perform(post("/api/groups/join").header("X-User-Id", ravi)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"inviteCode": "%s"}
                                """.formatted(inviteCode)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members.length()").value(2));

        mvc.perform(post("/api/groups/{groupId}/expenses", groupId).header("X-User-Id", asha)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"description": "Dinner", "amount": 100.00, "paidByUserId": %d,
                                 "splitType": "EQUAL", "shares": [{"userId": %d}, {"userId": %d}]}
                                """.formatted(asha, asha, ravi)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shares.length()").value(2))
                .andExpect(jsonPath("$.shares[0].amount").value(50.0));

        mvc.perform(get("/api/groups/{groupId}/expenses", groupId).header("X-User-Id", ravi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("Dinner"));
    }

    @Test
    void nonMemberGets403() throws Exception {
        long asha = createUser("Asha", "asha@example.com");
        long stranger = createUser("Stranger", "stranger@example.com");
        long groupId = createGroup(asha, "Flat");

        mvc.perform(get("/api/groups/{groupId}", groupId).header("X-User-Id", stranger))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("You are not a member of this group"));
    }

    @Test
    void missingFieldsGive400WithFieldErrors() throws Exception {
        long asha = createUser("Asha", "asha@example.com");
        long groupId = createGroup(asha, "Flat");

        mvc.perform(post("/api/groups/{groupId}/expenses", groupId).header("X-User-Id", asha)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"amount": 100.00, "paidByUserId": %d, "splitType": "EQUAL", "shares": [{"userId": %d}]}
                                """.formatted(asha, asha)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists());
    }

    @Test
    void percentagesThatDoNotAddUpGive400() throws Exception {
        long asha = createUser("Asha", "asha@example.com");
        long groupId = createGroup(asha, "Flat");

        mvc.perform(post("/api/groups/{groupId}/expenses", groupId).header("X-User-Id", asha)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"description": "Rent", "amount": 100.00, "paidByUserId": %d,
                                 "splitType": "PERCENTAGE", "shares": [{"userId": %d, "value": 90}]}
                                """.formatted(asha, asha)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateEmailGives409() throws Exception {
        createUser("Asha", "asha@example.com");

        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "Asha Again", "email": "ASHA@example.com"}
                        """))
                .andExpect(status().isConflict());
    }

    // ---------- helpers ----------

    private long createUser(String name, String email) throws Exception {
        MvcResult result = mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "%s", "email": "%s"}
                        """.formatted(name, email)))
                .andExpect(status().isCreated())
                .andReturn();
        return idOf(result);
    }

    private long createGroup(long userId, String name) throws Exception {
        MvcResult result = mvc.perform(post("/api/groups").header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"name": "%s"}
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn();
        return idOf(result);
    }

    private static long idOf(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
