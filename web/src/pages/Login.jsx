import { useState } from 'react'
import AuthLayout from '../design/AuthLayout.jsx'
import { login, register } from '../auth.js'

/** Giriş ve kayıt. Görsel kabuk tasarım sisteminden (AuthLayout); bu bileşen yalnızca formu ve akışı içerir. */
export default function Login({ initialMode = 'login', onBack }) {
  const [mode, setMode] = useState(initialMode)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [name, setName] = useState('')
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)
  const isRegister = mode === 'register'

  async function submit(e) {
    e.preventDefault()
    setError(null)
    setBusy(true)
    try {
      if (isRegister) await register(email, password, name || undefined)
      else await login(email, password)
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <AuthLayout
      title={isRegister ? 'Defterini aç' : 'Defterin seni bekliyor'}
      subtitle={isRegister ? 'Birkaç saniyede hesabını oluştur.' : undefined}
    >
      <form onSubmit={submit}>
        {isRegister && (
          <label>Adın (isteğe bağlı)
            <input value={name} onChange={(e) => setName(e.target.value)} autoComplete="name" maxLength={80} />
          </label>
        )}
        <label>E-posta
          <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} autoComplete="email" maxLength={254} />
        </label>
        <label>Şifre
          <input type="password" required minLength={isRegister ? 8 : undefined} maxLength={72} value={password}
            onChange={(e) => setPassword(e.target.value)} autoComplete={isRegister ? 'new-password' : 'current-password'} />
        </label>
        {isRegister && <span className="muted">En az 8 karakter.</span>}
        {error && <div className="error" role="alert">{error}</div>}
        <button className="btn primary" disabled={busy}>{busy ? 'Bekle…' : isRegister ? 'Hesap oluştur' : 'Giriş yap'}</button>
      </form>
      <p className="muted" style={{ marginTop: 14 }}>
        {isRegister ? 'Hesabın var mı? ' : 'Hesabın yok mu? '}
        <button className="btn ghost" onClick={() => { setMode(isRegister ? 'login' : 'register'); setError(null) }}>
          {isRegister ? 'Giriş yap' : 'Hesap oluştur'}
        </button>
        {onBack && <> · <button className="btn ghost" onClick={onBack}>Ana sayfa</button></>}
      </p>
    </AuthLayout>
  )
}
