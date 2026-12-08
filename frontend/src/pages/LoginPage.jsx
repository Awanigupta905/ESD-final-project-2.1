import { useCallback, useState } from 'react';
import { useAuth } from '../auth/AuthContext.jsx';
import { GoogleSignInButton } from '../auth/GoogleSignInButton.jsx';

const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID ?? '';

export function LoginPage() {
  const { signInDemoAccount, signInGoogleAccount } = useAuth();
  const [email, setEmail] = useState('admin.erp@example.com');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function handleDemoSignIn(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      await signInDemoAccount(email, password);
    } catch (signInError) {
      setError(signInError.message);
    } finally {
      setLoading(false);
    }
  }

  const handleGoogleCredential = useCallback(async (credential) => {
    setLoading(true);
    setError('');
    try {
      await signInGoogleAccount(credential);
    } catch (signInError) {
      setError(signInError.message);
    } finally {
      setLoading(false);
    }
  }, [signInGoogleAccount]);

  return (
    <main className="login-shell">
      <section className="login-intro">
        <div className="brand"><span className="brand-mark">A</span> ACADEMIC ERP</div>
        <div className="eyebrow">COURSE CATALOGUE</div>
        <h1>Specialisations<br /><em>made clear.</em></h1>
        <p>Explore academic specialisations and the courses registered under each one.</p>
        <div className="login-note">COURSE MANAGEMENT <span>•</span> ACADEMIC SERVICES</div>
      </section>

      <section className="login-panel">
        <form className="login-card" onSubmit={handleDemoSignIn}>
          <div className="eyebrow">STUDENT AND STAFF PORTAL</div>
          <h2>Sign in</h2>
          <p className="muted">Administrators can manage specialisations. Users can browse the catalogue.</p>
          <GoogleSignInButton clientId={GOOGLE_CLIENT_ID} onCredential={handleGoogleCredential} />
          {GOOGLE_CLIENT_ID && <div className="divider"><span>OR USE DEMO ACCESS</span></div>}

          <label>Email address
            <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} autoComplete="username" required />
          </label>
          <label>Password
            <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} autoComplete="current-password" required />
          </label>

          {error && <div className="alert" role="alert">{error}</div>}
          <button className="primary-button" disabled={loading} type="submit">
            {loading ? 'Signing in...' : 'Sign in'} <span aria-hidden="true">→</span>
          </button>

          <div className="demo-accounts">
            <b>Account sign-in</b>
            <span>Use the account provided by your administrator.</span>
          </div>
          {!GOOGLE_CLIENT_ID && <p className="config-hint">Set <code>VITE_GOOGLE_CLIENT_ID</code> to enable Google sign-in.</p>}
        </form>
      </section>
    </main>
  );
}
