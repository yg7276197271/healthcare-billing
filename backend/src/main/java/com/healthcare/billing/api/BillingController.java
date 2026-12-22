package com.healthcare.billing.api;

import com.healthcare.billing.api.dto.BillRequest;
import com.healthcare.billing.api.dto.BillResponse;
import com.healthcare.billing.domain.model.Doctor;
import com.healthcare.billing.domain.model.Insurance;
import com.healthcare.billing.domain.model.Patient;
import com.healthcare.billing.service.BillingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bills")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping("/preview")
    public BillResponse preview(@Valid @RequestBody BillRequest request) {
        return BillResponse.from(billingService.preview(patient(request), insurance(request), doctor(request)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponse complete(@Valid @RequestBody BillRequest request) {
        return BillResponse.from(billingService.completeBilling(patient(request), insurance(request), doctor(request)));
    }

    private Patient patient(BillRequest request) {
        BillRequest.PatientDto p = request.patient();
        return new Patient(p.firstName(), p.lastName(), p.dob());
    }

    private Insurance insurance(BillRequest request) {
        BillRequest.InsuranceDto i = request.insurance();
        return new Insurance(i.bin(), i.pcn(), i.memberId());
    }

    private Doctor doctor(BillRequest request) {
        BillRequest.DoctorDto d = request.doctor();
        return new Doctor(d.firstName(), d.lastName(), d.npi(), d.specialty(), d.practiceStartDate());
    }
}
