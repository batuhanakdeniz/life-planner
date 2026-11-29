import { orbPosition, useDayPhase } from './useDayPhase.js'
import './design.css'

// Sabit konumlar: her çizimde aynı gökyüzü.
const STARS = [[6, 12], [13, 34], [19, 8], [27, 22], [33, 41], [39, 10], [46, 28], [52, 6], [58, 36], [64, 16],
  [71, 30], [77, 9], [83, 24], [88, 42], [94, 14], [9, 48], [49, 46], [97, 33]]

/**
 * Saate göre değişen sulu boya tepeler. Kapsayıcısını doldurur, süs amaçlıdır.
 * YER TUTUCU: özgün illüstrasyonlar gelince yalnızca bu bileşenin içi değişir (docs/ILLUSTRASYON.md).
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
        <svg className="hills" viewBox="0 0 400 100" preserveAspectRatio="none">
          <defs>
            <filter id="watercolor" x="-5%" y="-20%" width="110%" height="140%">
              <feTurbulence type="fractalNoise" baseFrequency=".035" numOctaves="3" seed="4" />
              <feDisplacementMap in="SourceGraphic" scale="5" />
            </filter>
          </defs>
          <g filter="url(#watercolor)" transform="translate(-10 0) scale(1.05 1.1)">
            <path className="hill hill-1" d="M0 48Q80 -8 175 38T400 10V100H0Z" />
            <path className="hill hill-2" d="M0 72Q110 22 230 68T400 50V100H0Z" />
            <path className="hill hill-3" d="M0 94Q140 56 280 88T400 84V100H0Z" />
          </g>
        </svg>
        <div className="grain" />
      </div>
      <div className="landscape-content">{children}</div>
    </div>
  )
}
