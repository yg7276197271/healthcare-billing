// All HTTP calls live here, so components only deal with data and never with URLs.

export class ApiError extends Error {
  constructor(status, errors) {
    super('API request failed with status ' + status);
    this.status = status;
    this.errors = errors; // [{ field, message }]
  }
}

async function request(path, options) {
  const response = await fetch('/api' + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });

  if (response.ok) {
    return response.json();
  }

  let errors = [{ field: 'body', message: 'Something went wrong on the server. Please try again.' }];
  try {
    const body = await response.json();
    if (Array.isArray(body.errors)) {
      errors = body.errors;
    }
  } catch {
    // body was not JSON, keep the generic message
  }
  throw new ApiError(response.status, errors);
}

export function getSpecialties() {
  return request('/specialties');
}

export function previewBill(billRequest) {
  return request('/bills/preview', { method: 'POST', body: JSON.stringify(billRequest) });
}

export function completeBilling(billRequest) {
  return request('/bills', { method: 'POST', body: JSON.stringify(billRequest) });
}
