package com.healthcare.billing;

import com.healthcare.billing.domain.calc.FeeSchedule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BillingApplicationTests {

    @Autowired
    private FeeSchedule feeSchedule;

    @Test
    void loadsTheFeeTableFromApplicationPropertiesInFileOrder() {
        assertThat(feeSchedule.specialties()).containsExactly("ORTHO", "CARDIO", "NEURO", "PEDIATRICS");
        assertThat(feeSchedule.feeFor("ORTHO", 25)).isEqualByComparingTo("1000");
        assertThat(feeSchedule.feeFor("CARDIO", 30)).isEqualByComparingTo("2000");
    }
}
