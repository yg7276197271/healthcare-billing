import { calculateAge, parseUsDate } from './dates.js';

// Quick format checks for instant feedback. The server repeats all of them and also does the
// ones that need more than the form (the NPI checksum), so it stays the final authority.

// Fields in the order they appear on the page, used to focus the first one with a problem.
export const FIELD_ORDER = [
  'patient.firstName',
  'patient.lastName',
  'patient.dob',
  'insurance.bin',
  'insurance.pcn',
  'insurance.memberId',
  'doctor.firstName',
  'doctor.lastName',
  'doctor.npi',
  'doctor.specialty',
  'doctor.practiceStartDate',
];

const SIX_DIGITS = /^\d{6}$/;
const TEN_DIGITS = /^\d{10}$/;
const PCN = /^[A-Za-z0-9]{1,10}$/;
const MEMBER_ID = /^[A-Za-z0-9]{1,20}$/;

function isAfterToday(date, today) {
  const asNumber = (y, m, d) => y * 10000 + m * 100 + d;
  return (
    asNumber(date.year, date.month, date.day) >
    asNumber(today.getFullYear(), today.getMonth() + 1, today.getDate())
  );
}

function nameProblem(value) {
  if (!value.trim()) {
    return 'is required';
  }
  return value.trim().length > 50 ? 'must be at most 50 characters' : null;
}

function dateProblem(text, today, isBirthDate) {
  const date = parseUsDate(text);
  if (!date) {
    return 'must be a valid date as MM/DD/YYYY';
  }
  if (isAfterToday(date, today)) {
    return 'cannot be in the future';
  }
  if (isBirthDate && calculateAge(text, today) > 120) {
    return 'is not a realistic date of birth';
  }
  return null;
}

// Returns { 'patient.dob': 'message', ... }. Empty object means the form looks fine.
export function checkForm(form, today = new Date()) {
  const problems = {
    'patient.firstName': nameProblem(form.patient.firstName),
    'patient.lastName': nameProblem(form.patient.lastName),
    'patient.dob': dateProblem(form.patient.dob, today, true),
    'insurance.bin': SIX_DIGITS.test(form.insurance.bin) ? null : 'must be exactly 6 digits',
    'insurance.pcn': PCN.test(form.insurance.pcn) ? null : 'must be 1-10 letters or digits',
    'insurance.memberId': MEMBER_ID.test(form.insurance.memberId)
      ? null
      : 'must be 1-20 letters or digits',
    'doctor.firstName': nameProblem(form.doctor.firstName),
    'doctor.lastName': nameProblem(form.doctor.lastName),
    'doctor.npi': TEN_DIGITS.test(form.doctor.npi) ? null : 'must be a valid 10-digit NPI',
    'doctor.specialty': form.doctor.specialty ? null : 'is required',
    'doctor.practiceStartDate': dateProblem(form.doctor.practiceStartDate, today, false),
  };

  const errors = {};
  Object.entries(problems).forEach(([path, message]) => {
    if (message) {
      errors[path] = message;
    }
  });
  return errors;
}

// The message for one field, or undefined when it is fine.
export function checkField(path, form, today = new Date()) {
  return checkForm(form, today)[path];
}
