import { useEffect, useState } from 'react'
import Today from './pages/Today.jsx'
import Tasks from './pages/Tasks.jsx'
import Habits from './pages/Habits.jsx'
import Goals from './pages/Goals.jsx'
import Journal from './pages/Journal.jsx'
import Finance from './pages/Finance.jsx'
import Bulletin from './pages/Bulletin.jsx'
import Projects from './pages/Projects.jsx'
import Landing from './pages/Landing.jsx'
import Login from './pages/Login.jsx'
import Account from './pages/Account.jsx'
import { onSessionChange, refresh } from './auth.js'

const PAGES = [
  { id: 'today', icon: '☀️', label: 'Bugün', component: Today },
  { id: 'tasks', icon: '✓', label: 'Görevler', component: Tasks },
  { id: 'habits', icon: '🔁', label: 'Alışkanlıklar', component: Habits },
  { id: 'goals', icon: '🎯', label: 'Hedefler', component: Goals },
  { id: 'journal', icon: '📓', label: 'Günlük', component: Journal },
  { id: 'finance', icon: '💰', label: 'Finans', component: Finance },
  { id: 'bulletin', icon: '📰', label: 'Bülten', component: Bulletin },
  { id: 'projects', icon: '🚀', label: 'Projeler', component: Projects },
]

function useTheme() {
  const [theme, setTheme] = useState(() => {
    try { return localStorage.getItem('theme') } catch { return null }
  })
  useEffect(() => {
    if (theme) document.documentElement.dataset.theme = theme
    else delete document.documentElement.dataset.theme
    try { theme ? localStorage.setItem('theme', theme) : localStorage.removeItem('theme') } catch { /* yoksay */ }
  }, [theme])
  const isDark = theme ? theme === 'dark' : matchMedia('(prefers-color-scheme: dark)').matches
  return [isDark, () => setTheme(isDark ? 'light' : 'dark')]
}

/** Oturum: undefined = kontrol ediliyor, null = giriş yok, nesne = kullanıcı. */
function useSession() {
  const [user, setUser] = useState(undefined)
  useEffect(() => {
    const off = onSessionChange(setUser)
    refresh() // Çerezde geçerli yenileme belirteci varsa oturumu sessizce geri yükler
    return off
  }, [])
  return user
}

export default function App() {
  const [page, setPage] = useState(() => location.hash.slice(1) || 'today')
  const [isDark, toggleTheme] = useTheme()
  const user = useSession()

  useEffect(() => {
    const onHash = () => setPage(location.hash.slice(1) || 'today')
    addEventListener('hashchange', onHash)
    return () => removeEventListener('hashchange', onHash)
  }, [])

  const account = { id: 'account', icon: '👤', label: 'Hesap', component: Account }
  const current = page === 'account' ? account : PAGES.find((p) => p.id === page) ?? PAGES[0]
  const Page = current.component

  if (user === undefined) return null
  // Oturum yoksa karşılama sayfası; "Giriş yap" giriş, "Ücretsiz dene" kayıt ekranını açar
  if (user === null) {
    if (page === 'giris' || page === 'kayit') {
      return <Login key={page} initialMode={page === 'kayit' ? 'register' : 'login'} onBack={() => (location.hash = '')} />
    }
    return <Landing onLogin={() => (location.hash = 'giris')} onSignup={() => (location.hash = 'kayit')} />
  }
  if (page === 'giris' || page === 'kayit' || page === 'welcome') {
    location.hash = 'today'
    return null
  }

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">🌱 Hayat Planlayıcı</div>
        <nav className="nav">
          {PAGES.map((p) => (
            <button key={p.id} className={p.id === current.id ? 'active' : ''} onClick={() => (location.hash = p.id)}>
              <span>{p.icon}</span> {p.label}
            </button>
          ))}
        </nav>
        <button className={`btn ghost account-link ${current.id === 'account' ? 'active' : ''}`} onClick={() => (location.hash = 'account')}>
          👤 {user.displayName || user.email}
        </button>
        <button className="btn ghost theme-toggle" onClick={toggleTheme}>
          {isDark ? '☀️ Açık tema' : '🌙 Koyu tema'}
        </button>
      </aside>
      <main>
        {Page ? <Page user={user} /> : (
          <>
            <h1>{current.icon} {current.label}</h1>
            <p className="subtitle">Bu sayfanın tasarımını birlikte belirleyeceğiz.</p>
          </>
        )}
      </main>
    </div>
  )
}
