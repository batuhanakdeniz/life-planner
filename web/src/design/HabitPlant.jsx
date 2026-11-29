import './design.css'

/** Seri uzunluğuna göre büyüyen bitki: 0 gün tohum, 1-2 filiz, 3-13 yapraklı, 14+ çiçekli. */
export function plantStage(streak) {
  if (streak >= 14) return 3
  if (streak >= 3) return 2
  if (streak >= 1) return 1
  return 0
}

const LABELS = ['tohum', 'filiz', 'yapraklı bitki', 'çiçek açmış bitki']

export default function HabitPlant({ streak = 0, size = 40 }) {
  const stage = plantStage(streak)
  const height = [0, 9, 18, 26][stage]
  return (
    <svg className="habit-plant" width={size * 0.9} height={size} viewBox="0 0 36 40" role="img" aria-label={`${streak} günlük seri: ${LABELS[stage]}`}>
      {stage === 0 && <ellipse cx="18" cy="31.5" rx="4" ry="3" fill="var(--leaf)" opacity=".6" />}
      {stage > 0 && (
        <g key={stage} className="plant-grow">
          <g className="plant-sway">
            <path d={`M18 34v-${height}`} stroke="var(--leaf)" strokeWidth="3" strokeLinecap="round" />
            <path d={`M18 ${34 - height * .35}c-10 0-12-7-12-8 8-2 12 3 12 8z`} fill="var(--leaf)" />
            {stage > 1 && <path d={`M18 ${34 - height * .65}c9 0 11-7 11-8-7-2-11 3-11 8z`} fill="var(--leaf)" />}
            {stage === 1 && <path d={`M18 ${34 - height}c6 0 8-5 8-6-5-1-8 2-8 6z`} fill="var(--leaf)" />}
            {stage === 3 && (
              <g transform={`translate(18 ${34 - height})`}>
                {[0, 72, 144, 216, 288].map((a) => <ellipse key={a} cy="-4.5" rx="3.2" ry="4.5" fill="var(--accent-2)" transform={`rotate(${a})`} />)}
                <circle r="2.8" fill="#ffd27a" />
              </g>
            )}
          </g>
        </g>
      )}
      <path d="M9 34h18l-3 6H12z" fill="var(--accent-2)" opacity=".75" />
    </svg>
  )
}
