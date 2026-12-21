import Field from './Field.jsx';
import { calculateAge } from '../utils/dates.js';

function PatientForm({ values, errors, onChange, onBlur }) {
  return (
    <fieldset>
      <legend>Patient</legend>
      <div className="grid">
        <Field
          id="patient-firstName"
          label="First name"
          value={values.firstName}
          onChange={(v) => onChange('firstName', v)}
          onBlur={() => onBlur('firstName')}
          error={errors['patient.firstName']}
        />
        <Field
          id="patient-lastName"
          label="Last name"
          value={values.lastName}
          onChange={(v) => onChange('lastName', v)}
          onBlur={() => onBlur('lastName')}
          error={errors['patient.lastName']}
        />
        <Field
          id="patient-dob"
          label="Date of birth"
          value={values.dob}
          onChange={(v) => onChange('dob', v)}
          onBlur={() => onBlur('dob')}
          error={errors['patient.dob']}
          placeholder="MM/DD/YYYY"
          maxLength={10}
        />
        <Field
          id="patient-age"
          label="Age"
          value={String(calculateAge(values.dob))}
          onChange={() => {}}
          readOnly
          placeholder="from date of birth"
        />
      </div>
    </fieldset>
  );
}

export default PatientForm;
