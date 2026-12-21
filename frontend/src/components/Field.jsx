// One label + input + error message. Used by every form section.
function Field({ id, label, value, onChange, onBlur, error, placeholder, readOnly = false, maxLength }) {
  return (
    <div className={error ? 'field has-error' : 'field'}>
      <label htmlFor={id}>{label}</label>
      <input
        id={id}
        type="text"
        value={value}
        onChange={(event) => onChange(event.target.value)}
        onBlur={onBlur}
        placeholder={placeholder}
        readOnly={readOnly}
        maxLength={maxLength}
      />
      {error && <span className="error-text">{error}</span>}
    </div>
  );
}

export default Field;
