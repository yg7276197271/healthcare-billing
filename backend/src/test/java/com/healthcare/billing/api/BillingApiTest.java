package com.healthcare.billing.api;

import com.healthcare.billing.domain.calc.BillCalculator;
import com.healthcare.billing.domain.calc.DiscountPolicy;
import com.healthcare.billing.domain.calc.FeeSchedule;
import com.healthcare.billing.domain.calc.PercentageCoveragePolicy;
import com.healthcare.billing.domain.calc.TaxPolicy;
import com.healthcare.billing.domain.validation.BillingRequestValidator;
import com.healthcare.billing.repository.InMemoryAppointmentRepository;
import com.healthcare.billing.service.BillingService;
import com.healthcare.billing.domain.calc.TestFees;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Locale;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the real controllers, service, calculator and in-memory repository over fake HTTP.
 * No Spring context, no database, no network.
 */
class BillingApiTest {

    private static final String VALID_REQUEST = """
            {
              "patient":   { "firstName": "Ann", "lastName": "Lee", "dob": "1985-04-12" },
              "insurance": { "bin": "610014", "pcn": "MEDDPROD", "memberId": "M123456" },
              "doctor":    { "firstName": "Raj", "lastName": "Rao", "npi": "1234567893",
                             "specialty": "ORTHO", "practiceStartDate": "2001-06-01" }
            }
            """;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-15T10:00:00Z"), ZoneOffset.UTC);
        FeeSchedule feeSchedule = TestFees.standard();
        BillCalculator calculator = new BillCalculator(
                feeSchedule,
                new DiscountPolicy(10),
                new TaxPolicy(new BigDecimal("12")),
                new PercentageCoveragePolicy(new BigDecimal("90")));
        BillingService service = new BillingService(
                new InMemoryAppointmentRepository(), calculator, new BillingRequestValidator(TestFees.standard()), clock);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new BillingController(service), new SpecialtyController(feeSchedule))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void previewReturnsTheItemisedBill() throws Exception {
        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consultationFee").value(1000.00))
                .andExpect(jsonPath("$.discountPercent").value(0))
                .andExpect(jsonPath("$.gstAmount").value(120.00))
                .andExpect(jsonPath("$.totalAmount").value(1120.00))
                .andExpect(jsonPath("$.insuranceAmount").value(1008.00))
                .andExpect(jsonPath("$.copayAmount").value(112.00))
                .andExpect(jsonPath("$.patientAge").value(41))
                .andExpect(jsonPath("$.doctorExperienceYears").value(25))
                .andExpect(jsonPath("$.appointmentId").doesNotExist());
    }

    @Test
    void completingABillMakesTheNextBillCheaper() throws Exception {
        mockMvc.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.appointmentId").isNotEmpty())
                .andExpect(jsonPath("$.discountPercent").value(0));

        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priorCompletedVisits").value(1))
                .andExpect(jsonPath("$.discountPercent").value(1))
                .andExpect(jsonPath("$.discountAmount").value(10.00));
    }

    @Test
    void previewNeverChangesTheDiscount() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                    .andExpect(jsonPath("$.discountPercent").value(0));
        }
    }

    @Test
    void invalidNpiGivesA400WithTheFieldName() throws Exception {
        String badNpi = VALID_REQUEST.replace("1234567893", "1234567890");

        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(badNpi))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("doctor.npi"));
    }

    @Test
    void wrongDateFormatGivesA400OnThatField() throws Exception {
        String usDate = VALID_REQUEST.replace("1985-04-12", "04/12/1985");

        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(usDate))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("patient.dob"));
    }

    @Test
    void unknownSpecialtyGivesA400() throws Exception {
        String unknown = VALID_REQUEST.replace("ORTHO", "ASTROLOGY");

        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(unknown))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("doctor.specialty"));
    }

    @Test
    void brokenJsonGivesA400() throws Exception {
        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("body"));
    }

    @Test
    void wrongMethodUsesTheSameErrorShape() throws Exception {
        mockMvc.perform(get("/api/bills/preview"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.errors[0].field").value("request"));
    }

    @Test
    void wrongContentTypeUsesTheSameErrorShape() throws Exception {
        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.errors[0].field").value("request"));
    }

    @Test
    void memberIdMatchingDoesNotDependOnTheServerLocale() throws Exception {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR")); // Turkish upper-cases "i" differently
        try {
            String lower = VALID_REQUEST.replace("M123456", "mi123");
            String upper = VALID_REQUEST.replace("M123456", "MI123");
            mockMvc.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(lower))
                    .andExpect(status().isCreated());
            mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(upper))
                    .andExpect(jsonPath("$.priorCompletedVisits").value(1));
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void missingDoctorBlockGivesA400() throws Exception {
        String noDoctor = """
                {
                  "patient":   { "firstName": "Ann", "lastName": "Lee", "dob": "1985-04-12" },
                  "insurance": { "bin": "610014", "pcn": "MEDDPROD", "memberId": "M123456" }
                }
                """;

        mockMvc.perform(post("/api/bills/preview").contentType(MediaType.APPLICATION_JSON).content(noDoctor))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("doctor"));
    }

    @Test
    void specialtiesEndpointListsTheFeeTable() throws Exception {
        mockMvc.perform(get("/api/specialties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].specialty").value("ORTHO"))
                .andExpect(jsonPath("$[0].under20Years").value(800.00))
                .andExpect(jsonPath("$[0].from20To29Years").value(1000.00))
                .andExpect(jsonPath("$[0].from30Years").value(1500.00));
    }
}
