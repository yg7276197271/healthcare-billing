# Healthcare Billing System

A small full-stack app that bills a doctor's consultation. You enter the patient, their insurance and the doctor, and it shows an itemised bill: consultation fee, loyalty discount, GST, total, the part the insurer pays and the part the patient pays (co-pay).

- **Backend:** Java 17, Spring Boot 3, Maven
- **Frontend:** React (JavaScript) with Vite
- **Storage:** in memory, no database

The brief asks for Kotlin (Linx uses Kotlin with Micronaut). I wrote the backend in Java 17 with Spring Boot instead. The billing rules under `domain/` use no framework code, so they would move to Kotlin and Micronaut without changing the design.

## How the bill is worked out

1. **Fee** comes from the doctor's specialty and years of experience:

   | Specialty | Under 20 yrs | 20 to 29 yrs | 30+ yrs |
   |---|---|---|---|
   | Ortho | $800 | $1000 | $1500 |
   | Cardio | $1000 | $1500 | $2000 |
   | Neuro (my assumption) | $900 | $1200 | $1700 |
   | Pediatrics (my assumption) | $500 | $700 | $900 |

   The fees are configuration, in `backend/src/main/resources/application.properties`. A new specialty is one line (under 20, 20 to 29, 30+ years) and a restart:

   ```properties
   billing.fees.DERMATOLOGY=600,850,1100
   ```

2. **Discount** is n% if the patient has n earlier appointments with status `COMPLETE`, capped at 10%. It is applied before tax.
3. **GST** is 12% of the discounted fee.
4. **Total** = discounted fee + GST.
5. **Insurance** pays 90% of the total. The patient pays the rest (co-pay).

Example: Ortho doctor with 25 years of practice, patient with 3 earlier completed visits.

```
fee 1000.00 -> discount 3% = 30.00 -> 970.00 -> GST 116.40 -> total 1086.40
insurance 977.76 + co-pay 108.64
```

## Assumptions

- The patient already has valid insurance and the insurer covers the consultation (as stated in the brief).
- **GST is charged on the discounted fee**, because the brief says discounts come before tax.
- **Experience bands:** under 20 years, 20 to 29 years, and 30 or more. Exactly 30 years falls in "30+". Experience is the number of completed years from the practice start date to today.
- **Rounding:** all money uses `BigDecimal`, 2 decimals, `HALF_UP`. The insurance amount is rounded and the co-pay is `total - insurance`, so the two always add up to the total to the cent.
- **Who is "the same patient":** the brief has no patient ID, so I use the insurance **Member ID** (case-insensitive) to find a patient's earlier visits.
- **Only `COMPLETE` appointments count** towards the discount. Calculating a bill does not change anything. A visit is recorded as `COMPLETE` only when you press **Complete billing**, so the discount applies from the next bill.
- **Age** is calculated from the date of birth. The screen shows it read-only and the backend works it out again itself.
- The data lives in memory, so it resets when the backend restarts. The brief says to prove the behaviour with unit tests and no database.
- No login, because the brief does not ask for it. The listing pages were skipped, as allowed.

## Running it

You need **JDK 17** and **Node 20.19+ or 22.12+** (Vite 8 needs it). Maven is not needed, the project includes the Maven wrapper.

Check Java first: `java -version` should say 17.

### Backend (port 8081)

```
cd backend
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

I use port 8081 because 8080 was already taken on my machine. You can change it in `backend/src/main/resources/application.properties` (and in `frontend/vite.config.js`, which proxies `/api` to it).

### Frontend (port 5173)

```
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The Vite dev server forwards `/api` calls to the backend, so start the backend first.

### Tests

```
cd backend
./mvnw test
```

The unit tests cover the backend and need no database and no network.

## API

Dates are ISO (`yyyy-MM-dd`) in the API. The screen uses MM/DD/YYYY and converts.

| Method | Path | What it does |
|---|---|---|
| GET | `/api/specialties` | Fee table, used to fill the specialty dropdown |
| POST | `/api/bills/preview` | Validates and calculates the bill. Saves nothing. |
| POST | `/api/bills` | Same, and records the consultation as `COMPLETE`. Returns 201. |

Try it (the sample request is in `samples/bill-request.json`):

```
curl -X POST http://localhost:8081/api/bills/preview -H "Content-Type: application/json" -d @samples/bill-request.json
```

Response:

```json
{
  "appointmentId": null,
  "patientAge": 41,
  "doctorExperienceYears": 25,
  "priorCompletedVisits": 0,
  "consultationFee": 1000.00,
  "discountPercent": 0,
  "discountAmount": 0.00,
  "taxableAmount": 1000.00,
  "gstPercent": 12,
  "gstAmount": 120.00,
  "totalAmount": 1120.00,
  "insuranceAmount": 1008.00,
  "copayAmount": 112.00
}
```

(Age and experience depend on today's date.) Post the same request to `/api/bills` and then to `/api/bills/preview` again, and the discount becomes 1%.

Bad input returns 400 with the field name:

```json
{ "errors": [ { "field": "doctor.npi", "message": "must be exactly 10 digits" } ] }
```

### Validation rules

| Field | Rule |
|---|---|
| Names | required, at most 50 characters |
| Date of birth | real date, not in the future, not more than 120 years ago |
| BIN | exactly 6 digits |
| PCN | 1 to 10 letters or digits |
| Member ID | 1 to 20 letters or digits |
| NPI | exactly 10 digits |
| Specialty | must be one in the fee table |
| Practice start date | real date, not in the future |

## Code layout

```
backend/src/main/java/com/healthcare/billing/
  api/          controllers, request/response objects, error handler
  service/      BillingService: preview and complete billing
  domain/
    model/      Patient, Doctor, Insurance, Bill, Appointment (records) and enums
    calc/       FeeSchedule, DiscountPolicy, TaxPolicy, CoveragePolicy, BillCalculator, Money
    validation/ input rules
  repository/   AppointmentRepository (interface) and the in-memory version
  config/       wiring of the beans and the business numbers (12%, 90%, 10%)

frontend/src/
  App.jsx       state and the calculate / complete flow
  api/          the only place that calls fetch
  components/   Patient, Insurance and Doctor forms, bill summary, Field
  utils/        date conversion, age, money formatting
```

## Design notes

- **The rules are plain Java.** Everything under `domain/` has no Spring imports, so it is tested by just creating the objects. Spring only does the wiring (`BillingConfig`) and the HTTP.
- **`CoveragePolicy` is an interface.** The insurer/patient split is the rule most likely to change per insurance plan, so `PercentageCoveragePolicy` (90/10) is one implementation. Discount and tax are simple classes with a configurable rate. I would turn them into interfaces only when a second variant shows up.
- **The repository is an interface.** The service only knows `AppointmentRepository`. To use a database, add another implementation, nothing else changes.
- **Time is injected.** The service takes a `Clock`, so tests fix "today" and age and experience never change under them.
- **Validation lives in one place** (`BillingRequestValidator`) and reports every bad field at once. The UI only repeats the quick checks.
- **Tests:** plain JUnit for the rules, including the edge cases (19/20/29/30 years, 0 to 14 earlier visits, rounding), Mockito for the service (checks that preview never saves and complete does), and MockMvc for the HTTP layer through the real service and repository.

## What I would add with more time

- A real database (JPA or JDBC repository, one `appointment` table), with a transaction around "count earlier visits and save".
- A real patient ID and doctor records instead of using the Member ID.
- Protection against a double click on Complete billing (an idempotency key).
- Login and roles, HTTPS, and an audit log, since this is health data.
- Per-plan insurance percentages.
- A listing page for past bills.
