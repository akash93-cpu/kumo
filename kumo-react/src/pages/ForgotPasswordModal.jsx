import { ArrowRight, Check, LoaderCircle, LockKeyhole, ArrowLeft } from 'lucide-react';
import { createPortal } from 'react-dom';
import { useEffect, useRef, useState } from 'react';

import '../styles/login-modal.css';

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function ForgotPasswordModal ({
  open,
  onOpenChange,
  onBackToLogin,
  initialEmail = ''
}) {
  const [email, setEmail] = useState(initialEmail);
  const [error, setError] = useState('');
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(false);
  const [sent, setSent] = useState(false);

  const activeRequest = useRef(null);

  // Prefill with whatever was typed in the login modal each time this opens
  useEffect(() => {
    if (open) {
      setEmail(initialEmail);
      setError('');
      setStatus(null);
      setSent(false);
    }
  }, [open, initialEmail]);

  useEffect(() => () => activeRequest.current?.abort(), []);

  const close = () => {
    activeRequest.current?.abort();
    activeRequest.current = null;
    setLoading(false);
    onOpenChange(false);
  };

  const submit = async (event) => {
    event.preventDefault();

    const trimmed = email.trim();

    if (!trimmed) {
      setError('Email address is required.');
      document.getElementById('forgot-email')?.focus();
      return;
    }
    if (!EMAIL_RE.test(trimmed)) {
      setError('Enter a valid email address.');
      document.getElementById('forgot-email')?.focus();
      return;
    }

    setError('');
    setStatus(null);
    setLoading(true);

    const controller = new AbortController();
    activeRequest.current = controller;

    try {
      const baseUrl = import.meta.env.VITE_API_URL;

      const response = await fetch(
        `${baseUrl}/forgot-password/${encodeURIComponent(trimmed)}`,
        {
          method: 'POST',
          credentials: 'include',
          signal: controller.signal
        }
      );

      if (controller.signal.aborted) return;

      if (response.ok) {
        setSent(true);
        setStatus({
          tone: 'success',
          text: 'If that email is registered, a reset link is on its way. Check your inbox.'
        });
      } else if (response.status === 429) {
        setStatus({
          tone: 'error',
          text: 'Too many requests. Please wait a moment and try again.'
        });
      } else {
        setStatus({
          tone: 'error',
          text: 'We couldn’t send the reset email right now. Please try again.'
        });
      }
    } catch {
      if (!controller.signal.aborted) {
        setStatus({
          tone: 'error',
          text: 'We couldn’t reach KUMO. Check your connection, backend URL, and CORS settings.'
        });
      }
    } finally {
      if (activeRequest.current === controller) {
        activeRequest.current = null;
        setLoading(false);
      }
    }
  };

  if (!open) return null;

  return createPortal(
    <div
      className="login-dialog-overlay"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) close();
      }}>
      <div
        className="login-dialog-content"
        role="dialog"
        aria-modal="true"
        aria-labelledby="forgot-title"
        data-testid="dialog-forgot-password">
        <div className="login-dialog">
          <div className="login-dialog-kicker">
            <span className="login-kicker-mark">K</span>
            <span>KUMO COMMERCE / ACCOUNT RECOVERY</span>
          </div>

          <div className="login-heading">
            <p className="login-eyebrow">LOCKED OUT? IT HAPPENS.</p>

            <h2 id="forgot-title" className="login-title">
              Reset your<br />
              <em>password.</em>
            </h2>

            <p className="login-description">
              Enter the email on your account and we’ll send you a link to
              choose a new password.
            </p>
          </div>

          <form
            className="login-form"
            noValidate
            onSubmit={submit}
            aria-label="Forgot password"
            aria-busy={loading}>
            <div className="login-field">
              <label htmlFor="forgot-email">
                Email address <span aria-hidden="true">*</span>
              </label>

              <input
                id="forgot-email"
                name="email"
                type="email"
                value={email}
                disabled={loading || sent}
                onChange={(event) => {
                  setEmail(event.target.value);
                  setError('');
                  setStatus(null);
                }}
                placeholder="you@yourstore.com"
                autoComplete="email"
                autoFocus
                required
                aria-invalid={Boolean(error)}
                aria-describedby={error ? 'forgot-email-error' : undefined}
                data-testid="input-forgot-email" />

              {error && (
                <span
                  id="forgot-email-error"
                  className="login-field-error"
                  role="alert"
                  data-testid="error-forgot-email">
                  {error}
                </span>
              )}
            </div>

            <button
              className="login-submit"
              type="submit"
              disabled={loading || sent}
              data-testid="button-forgot-submit">
              <span>
                {loading ? 'Sending link' : sent ? 'Link sent' : 'Send reset link'}
              </span>

              {loading
                ? <LoaderCircle size={16} className="login-loading-icon" aria-hidden="true" />
                : sent
                  ? <Check size={16} />
                  : <ArrowRight size={16} />}
            </button>

            <div
              className={`login-status ${status ? `is-${status.tone}` : ''}`}
              role="status"
              aria-live="polite"
              data-testid="status-forgot">
              {status && (
                <>
                  {status.tone === 'success'
                    ? <Check size={15} />
                    : <LockKeyhole size={15} />}
                  <span>{status.text}</span>
                </>
              )}
            </div>
          </form>

          <div className="login-dialog-foot">
            <button
              type="button"
              className="login-back"
              onClick={onBackToLogin}
              disabled={loading}
              data-testid="button-forgot-back">
              <ArrowLeft size={12} /> BACK TO SIGN IN
            </button>
            <span>SECURE ACCOUNT ACCESS</span>
          </div>
        </div>
      </div>
    </div>,
    document.body
  );
  
}