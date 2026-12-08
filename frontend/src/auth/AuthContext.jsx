import { createContext, useCallback, useContext, useMemo, useState } from 'react';
import { signInWithDemo, signInWithGoogle } from '../api/client.js';

const AuthContext = createContext(null);
const STORAGE_KEY = 'erp-specialisations-user';

function loadSavedUser() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) ?? 'null');
  } catch {
    localStorage.removeItem(STORAGE_KEY);
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(loadSavedUser);

  const saveUser = useCallback((nextUser) => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(nextUser));
    setUser(nextUser);
  }, []);

  const signInDemoAccount = useCallback(async (email, password) => {
    const nextUser = await signInWithDemo(email, password);
    saveUser(nextUser);
  }, [saveUser]);

  const signInGoogleAccount = useCallback(async (credential) => {
    const nextUser = await signInWithGoogle(credential);
    saveUser(nextUser);
  }, [saveUser]);

  const signOut = useCallback(() => {
    localStorage.removeItem(STORAGE_KEY);
    setUser(null);
  }, []);

  const value = useMemo(
    () => ({ user, signInDemoAccount, signInGoogleAccount, signOut }),
    [user, signInDemoAccount, signInGoogleAccount, signOut],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider.');
  }
  return context;
}
