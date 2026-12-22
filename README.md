# Healthcare Billing

Bills a doctor's consultation. Enter the patient, their insurance and the doctor, and you get the fee, loyalty discount, GST, total, and how much the insurer and the patient pay.

- Backend: Java 17, Spring Boot 3, Maven (port 8081)
- Frontend: React + Vite (port 5173)
- No database, data is kept in memory

The brief asks for Kotlin. I used Java and Spring Boot because that's what I know best. The billing logic in `domain/` has no framework code, so moving it to Kotlin/Micronaut wouldn't change the design.

## Running it

Needs JDK 17 and Node 20.19+ (Vite 8 won't run on older Node).

```
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

```
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Start the backend first, since Vite forwards `/api` to it.

Tests: `cd backend && ./mvnw test`

## How the bill works

| Specialty | < 20 yrs | 20-29 yrs | 30+ yrs |
|---|---|---|---|
| Ortho | 800 | 1000 | 1500 |
| Cardio | 1000 | 1500 | 2000 |
| Neuro (assumed) | 900 | 1200 | 1700 |
| Pediatrics (assumed) | 500 | 700 | 900 |

1. Discount: 1% per earlier COMPLETE visit, max 10%
2. GST: 12% on the fee after discount
3. Insurance pays 90% of the total, the patient pays the rest

Ortho, 25 years experience, 3 earlier visits:
`1000 - 3% = 970 -> + GST 116.40 = 1086.40 -> insurance 977.76, co-pay 108.64`

Fees live in `application.properties`, so adding a specialty is one line plus a restart:
`billing.fees.DERMATOLOGY=600,850,1100`

## Assumptions

- The brief has no patient ID, so I use the insurance Member ID to find earlier visits.
- "Calculate bill" saves nothing. "Complete billing" saves the visit as COMPLETE, so the discount shows up on the next bill.
- Exactly 30 years of practice counts as 30+.
- Money is BigDecimal, 2 decimals, rounded half up. Co-pay is total minus insurance, so they always add up.
- No login, and no listing pages (the brief allows skipping them).

## API

| | | |
|---|---|---|
| GET | `/api/specialties` | fee table for the dropdown |
| POST | `/api/bills/preview` | calculate only |
| POST | `/api/bills` | calculate and save the visit (201) |

```
curl -X POST http://localhost:8081/api/bills/preview -H "Content-Type: application/json" -d @samples/bill-request.json
```

Bad input gives a 400 listing each field:
`{ "errors": [ { "field": "doctor.npi", "message": "must be exactly 10 digits" } ] }`

## Code

```
backend/.../billing/
  api/         controllers, DTOs, error handler
  service/     BillingService
  domain/      models, calculation, validation (plain Java)
  repository/  AppointmentRepository + in-memory version
  config/      bean wiring, GST/insurance/discount numbers
frontend/src/
  App.jsx, components/, api/, utils/, hooks/
```

`CoveragePolicy` and `AppointmentRepository` are interfaces, since the insurance split and the storage are the parts most likely to change. The service takes a `Clock` so tests can fix today's date.

## With more time

- A real database, with a transaction around counting visits and saving
- A proper patient ID instead of the Member ID
- Stop double submits on Complete billing
- Login, audit log, HTTPS
