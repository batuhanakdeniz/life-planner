import Landscape from './Landscape.jsx'
import { useDayPhase } from './useDayPhase.js'

/** Anasayfanın üst bandı: selamlama ve günün kısa özeti. */
export default function HeroBanner({ name, subtitle, summary, actions, hour }) {
  const { greeting } = useDayPhase(hour)
  return (
    <Landscape hour={hour} className="hero-banner rise">
      <div className="hero-text">
        <h1>{greeting}{name ? `, ${name}` : ''}</h1>
        {subtitle && <p className="hero-date">{subtitle}</p>}
        {summary && <p>{summary}</p>}
      </div>
      {actions && <div className="hero-actions">{actions}</div>}
    </Landscape>
  )
}
