import { useState } from 'react'
import Landscape from '../design/Landscape.jsx'
import Logo from '../design/Logo.jsx'
import HabitPlant from '../design/HabitPlant.jsx'
import { InkStamp, StreakFlame } from '../design/Rewards.jsx'
import { useDayPhase } from '../design/useDayPhase.js'
import './landing.css'

/*
 * Giriş yapmamış ziyaretçinin gördüğü açılış sayfası (Sıcak Ajanda, T2 iskeleti).
 * Yeni bir özellik eklemek için MODULES listesine bir satır eklemek yeterli.
 * Fiyat, deneme süresi ve yasal metinler henüz kararlaştırılmadı; bu yüzden sayfada tutar yok.
 */
const MODULES = [
  { id: 'tasks', title: 'Görevler', text: 'Haftalık sütunlar, gruplu liste ve pano. Geciken işler en üstte.' },
  { id: 'habits', title: 'Alışkanlıklar', text: 'İşaretledikçe seri uzar, bitkin büyür. Altı aylık ısı haritası.' },
  { id: 'goals', title: 'Hedefler', text: 'Hedefi adımlara böl, ilerlemeyi zaman çizelgesinde izle.' },
  { id: 'journal', title: 'Günlük', text: 'Günün notu ve ruh halin. Takvimde renk olarak geri döner.' },
  { id: 'finance', title: 'Finans', text: 'TL ve dolar bazında portföy, altın, düzenli ödemeler ve kart ekstresi.' },
]

const FAQ = [
  ['Hangi cihazlarda çalışıyor?', 'Web tarayıcısında.'],
  ['Kredi kartı ekstresini okuyabiliyor mu?', 'Yapı Kredi ekstreleri destekleniyor. İş Bankası desteği deneme aşamasında.'],
  ['Altın ve döviz fiyatları nereden geliyor?', 'Kurlar TCMB’den, altın fiyatları Truncgil’den, hisseler Yahoo’dan otomatik güncellenir.'],
]

/** `onLogin` giriş, `onSignup` kayıt ekranını açar; `hour` yalnızca önizleme/test içindir. */
export default function Landing({ onLogin, onSignup = onLogin, hour }) {
  const { phase } = useDayPhase(hour)
  return (
    <div className="landing">
      <Landscape hour={hour} className="landing-hero">
        <header className="landing-bar">
          <span className="landing-brand"><Logo size={34} /> Hayat Planlayıcı</span>
          <nav className="landing-links" aria-label="Sayfa içi">
            <a href="#ozellikler">Özellikler</a>
            <a href="#sorular">Sorular</a>
          </nav>
          <button className="btn landing-ghost" onClick={onLogin}>Giriş yap</button>
        </header>
        <div className="landing-intro">
          <div className="rise">
            <p className="landing-eyebrow">{PHASE_LINE[phase]}</p>
            <h1>Günün, hedeflerin ve paran <span className="ink-underline">tek defterde</span></h1>
            <p>Görevler, alışkanlıklar, hedefler, günlük ve finans. Her sabah tek sayfaya bak.</p>
            <div className="landing-ctas">
              <button className="btn primary landing-cta" onClick={onSignup}>Ücretsiz dene</button>
              <a className="btn landing-ghost" href="#ozellikler">Nasıl çalışıyor?</a>
            </div>
          </div>
          <TodayPreview />
        </div>
      </Landscape>

      <div className="landing-body">
        <section id="ozellikler" aria-labelledby="landing-modules">
          <h2 id="landing-modules">Bir defterde beş bölüm</h2>
          <p className="muted">Yeni bölümler eklendikçe defterine gelir.</p>
          <ul className="landing-modules">
            {MODULES.map((m) => (
              <li key={m.id} className={`landing-module m-${m.id}`}>
                <h3>{m.title}</h3>
                <p>{m.text}</p>
              </li>
            ))}
          </ul>
        </section>

        <HabitDemo />

        <section className="landing-finance card" aria-labelledby="landing-finance-title">
          <div>
            <h2 id="landing-finance-title">Türkiye’deki paran için</h2>
            <p className="muted">Her işlem kendi gününün kuruyla TL ve dolar olarak tutulur. Gram, çeyrek ve ata altın hazır.</p>
          </div>
          <dl className="landing-kpis">
            <div><dt>Portföy</dt><dd>₺412.380</dd><span>$11.950</span></div>
            <div><dt>Bu ay ödemeler</dt><dd>₺18.240</dd><span>4 / 7 ödendi</span></div>
          </dl>
          <p className="landing-note">Rakamlar örnektir.</p>
        </section>

        <section id="sorular" aria-labelledby="landing-faq">
          <h2 id="landing-faq">Sık sorulanlar</h2>
          {FAQ.map(([q, a]) => (
            <details key={q} className="landing-faq"><summary>{q}</summary><p>{a}</p></details>
          ))}
        </section>
      </div>

      <Landscape hour={hour} className="landing-close">
        <h2>Yarın sabah planın hazır olsun</h2>
        <button className="btn primary landing-cta" onClick={onSignup}>Ücretsiz dene</button>
      </Landscape>
    </div>
  )
}

const PHASE_LINE = {
  morning: 'Günaydın. Bugünün sayfası açık.',
  noon: 'Günün yarısı geçti. Neredesin?',
  evening: 'Akşam oldu. Günü toparla.',
  night: 'İyi geceler. Yarın hazır olsun.',
}

function TodayPreview() {
  return (
    <div className="landing-preview paper card rise" style={{ animationDelay: '.15s' }} aria-label="Örnek Bugün sayfası">
      <div className="landing-preview-head"><span className="landing-eyebrow">Bugün</span><StreakFlame days={12} /></div>
      <ul>
        <li className="done"><i />Sabah yürüyüşü</li>
        <li><i />Faturayı öde<span className="chip navy">Finans</span></li>
        <li><i />20 sayfa kitap<span className="chip">Hedef</span></li>
      </ul>
      <p className="landing-note">Örnek veri</p>
    </div>
  )
}

/** Ziyaretçi hesap açmadan bir alışkanlığı işaretler ve bitkinin büyüdüğünü görür. */
const STEPS = [0, 1, 2, 3, 5, 7, 10, 14]
function HabitDemo() {
  const [step, setStep] = useState(0)
  const [stamped, setStamped] = useState(false)
  const streak = STEPS[step]
  const mark = () => {
    setStamped(true)
    setStep((s) => Math.min(s + 1, STEPS.length - 1))
    setTimeout(() => setStamped(false), 700)
  }
  return (
    <section className="landing-demo paper card" aria-labelledby="landing-demo-title">
      <div>
        <h2 id="landing-demo-title">Bir dene: bugünü işaretle</h2>
        <p className="muted">Her gün bir damga. Seri uzadıkça bitkin filizlenir, 14. günde çiçek açar.</p>
        <div className="landing-demo-row">
          <InkStamp done={stamped} onToggle={mark} label="Okuma alışkanlığını bugün için işaretle" />
          <div><b>Okuma</b><div className="muted">{streak} günlük seri</div></div>
          {step > 0 && <button className="btn ghost" onClick={() => setStep(0)}>Baştan</button>}
        </div>
      </div>
      <HabitPlant streak={streak} size={120} />
    </section>
  )
}
