import { useEffect, useState } from 'react';
import { getSpecialties } from '../api/billingApi.js';

// Loads the specialty list once, for the dropdown. Returns the list and an error message if it failed.
function useSpecialties() {
  const [specialties, setSpecialties] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    getSpecialties()
      .then(setSpecialties)
      .catch(() => setError('Could not load specialties. Is the backend running?'));
  }, []);

  return { specialties, error };
}

export default useSpecialties;
