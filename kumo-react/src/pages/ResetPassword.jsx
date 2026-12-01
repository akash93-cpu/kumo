import { ArrowRight, Check, Eye, EyeOff, LoaderCircle, LockKeyhole } from 'lucide-react';
import { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';

import '../styles/login-modal.css';

export default function ResetPassword () {
  const [password, setPassword] = useState('');
  const [show, setShow] = useState(false);
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(false);
  const [done, setDone] = useState(false);

  const nav = useNavigate();
  const [params] = useSearchParams();
  const token = params.get('token');
  const email = params.get('email');
  const API_URL = import.meta.env.VITE_API_URL;
  const submit = async (e) => {
    e.preventDefault();

    if (!token || !email) {
      setStatus({ tone: 'error', text: 'This reset link is invalid or incomplete.' });
      return;
    }
    if (password.length < 8) {
      setStatus({ tone: 'error', text: 'Use at least 8 characters.' });
      return;
    }

    setLoading(true);
    setStatus(null);

    try {
      const res = await fetch(`${API_URL}/reset-password`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: new URLSearchParams({ token, email, password })
      });

      if (res.ok) {
        setDone(true);
        setStatus({ tone: 'success', text: 'Password updated. You can sign in now.' });
      } else {
        setStatus({ tone: 'error', text: 'This link has expired or was already used.' });
      }
    } catch {
      setStatus({ tone: 'error', text: 'We couldn’t reach KUMO. Please try again.' });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-dialog-overlay">
      <div className="login-dialog-content" role="dialog" aria-modal="true" aria-labelledby="reset-title">
        <div className="login-dialog">
          <div className="login-dialog-kicker">
            <span className="login-kicker-mark">K</span>
            <span>KUMO COMMERCE / ACCOUNT RECOVERY</span>
          </div>

          <div className="login-heading">
            <h2 id="reset-title" className="login-title">
              Choose a new<br /><em>password.</em>
            </h2>
            <p className="login-description">Setting a new password for {email}.</p>
          </div>

          <form className="login-form" noValidate onSubmit={submit}>
            <div className="login-field">
              <label htmlFor="reset-password">New password</label>
              <div className="login-password-wrap">
                <input
                  id="reset-password"
                  type={show ? 'text' : 'password'}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="At least 8 characters"
                  autoComplete="new-password"
                  disabled={loading || done}
                  autoFocus />
                <button
                  type="button"
                  className="login-password-toggle"
                  onClick={() => setShow(!show)}
                  aria-label={show ? 'Hide password' : 'Show password'}>
                  {show ? <EyeOff size={15} /> : <Eye size={15} />}
                </button>
              </div>
            </div>

            {done ? (
              <button className="login-submit" type="button" onClick={() => nav('/')}>
                <span>Sign in</span><ArrowRight size={16} />
              </button>
            ) : (
              <button className="login-submit" type="submit" disabled={loading}>
                <span>{loading ? 'Saving password' : 'Save new password'}</span>
                {loading
                  ? <LoaderCircle size={16} className="login-loading-icon" />
                  : <Check size={16} />}
              </button>
            )}

            <div className={`login-status ${status ? `is-${status.tone}` : ''}`} role="status" aria-live="polite">
              {status && (
                <>
                  {status.tone === 'success' ? <Check size={15} /> : <LockKeyhole size={15} />}
                  <span>{status.text}</span>
                </>
              )}
            </div>
          </form>

          <div className="login-dialog-foot">
            <span>LINK VALID FOR 15 MINUTES</span>
            <span>SECURE ACCOUNT ACCESS</span>
          </div>
        </div>
      </div>
    </div>
  );
}