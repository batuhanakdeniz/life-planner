import Landscape from '../design/Landscape.jsx'
import Logo from '../design/Logo.jsx'
import HabitPlant from '../design/HabitPlant.jsx'
import { useDayPhase } from '../design/useDayPhase.js'
import './landing.css'

const FEATURES = [
  { icon: '✓', title: 'Günlük görevler', text: 'Bugünü planla, haftayı gör, işleri panoda ilerlet.' },
  { icon: '🔁', title: 'Alışkanlıklar', text: 'Serini sürdür; her alışkanlığın bitkisi seninle büyür.' },
  { icon: '🎯', title: 'Uzun vadeli hedefler', text: 'Hedefleri adımlara böl, ilerlemeyi zaman çizelgesinde izle.' },
  { icon: '📓', title: 'Günlük notlar', text: 'Günün notunu ve ruh halini birkaç saniyede kaydet.' },
]

/** Bitkinin dört aşaması: HabitPlant eşikleriyle aynı (0, 1, 3, 14 gün). */
const GROWTH = [[0, 'İlk gün'], [1, '1. gün'], [3, '3. gün'], [14, '14. gün']]

/**
 * Giriş yapmamış ziyaretçinin gördüğü karşılama sayfası.
 * Oturum mantığı bilmez: giriş bağlantısı `onLogin` ile dışarıdan verilir.
 * `hour` yalnızca önizleme/test içindir.
 */
export default function Landing({ onLogin, hour }) {
  const { greeting } = useDayPhase(hour)

  return (
    <div className="landing">
      <Landscape hour={hour} className="landing-hero">
        <header className="landing-bar">
          <span className="landing-brand"><Logo size={36} /> Hayat Planlayıcı</span>
          <button className="btn landing-glass" onClick={onLogin}>Giriş yap</button>
        </header>
        <div className="landing-intro rise">
          <p>{greeting}</p>
          <h1>Gününü planla, hedeflerine adım adım yaklaş</h1>
          <p>Görevlerin, alışkanlıkların, hedeflerin ve günlük notların tek yerde.</p>
          <button className="btn primary landing-cta" onClick={onLogin}>Planıma git</button>
        </div>
      </Landscape>

      <div className="landing-body">
        <section aria-labelledby="landing-features">
          <h2 id="landing-features">Neler yapabilirsin?</h2>
          <ul className="landing-features">
            {FEATURES.map((f, i) => (
              <li key={f.title} className="card rise" style={{ animationDelay: `${0.15 + i * 0.08}s` }}>
                <span className="landing-icon" aria-hidden="true">{f.icon}</span>
                <h3>{f.title}</h3>
                <p>{f.text}</p>
              </li>
            ))}
          </ul>
        </section>

        <section className="card landing-growth" aria-labelledby="landing-growth-title">
          <div>
            <h2 id="landing-growth-title">Küçük adımlar büyür</h2>
            <p className="muted">Bir alışkanlığı sürdürdükçe tohum filizlenir ve çiçek açar.</p>
          </div>
          <ol>
            {GROWTH.map(([streak, label]) => (
              <li key={streak}><HabitPlant streak={streak} size={64} /><span className="muted">{label}</span></li>
            ))}
          </ol>
        </section>
      </div>
    </div>
  )
}
