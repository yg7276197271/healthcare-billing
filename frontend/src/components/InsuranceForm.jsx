import Field from './Field.jsx';

const digitsOnly = (text) => text.replace(/\D/g, '');

function InsuranceForm({ values, errors, onChange, onBlur }) {
  return (
    <fieldset>
      <legend>Insurance</legend>
      <div className="grid">
        <Field
          id="insurance-bin"
          label="BIN No."
          value={values.bin}
          onChange={(v) => onChange('bin', digitsOnly(v))}
          onBlur={() => onBlur('bin')}
          error={errors['insurance.bin']}
          placeholder="6 digits"
          maxLength={6}
        />
        <Field
          id="insurance-pcn"
          label="PCN No."
          value={values.pcn}
          onChange={(v) => onChange('pcn', v)}
          onBlur={() => onBlur('pcn')}
          error={errors['insurance.pcn']}
          maxLength={10}
        />
        <Field
          id="insurance-memberId"
          label="Member ID"
          value={values.memberId}
          onChange={(v) => onChange('memberId', v)}
          onBlur={() => onBlur('memberId')}
          error={errors['insurance.memberId']}
          maxLength={20}
        />
      </div>
    </fieldset>
  );
}

export default InsuranceForm;
