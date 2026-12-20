import { useEffect, useState } from 'react';
import { ApiError, completeBilling, getSpecialties, previewBill } from './api/billingApi.js';
import BillSummary from './components/BillSummary.jsx';
import DoctorForm from './components/DoctorForm.jsx';
import InsuranceForm from './components/InsuranceForm.jsx';
import PatientForm from './components/PatientForm.jsx';
import { usToIso } from './utils/dates.js';

const emptyForm = {
  patient: { firstName: '', lastName: '', dob: '' },
  insurance: { bin: '', pcn: '', memberId: '' },
  doctor: { firstName: '', lastName: '', npi: '', specialty: '', practiceStartDate: '' },
};

// The cheap checks only. The server repeats them and also checks the rest (NPI checksum, future dates...).
function checkForm(form) {
  const errors = {};
  const required = (path, value) => {
    if (!value.trim()) {
      errors[path] = 'is required';
    }
  };
  required('patient.firstName', form.patient.firstName);
  required('patient.lastName', form.patient.lastName);
  required('insurance.bin', form.insurance.bin);
  required('insurance.pcn', form.insurance.pcn);
  required('insurance.memberId', form.insurance.memberId);
  required('doctor.firstName', form.doctor.firstName);
  required('doctor.lastName', form.doctor.lastName);
  required('doctor.npi', form.doctor.npi);
  required('doctor.specialty', form.doctor.specialty);

  if (!errors['patient.dob'] && !usToIso(form.patient.dob)) {
    errors['patient.dob'] = 'must be a valid date as MM/DD/YYYY';
  }
  if (!usToIso(form.doctor.practiceStartDate)) {
    errors['doctor.practiceStartDate'] = 'must be a valid date as MM/DD/YYYY';
  }
  return errors;
}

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

function toFieldErrors(apiErrors) {
  const byField = {};
  apiErrors.forEach((e) => {
    byField[e.field] = e.message;
  });
  return byField;
}

function App() {
  const [form, setForm] = useState(emptyForm);
  const [specialties, setSpecialties] = useState([]);
  const [bill, setBill] = useState(null);
  const [completedId, setCompletedId] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    getSpecialties()
      .then(setSpecialties)
      .catch(() => setMessage('Could not load specialties. Is the backend running?'));
  }, []);

  function updateSection(section, name, value) {
    setForm((current) => ({ ...current, [section]: { ...current[section], [name]: value } }));
    // The bill on screen belongs to the old values, so drop it.
    setBill(null);
    setCompletedId(null);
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
      return null;
    }

    setLoading(true);
    try {
      return await apiCall(toRequest(form));
    } catch (error) {
      if (error instanceof ApiError) {
        const errors = toFieldErrors(error.errors);
        setFieldErrors(errors);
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

      <form onSubmit={handleCalculate} noValidate>
        <PatientForm
          values={form.patient}
          errors={fieldErrors}
          onChange={(name, value) => updateSection('patient', name, value)}
        />
        <InsuranceForm
          values={form.insurance}
          errors={fieldErrors}
          onChange={(name, value) => updateSection('insurance', name, value)}
        />
        <DoctorForm
          values={form.doctor}
          errors={fieldErrors}
          specialties={specialties}
          onChange={(name, value) => updateSection('doctor', name, value)}
        />

        {message && <p className="banner error">{message}</p>}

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
