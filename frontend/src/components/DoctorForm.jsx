import Field from './Field.jsx';

const digitsOnly = (text) => text.replace(/\D/g, '');

function DoctorForm({ values, errors, specialties, onChange, onBlur }) {
  return (
    <fieldset>
      <legend>Doctor</legend>
      <div className="grid">
        <Field
          id="doctor-firstName"
          label="First name"
          value={values.firstName}
          onChange={(v) => onChange('firstName', v)}
          onBlur={() => onBlur('firstName')}
          error={errors['doctor.firstName']}
        />
        <Field
          id="doctor-lastName"
          label="Last name"
          value={values.lastName}
          onChange={(v) => onChange('lastName', v)}
          onBlur={() => onBlur('lastName')}
          error={errors['doctor.lastName']}
        />
        <Field
          id="doctor-npi"
          label="NPI No."
          value={values.npi}
          onChange={(v) => onChange('npi', digitsOnly(v))}
          onBlur={() => onBlur('npi')}
          error={errors['doctor.npi']}
          placeholder="10 digits"
          maxLength={10}
        />

        <div className={errors['doctor.specialty'] ? 'field has-error' : 'field'}>
          <label htmlFor="doctor-specialty">Specialty</label>
          <select
            id="doctor-specialty"
            value={values.specialty}
            onChange={(event) => onChange('specialty', event.target.value)}
          >
            <option value="">Select...</option>
            {specialties.map((s) => (
              <option key={s.specialty} value={s.specialty}>
                {s.specialty}
              </option>
            ))}
          </select>
          {errors['doctor.specialty'] && (
            <span className="error-text">{errors['doctor.specialty']}</span>
          )}
        </div>

        <Field
          id="doctor-practiceStartDate"
          label="Practice start date"
          value={values.practiceStartDate}
          onChange={(v) => onChange('practiceStartDate', v)}
          onBlur={() => onBlur('practiceStartDate')}
          error={errors['doctor.practiceStartDate']}
          placeholder="MM/DD/YYYY"
          maxLength={10}
        />
      </div>
    </fieldset>
  );
}

export default DoctorForm;
