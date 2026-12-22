package com.healthcare.billing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** A specialty added only as a configuration line must work end to end. */
@SpringBootTest(properties = "billing.fees.DERMATOLOGY=600,850,1100")
@AutoConfigureMockMvc
class NewSpecialtyTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void isListedAndCanBeBilled() throws Exception {
        mockMvc.perform(get("/api/specialties"))
                .andExpect(jsonPath("$[?(@.specialty == 'DERMATOLOGY')].from20To29Years").value(850.00));

        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "patient":   { "firstName": "Ann", "lastName": "Lee", "dob": "1985-04-12" },
                          "insurance": { "bin": "610014", "pcn": "MEDDPROD", "memberId": "M123456" },
                          "doctor":    { "firstName": "Raj", "lastName": "Rao", "npi": "1234567893",
                                         "specialty": "DERMATOLOGY", "practiceStartDate": "2001-06-01" }
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consultationFee").value(850.00));
    }
}
