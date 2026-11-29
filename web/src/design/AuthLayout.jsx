import Landscape from './Landscape.jsx'
import Logo from './Logo.jsx'
import { useDayPhase } from './useDayPhase.js'

/**
 * Giriş / kayıt ekranı kabuğu: tam ekran manzara, ortada cam kart.
 * Form ve oturum mantığı bu bileşene `children` olarak verilir.
 */
export default function AuthLayout({ title = 'Tekrar hoş geldin', subtitle, children, hour }) {
  const { greeting } = useDayPhase(hour)
  return (
    <Landscape hour={hour} className="auth-screen">
      <main className="auth-card rise">
        <Logo />
        <h1>{title}</h1>
        <p className="auth-subtitle">{subtitle ?? `${greeting}. Planın hazır.`}</p>
        {children}
      </main>
    </Landscape>
  )
}
