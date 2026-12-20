import { describe, expect, it } from 'vitest';
import { calculateAge, parseUsDate, usToIso } from './dates.js';

describe('parseUsDate', () => {
  it('accepts a real date', () => {
    expect(parseUsDate('04/12/1985')).toEqual({ year: 1985, month: 4, day: 12 });
  });

  it('accepts 29 February only in a leap year', () => {
    expect(parseUsDate('02/29/2024')).not.toBeNull();
    expect(parseUsDate('02/29/2023')).toBeNull();
  });

  it.each(['', '4/12/1985', '1985-04-12', '13/01/2000', '02/30/2024', 'abc'])(
    'rejects %s',
    (text) => {
      expect(parseUsDate(text)).toBeNull();
    }
  );
});

describe('usToIso', () => {
  it('converts MM/DD/YYYY to yyyy-MM-dd', () => {
    expect(usToIso('04/12/1985')).toBe('1985-04-12');
  });

  it('returns null for an invalid date', () => {
    expect(usToIso('99/99/9999')).toBeNull();
  });
});

describe('calculateAge', () => {
  const today = new Date(2026, 5, 15); // 15 June 2026

  it('counts a birthday that is today', () => {
    expect(calculateAge('06/15/2000', today)).toBe(26);
  });

  it('does not count a birthday that is tomorrow', () => {
    expect(calculateAge('06/16/2000', today)).toBe(25);
  });

  it('handles a leap-day birthday', () => {
    expect(calculateAge('02/29/2000', new Date(2026, 1, 28))).toBe(25);
    expect(calculateAge('02/29/2000', new Date(2026, 2, 1))).toBe(26);
  });

  it('returns empty for invalid or future dates', () => {
    expect(calculateAge('', today)).toBe('');
    expect(calculateAge('13/45/2000', today)).toBe('');
    expect(calculateAge('01/01/2030', today)).toBe('');
  });
});
