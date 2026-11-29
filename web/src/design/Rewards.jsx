import { useEffect, useRef, useState } from 'react'
import './design.css'

/**
 * Ölçülü ödül anları. Hepsi kısa sürer, sesi yoktur ve prefers-reduced-motion açıksa hareketsizdir.
 * Finans ekranlarında kullanılmaz.
 */

/** Alışkanlık işaretleme düğmesi: işaretlenince mürekkep damgası basılır. */
export function InkStamp({ done, onToggle, label, color }) {
  const [hit, setHit] = useState(0)
  return (
    <button type="button" className={`ink-stamp ${done ? 'on' : ''}`} aria-pressed={done} aria-label={label}
      style={color ? { '--stamp': color } : undefined}
      onClick={() => { if (!done) setHit((n) => n + 1); onToggle?.(!done) }}>
      <span key={hit} className={hit ? 'ink-stamp-hit' : ''} />
      <svg viewBox="0 0 26 26" aria-hidden="true"><path d="M6 13l5 5 9-11" /></svg>
    </button>
  )
}

/** Seri göstergesi: küçük, titreşen alev ve gün sayısı. 0 günde görünmez. */
export function StreakFlame({ days }) {
  if (!days) return null
  return (
    <span className="streak-flame" title={`${days} günlük seri`}>
      <svg width="14" height="16" viewBox="0 0 16 18" aria-hidden="true">
        <path d="M8 1c1 4 6 5 6 10a6 6 0 0 1-12 0c0-3 2-4 2-6 1 1 2 2 2 3 1-2 2-4 2-7z" />
      </svg>
      {days} gün
    </span>
  )
}

/** "+10" gibi kısa bildirim. `trigger` her değiştiğinde bir kez görünür. */
export function RewardToast({ trigger, children = '+10' }) {
  const [shown, setShown] = useState(false)
  const first = useRef(true)
  useEffect(() => {
    if (first.current) { first.current = false; return }
    setShown(true)
    const id = setTimeout(() => setShown(false), 1600)
    return () => clearTimeout(id)
  }, [trigger])
  return <div className={`reward-toast ${shown ? 'show' : ''}`} role="status" aria-live="polite">{shown ? children : ''}</div>
}

/** "Haftayı kapat" özeti: mühür, kısa metin ve bir kez çalan konfeti. */
export function WeekSummary({ daysDone, daysTotal = 7, title = 'Güzel bir hafta oldu', children, action }) {
  return (
    <section className="week-summary paper card">
      <div className="week-confetti" aria-hidden="true">
        {Array.from({ length: 22 }, (_, i) => <i key={i} style={{ left: `${(i * 37) % 100}%`, animationDelay: `${(i % 9) * .16}s` }} />)}
      </div>
      <div className="week-seal"><div><b>{daysDone}/{daysTotal}</b>gün</div></div>
      <div>
        <h2>{title}</h2>
        {children && <p className="muted">{children}</p>}
        {action}
      </div>
    </section>
  )
}
