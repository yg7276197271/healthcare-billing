import { describe, expect, it } from 'vitest';
import { checkField, checkForm, FIELD_ORDER } from './validation.js';

const today = new Date(2026, 11, 21); // 21 Dec 2026

const goodForm = {
  patient: { firstName: 'Ann', lastName: 'Lee', dob: '04/12/1985' },
  insurance: { bin: '610014', pcn: 'MEDDPROD', memberId: 'M123456' },
  doctor: {
    firstName: 'Raj',
    lastName: 'Rao',
    npi: '1234567893',
    specialty: 'ORTHO',
    practiceStartDate: '06/01/2001',
  },
};

function with_(section, name, value) {
  return { ...goodForm, [section]: { ...goodForm[section], [name]: value } };
}

describe('checkForm', () => {
  it('accepts a good form', () => {
    expect(checkForm(goodForm, today)).toEqual({});
  });

  it('requires every field', () => {
    const empty = {
      patient: { firstName: '', lastName: '', dob: '' },
      insurance: { bin: '', pcn: '', memberId: '' },
      doctor: { firstName: '', lastName: '', npi: '', specialty: '', practiceStartDate: '' },
    };
    expect(Object.keys(checkForm(empty, today))).toEqual(FIELD_ORDER);
  });

  it.each(['12345', '1234567', 'abcdef', '12 456'])('rejects BIN %s', (bin) => {
    expect(checkField('insurance.bin', with_('insurance', 'bin', bin), today)).toBe(
      'must be exactly 6 digits',
    );
  });

  it.each(['123456789', '12345678901', 'abcdefghij'])('rejects NPI %s', (npi) => {
    expect(checkField('doctor.npi', with_('doctor', 'npi', npi), today)).toBe(
      'must be a valid 10-digit NPI',
    );
  });

  it('leaves the NPI checksum to the server', () => {
    // 10 digits but a bad check digit: the form lets it through, the server rejects it.
    expect(checkField('doctor.npi', with_('doctor', 'npi', '1234567890'), today)).toBeUndefined();
  });

  it('rejects PCN and member id with symbols or too long', () => {
    expect(checkField('insurance.pcn', with_('insurance', 'pcn', 'AB-12'), today)).toBeDefined();
    expect(checkField('insurance.pcn', with_('insurance', 'pcn', 'ABCDEFGHIJK'), today)).toBeDefined();
    expect(
      checkField('insurance.memberId', with_('insurance', 'memberId', 'M'.repeat(21)), today),
    ).toBeDefined();
  });

  it('rejects dates that are not real, or not in MM/DD/YYYY', () => {
    expect(checkField('patient.dob', with_('patient', 'dob', '02/30/2000'), today)).toBe(
      'must be a valid date as MM/DD/YYYY',
    );
    expect(checkField('patient.dob', with_('patient', 'dob', '1985-04-12'), today)).toBe(
      'must be a valid date as MM/DD/YYYY',
    );
  });

  it('rejects future dates, and today is allowed', () => {
    expect(checkField('patient.dob', with_('patient', 'dob', '12/22/2026'), today)).toBe(
      'cannot be in the future',
    );
    expect(
      checkField('doctor.practiceStartDate', with_('doctor', 'practiceStartDate', '01/01/2030'), today),
    ).toBe('cannot be in the future');
    expect(
      checkField('doctor.practiceStartDate', with_('doctor', 'practiceStartDate', '12/21/2026'), today),
    ).toBeUndefined();
  });

  it('rejects a date of birth over 120 years ago', () => {
    expect(checkField('patient.dob', with_('patient', 'dob', '01/01/1900'), today)).toBe(
      'is not a realistic date of birth',
    );
  });

  it('rejects names over 50 characters', () => {
    expect(
      checkField('patient.firstName', with_('patient', 'firstName', 'A'.repeat(51)), today),
    ).toBe('must be at most 50 characters');
  });
});
