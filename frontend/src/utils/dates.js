// The form uses US dates (MM/DD/YYYY). The API uses ISO dates (yyyy-MM-dd).

const US_DATE = /^(\d{2})\/(\d{2})\/(\d{4})$/;

// Returns { year, month, day } or null. Rejects things like 02/30/2024.
export function parseUsDate(text) {
  const match = US_DATE.exec((text || '').trim());
  if (!match) {
    return null;
  }
  const month = Number(match[1]);
  const day = Number(match[2]);
  const year = Number(match[3]);

  const date = new Date(year, month - 1, day);
  const isRealDate =
    date.getFullYear() === year && date.getMonth() === month - 1 && date.getDate() === day;
  return isRealDate ? { year, month, day } : null;
}

export function usToIso(text) {
  const parsed = parseUsDate(text);
  if (!parsed) {
    return null;
  }
  const mm = String(parsed.month).padStart(2, '0');
  const dd = String(parsed.day).padStart(2, '0');
  return `${parsed.year}-${mm}-${dd}`;
}

// Whole years between the date and today. Empty string when the date is missing, invalid or in the future.
export function calculateAge(usText, today = new Date()) {
  const parsed = parseUsDate(usText);
  if (!parsed) {
    return '';
  }
  let age = today.getFullYear() - parsed.year;
  const birthdayNotYetThisYear =
    today.getMonth() + 1 < parsed.month ||
    (today.getMonth() + 1 === parsed.month && today.getDate() < parsed.day);
  if (birthdayNotYetThisYear) {
    age -= 1;
  }
  return age >= 0 ? age : '';
}
