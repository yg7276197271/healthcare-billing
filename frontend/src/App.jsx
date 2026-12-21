import { useRef, useState } from 'react';
import { ApiError, completeBilling, previewBill } from './api/billingApi.js';
import BillSummary from './components/BillSummary.jsx';
import DoctorForm from './components/DoctorForm.jsx';
import InsuranceForm from './components/InsuranceForm.jsx';
import PatientForm from './components/PatientForm.jsx';
import useSpecialties from './hooks/useSpecialties.js';
import { usToIso } from './utils/dates.js';
import { checkField, checkForm, FIELD_ORDER } from './utils/validation.js';

const emptyForm = {
  patient: { firstName: '', lastName: '', dob: '' },
  insurance: { bin: '', pcn: '', memberId: '' },
  doctor: { firstName: '', lastName: '', npi: '', specialty: '', practiceStartDate: '' },
};

// The API expects ISO dates, the form holds US dates.
function toRequest(form) {
  return {
    patient: { ...form.patient, dob: usToIso(form.patient.dob) },
    insurance: form.insurance,
    doctor: {
      ...form.doctor,
      practiceStartDate: usToIso(form.doctor.practiceStartDate),
    },
  };
}

function withoutKey(object, key) {
  const { [key]: removed, ...rest } = object;
  return rest;
}

function toFieldErrors(apiErrors) {
  const byField = {};
  apiErrors.forEach((e) => {
    byField[e.field] = e.message;
  });
  return byField;
}

function App() {
  const [form, setForm] = useState(emptyForm);
  const { specialties, error: specialtiesError } = useSpecialties();
  const [bill, setBill] = useState(null);
  const [completedId, setCompletedId] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);
  const formRef = useRef(null); // lets us move the cursor to the first field with a problem

  function updateSection(section, name, value) {
    setForm((current) => ({ ...current, [section]: { ...current[section], [name]: value } }));
    // Editing a field clears its old error; it is checked again when the user leaves it.
    setFieldErrors((current) => withoutKey(current, `${section}.${name}`));
    // The bill on screen belongs to the old values, so drop it.
    setBill(null);
    setCompletedId(null);
  }

  // Check one field when the user leaves it. Empty fields are left alone until submit, so
  // tabbing through the form doesn't fill it with "is required" messages.
  function handleBlur(section, name) {
    const path = `${section}.${name}`;
    if (form[section][name] === '') {
      return;
    }
    const problem = checkField(path, form);
    setFieldErrors((current) => (problem ? { ...current, [path]: problem } : withoutKey(current, path)));
  }

  // Puts the cursor in the first invalid field, in page order. Field ids look like "doctor-npi".
  function focusFirstInvalid(errors) {
    const firstPath = FIELD_ORDER.find((path) => errors[path]);
    if (firstPath) {
      formRef.current.querySelector(`#${firstPath.replace('.', '-')}`)?.focus();
    }
  }

  function clearAll() {
    setForm(emptyForm);
    setBill(null);
    setCompletedId(null);
    setFieldErrors({});
    setMessage('');
  }

  // Runs one API call and puts any error on screen. Returns the result, or null if it failed.
  async function callApi(apiCall) {
    setMessage('');
    setFieldErrors({});
    const localErrors = checkForm(form);
    if (Object.keys(localErrors).length > 0) {
      setFieldErrors(localErrors);
      focusFirstInvalid(localErrors);
      return null;
    }

    setLoading(true);
    try {
      return await apiCall(toRequest(form));
    } catch (error) {
      if (error instanceof ApiError) {
        const errors = toFieldErrors(error.errors);
        setFieldErrors(errors);
        focusFirstInvalid(errors);
        if (errors.body) {
          setMessage(errors.body);
        }
      } else {
        setMessage('Cannot reach the server. Is the backend running?');
      }
      return null;
    } finally {
      setLoading(false);
    }
  }

  async function handleCalculate(event) {
    event.preventDefault();
    const result = await callApi(previewBill);
    if (result) {
      setBill(result);
      setCompletedId(null);
    }
  }

  async function handleComplete() {
    const result = await callApi(completeBilling);
    if (result) {
      setBill(result);
      setCompletedId(result.appointmentId);
    }
  }

  return (
    <main>
      <h1>Healthcare Billing</h1>

      <form ref={formRef} onSubmit={handleCalculate} noValidate>
        <PatientForm
          values={form.patient}
          errors={fieldErrors}
          onChange={(name, value) => updateSection('patient', name, value)}
          onBlur={(name) => handleBlur('patient', name)}
        />
        <InsuranceForm
          values={form.insurance}
          errors={fieldErrors}
          onChange={(name, value) => updateSection('insurance', name, value)}
          onBlur={(name) => handleBlur('insurance', name)}
        />
        <DoctorForm
          values={form.doctor}
          errors={fieldErrors}
          specialties={specialties}
          onChange={(name, value) => updateSection('doctor', name, value)}
          onBlur={(name) => handleBlur('doctor', name)}
        />

        {(message || specialtiesError) && (
          <p className="banner error">{message || specialtiesError}</p>
        )}

        <div className="actions">
          <button type="submit" disabled={loading}>
            {loading ? 'Working...' : 'Calculate bill'}
          </button>
          <button type="button" className="secondary" onClick={clearAll} disabled={loading}>
            Clear
          </button>
        </div>
      </form>

      {bill && <BillSummary bill={bill} />}

      {bill && (
        <div className="actions">
          <button type="button" onClick={handleComplete} disabled={loading || completedId !== null}>
            Complete billing
          </button>
        </div>
      )}

      {completedId && (
        <p className="banner success">
          Billing completed (appointment {completedId.slice(0, 8)}). Press "Calculate bill" again to
          see the loyalty discount on the next visit.
        </p>
      )}
    </main>
  );
}

export default App;
