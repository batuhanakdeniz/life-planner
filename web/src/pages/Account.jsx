import { useEffect, useState } from 'react'
import { api } from '../api.js'
import { logout } from '../auth.js'

/** Hesap: kullanıcı bilgisi, şifre değiştirme, otomasyon için API anahtarları ve çıkış. */
export default function Account({ user }) {
  const [tokens, setTokens] = useState([])
  const [newToken, setNewToken] = useState(null)
  const [tokenName, setTokenName] = useState('Günlük bülten görevi')
  const [pw, setPw] = useState({ current: '', next: '' })
  const [message, setMessage] = useState(null)
  const [error, setError] = useState(null)

  const load = () => api.apiTokens().then(setTokens).catch((e) => setError(e.message))
  useEffect(() => { load() }, [])

  async function createToken(e) {
    e.preventDefault()
    try {
      const res = await api.createApiToken(tokenName)
      setNewToken(res.token)
      load()
    } catch (err) { setError(err.message) }
  }

  async function changePassword(e) {
    e.preventDefault()
    setError(null)
    try {
      await api.changePassword(pw.current, pw.next)
      setPw({ current: '', next: '' })
      setMessage('Şifren değişti. Diğer cihazlardaki oturumlar kapatıldı.')
    } catch (err) { setError(err.message) }
  }

  return (
    <>
      <div className="row">
        <h1>👤 Hesap</h1>
        <div className="spacer" />
        <button className="btn" onClick={logout}>Çıkış yap</button>
      </div>
      <p className="subtitle">{user.displayName ? `${user.displayName} · ` : ''}{user.email}</p>
      {error && <div className="error" onClick={() => setError(null)}>{error}</div>}
      {message && <p className="muted">{message}</p>}

      <section className="card" style={{ marginBottom: 16 }}>
        <h2>Şifre değiştir</h2>
        <form className="row" onSubmit={changePassword} style={{ flexWrap: 'wrap', gap: 8 }}>
          <input type="password" placeholder="Mevcut şifre" required value={pw.current} autoComplete="current-password"
            onChange={(e) => setPw({ ...pw, current: e.target.value })} />
          <input type="password" placeholder="Yeni şifre (en az 8)" required minLength={8} maxLength={72} value={pw.next}
            autoComplete="new-password" onChange={(e) => setPw({ ...pw, next: e.target.value })} />
          <button className="btn primary">Değiştir</button>
        </form>
      </section>

      <section className="card">
        <h2>API anahtarları</h2>
        <p className="muted">
          Günlük bülten görevi bu anahtarla bağlanır. Anahtar yalnızca bülten uçlarına erişebilir; görevlerine,
          finans verilerine ya da hesabına erişemez. Anahtarı <code>~/.lifeplanner/bulletin-token</code> dosyasına kaydet.
        </p>
        {newToken && (
          <div className="card" style={{ margin: '10px 0' }}>
            <strong>Yeni anahtar (yalnızca şimdi görünür):</strong>
            <pre style={{ whiteSpace: 'pre-wrap', wordBreak: 'break-all' }}>{newToken}</pre>
            <button className="btn" onClick={() => navigator.clipboard?.writeText(newToken)}>Kopyala</button>{' '}
            <button className="btn ghost" onClick={() => setNewToken(null)}>Kapat</button>
          </div>
        )}
        <form className="row" onSubmit={createToken} style={{ gap: 8, margin: '10px 0' }}>
          <input value={tokenName} required maxLength={80} onChange={(e) => setTokenName(e.target.value)} />
          <button className="btn primary">Anahtar oluştur</button>
        </form>
        <ul className="list">
          {tokens.length === 0 && <li className="empty">Henüz anahtar yok</li>}
          {tokens.map((t) => (
            <li key={t.id} className="item">
              <span className="title">{t.name} <span className="muted">{t.prefix}…</span></span>
              <span className="tag">{t.lastUsedAt ? `son kullanım ${new Date(t.lastUsedAt).toLocaleString('tr-TR')}` : 'hiç kullanılmadı'}</span>
              <button className="btn ghost del" title="Sil" onClick={() => api.deleteApiToken(t.id).then(load).catch((e) => setError(e.message))}>✕</button>
            </li>
          ))}
        </ul>
      </section>
    </>
  )
}
