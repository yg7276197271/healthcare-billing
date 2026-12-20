import Field from './Field.jsx';

function InsuranceForm({ values, errors, onChange }) {
  return (
    <fieldset>
      <legend>Insurance</legend>
      <div className="grid">
        <Field
          id="insurance-bin"
          label="BIN No."
          value={values.bin}
          onChange={(v) => onChange('bin', v)}
          error={errors['insurance.bin']}
          placeholder="6 digits"
          maxLength={6}
        />
        <Field
          id="insurance-pcn"
          label="PCN No."
          value={values.pcn}
          onChange={(v) => onChange('pcn', v)}
          error={errors['insurance.pcn']}
          maxLength={10}
        />
        <Field
          id="insurance-memberId"
          label="Member ID"
          value={values.memberId}
          onChange={(v) => onChange('memberId', v)}
          error={errors['insurance.memberId']}
          maxLength={20}
        />
      </div>
    </fieldset>
  );
}

export default InsuranceForm;
