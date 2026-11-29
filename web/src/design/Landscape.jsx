import { orbPosition, useDayPhase } from './useDayPhase.js'
import './design.css'

// Sabit konumlar: her çizimde aynı gökyüzü.
const STARS = [[6, 12], [13, 34], [19, 8], [27, 22], [33, 41], [39, 10], [46, 28], [52, 6], [58, 36], [64, 16],
  [71, 30], [77, 9], [83, 24], [88, 42], [94, 14], [9, 48], [49, 46], [97, 33]]

/**
 * Saate göre değişen tepeler manzarası. Kapsayıcısını doldurur, süs amaçlıdır.
 * `hour` yalnızca önizleme/test için verilir; boşsa yerel saat kullanılır.
 */
export default function Landscape({ hour, className = '', children }) {
  const { hour: h, phase } = useDayPhase(hour)
  const { x, y } = orbPosition(h)

  return (
    <div className={`landscape ${phase} ${className}`}>
      <div className="landscape-art" aria-hidden="true">
        {['morning', 'noon', 'evening', 'night'].map((p) => <div key={p} className={`sky-layer sky-${p}`} />)}
        {STARS.map(([sx, sy], i) => (
          <i key={i} className="star" style={{ left: `${sx}%`, top: `${sy}%`, animationDelay: `${(i % 7) * .37}s` }} />
        ))}
        <div className="orb" style={{ left: `${x}%`, top: `${y}%` }} />
        <div className="cloud cloud-1" />
        <div className="cloud cloud-2" />
        <svg className="hills" viewBox="0 0 400 100" preserveAspectRatio="none">
          <path d="M0 48Q80 -8 175 38T400 10V100H0Z" fill="#35518f" opacity=".75" />
          <path d="M0 72Q110 22 230 68T400 50V100H0Z" fill="#243a72" />
          <path d="M0 94Q140 56 280 88T400 84V100H0Z" fill="#152452" />
        </svg>
      </div>
      <div className="landscape-content">{children}</div>
    </div>
  )
}
