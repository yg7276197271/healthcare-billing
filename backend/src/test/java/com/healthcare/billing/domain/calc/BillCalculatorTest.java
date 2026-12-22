package com.healthcare.billing.domain.calc;

import com.healthcare.billing.domain.model.Bill;
import com.healthcare.billing.domain.model.Specialty;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BillCalculatorTest {

    private final BillCalculator calculator = new BillCalculator(
            FeeSchedule.standard(),
            new DiscountPolicy(10),
            new TaxPolicy(new BigDecimal("12")),
            new PercentageCoveragePolicy(new BigDecimal("90")));

    @Test
    void orthoDoctorWith25YearsAndThreeEarlierVisits() {
        Bill bill = calculator.calculate(Specialty.ORTHO, 25, 3);

        assertThat(bill.consultationFee().toPlainString()).isEqualTo("1000.00");
        assertThat(bill.discountPercent()).isEqualTo(3);
        assertThat(bill.discountAmount().toPlainString()).isEqualTo("30.00");
        assertThat(bill.taxableAmount().toPlainString()).isEqualTo("970.00");
        assertThat(bill.gstAmount().toPlainString()).isEqualTo("116.40");
        assertThat(bill.totalAmount().toPlainString()).isEqualTo("1086.40");
        assertThat(bill.insuranceAmount().toPlainString()).isEqualTo("977.76");
        assertThat(bill.copayAmount().toPlainString()).isEqualTo("108.64");
    }

    @Test
    void firstVisitHasNoDiscount() {
        Bill bill = calculator.calculate(Specialty.CARDIO, 10, 0);

        assertThat(bill.discountPercent()).isZero();
        assertThat(bill.discountAmount().toPlainString()).isEqualTo("0.00");
        assertThat(bill.taxableAmount().toPlainString()).isEqualTo("1000.00");
        assertThat(bill.gstAmount().toPlainString()).isEqualTo("120.00");
        assertThat(bill.totalAmount().toPlainString()).isEqualTo("1120.00");
    }

    @Test
    void discountIsCappedAtTenPercent() {
        Bill bill = calculator.calculate(Specialty.CARDIO, 30, 14);

        assertThat(bill.consultationFee().toPlainString()).isEqualTo("2000.00");
        assertThat(bill.discountPercent()).isEqualTo(10);
        assertThat(bill.discountAmount().toPlainString()).isEqualTo("200.00");
        assertThat(bill.taxableAmount().toPlainString()).isEqualTo("1800.00");
        assertThat(bill.gstAmount().toPlainString()).isEqualTo("216.00");
        assertThat(bill.totalAmount().toPlainString()).isEqualTo("2016.00");
        assertThat(bill.insuranceAmount().toPlainString()).isEqualTo("1814.40");
        assertThat(bill.copayAmount().toPlainString()).isEqualTo("201.60");
    }

    @Test
    void taxIsChargedOnTheDiscountedFeeNotTheFullFee() {
        Bill bill = calculator.calculate(Specialty.ORTHO, 5, 5);

        // fee 800, 5% off = 40, taxable 760, GST 12% of 760 = 91.20 (not 12% of 800 = 96.00)
        assertThat(bill.gstAmount().toPlainString()).isEqualTo("91.20");
    }

    @Test
    void insurancePlusCopayAlwaysEqualsTotal() {
        for (Specialty specialty : Specialty.values()) {
            for (int years : new int[]{0, 19, 20, 29, 30}) {
                for (int visits : new int[]{0, 1, 7, 10, 25}) {
                    Bill bill = calculator.calculate(specialty, years, visits);

                    assertThat(bill.insuranceAmount().add(bill.copayAmount()))
                            .isEqualByComparingTo(bill.totalAmount());
                }
            }
        }
    }
}
