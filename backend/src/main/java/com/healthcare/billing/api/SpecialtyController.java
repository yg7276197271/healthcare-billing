package com.healthcare.billing.api;

import com.healthcare.billing.api.dto.SpecialtyFees;
import com.healthcare.billing.domain.calc.ExperienceBand;
import com.healthcare.billing.domain.calc.FeeSchedule;
import com.healthcare.billing.domain.model.Specialty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/specialties")
public class SpecialtyController {

    private final FeeSchedule feeSchedule;

    public SpecialtyController(FeeSchedule feeSchedule) {
        this.feeSchedule = feeSchedule;
    }

    @GetMapping
    public List<SpecialtyFees> list() {
        return Arrays.stream(Specialty.values())
                .map(s -> new SpecialtyFees(
                        s.name(),
                        feeSchedule.feeFor(s, ExperienceBand.UNDER_20_YEARS),
                        feeSchedule.feeFor(s, ExperienceBand.FROM_20_TO_29_YEARS),
                        feeSchedule.feeFor(s, ExperienceBand.FROM_30_YEARS)))
                .toList();
    }
}
