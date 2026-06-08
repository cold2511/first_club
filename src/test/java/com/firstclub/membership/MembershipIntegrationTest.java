package com.firstclub.membership;

import com.firstclub.membership.domain.enums.PlanCode;
import com.firstclub.membership.domain.enums.TierCode;
import com.firstclub.membership.domain.enums.UserCohort;
import com.firstclub.membership.dto.request.ChangeTierRequest;
import com.firstclub.membership.dto.request.CreateUserRequest;
import com.firstclub.membership.dto.request.PlaceOrderRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MembershipIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldExposePlansAndTiers() throws Exception {
        mockMvc.perform(get("/api/v1/membership/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].code").value("MONTHLY"));

        mockMvc.perform(get("/api/v1/membership/tiers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[2].code").value("PLATINUM"));
    }

    @Test
    void shouldSubscribeUpgradeDowngradeAndCancel() throws Exception {
        String userId = "test-user-flow";

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"externalId":"%s","name":"Test User","cohort":"LOYAL"}
                                """.formatted(userId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/users/{userId}/membership/subscribe", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planCode":"MONTHLY","tierCode":"SILVER"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.planCode").value("MONTHLY"))
                .andExpect(jsonPath("$.tierCode").value("SILVER"));

        for (int i = 1; i <= 5; i++) {
            mockMvc.perform(post("/api/v1/users/{userId}/orders", userId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"orderReference":"ORD-%s-%d","amount":500.00}
                                    """.formatted(userId, i)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/v1/users/{userId}/membership/status", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasActiveMembership").value(true))
                .andExpect(jsonPath("$.tierCode").value("GOLD"))
                .andExpect(jsonPath("$.daysRemaining").value(greaterThanOrEqualTo(29)));

        mockMvc.perform(put("/api/v1/users/{userId}/membership/downgrade", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tierCode":"SILVER"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tierCode").value("SILVER"));

        mockMvc.perform(put("/api/v1/users/{userId}/membership/upgrade", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tierCode":"GOLD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tierCode").value("GOLD"));

        mockMvc.perform(delete("/api/v1/users/{userId}/membership", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Membership cancelled successfully"));

        mockMvc.perform(get("/api/v1/users/{userId}/membership/status", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasActiveMembership").value(false));
    }

    @Test
    void shouldAutoUpgradeTierAfterOrders() throws Exception {
        String userId = "test-user-orders";

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"externalId":"%s","name":"Order User","cohort":"LOYAL"}
                                """.formatted(userId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/users/{userId}/membership/subscribe", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planCode":"YEARLY","tierCode":"SILVER"}
                                """))
                .andExpect(status().isCreated());

        for (int i = 1; i <= 5; i++) {
            mockMvc.perform(post("/api/v1/users/{userId}/orders", userId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"orderReference":"ORD-%s-%d","amount":500.00}
                                    """.formatted(userId, i)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/api/v1/users/{userId}/orders", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderReference":"ORD-%s-big","amount":2000.00}
                                """.formatted(userId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/users/{userId}/membership/status", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tierCode").value("GOLD"))
                .andExpect(jsonPath("$.eligibleTier").value("GOLD"));
    }
}
