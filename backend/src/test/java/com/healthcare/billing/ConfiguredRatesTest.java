package com.healthcare.billing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ConfiguredRatesTest {

    @Autowired
    private MockMvc mockMvc;

    private static String request(String memberId) {
        return """
                {
                  "patient":   { "firstName": "Ann", "lastName": "Lee", "dob": "1985-04-12" },
                  "insurance": { "bin": "610014", "pcn": "MEDDPROD", "memberId": "%s" },
                  "doctor":    { "firstName": "Raj", "lastName": "Rao", "npi": "1234567893",
                                 "specialty": "ORTHO", "practiceStartDate": "%s" }
                }
                """.formatted(memberId, LocalDate.now().minusYears(25));
    }

    @Test
    void usesTwelvePercentGstAndNinetyPercentInsurance() throws Exception {
        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(request("RATES1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consultationFee").value(1000.00))
                .andExpect(jsonPath("$.gstAmount").value(120.00))
                .andExpect(jsonPath("$.totalAmount").value(1120.00))
                .andExpect(jsonPath("$.insuranceAmount").value(1008.00))
                .andExpect(jsonPath("$.copayAmount").value(112.00));
    }

    @Test
    void capsTheDiscountAtTenPercent() throws Exception {
        for (int i = 0; i < 11; i++) {
            mockMvc.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(request("RATES2")))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(request("RATES2")))
                .andExpect(jsonPath("$.priorCompletedVisits").value(11))
                .andExpect(jsonPath("$.discountPercent").value(10));
    }
}
