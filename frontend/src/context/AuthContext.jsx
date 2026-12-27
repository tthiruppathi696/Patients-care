import { useEffect, useState } from 'react';
import { AuthContext } from './authContextObject';
import * as authService from '../services/authService';

const STORAGE_KEY = 'patientcare_auth';

function readSession() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY));
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(readSession);

  async function login(username, password) {
    const data = await authService.login(username, password);
    localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
    setSession(data);
    return data;
  }

  function logout() {
    localStorage.removeItem(STORAGE_KEY);
    setSession(null);
  }

  useEffect(() => {
    window.addEventListener('auth:logout', logout);
    return () => window.removeEventListener('auth:logout', logout);
  }, []);

  const value = {
    token: session?.token ?? null,
    user: session
      ? { userId: session.userId, fullName: session.fullName, role: session.role }
      : null,
    login,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}