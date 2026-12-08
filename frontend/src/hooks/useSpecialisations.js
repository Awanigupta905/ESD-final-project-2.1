import { useCallback, useEffect, useState } from 'react';
import { getSpecialisations } from '../api/client.js';

export function useSpecialisations(token) {
  const [specialisations, setSpecialisations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const reload = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setSpecialisations(await getSpecialisations(token));
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }, [token]);

  useEffect(() => { reload(); }, [reload]);
  return { specialisations, loading, error, reload };
}
