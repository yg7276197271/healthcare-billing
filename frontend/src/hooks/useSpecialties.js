import { useEffect, useState } from 'react';
import { getSpecialties } from '../api/billingApi.js';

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
