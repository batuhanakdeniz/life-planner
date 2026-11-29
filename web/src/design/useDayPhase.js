import { useEffect, useState } from 'react'

export const PHASES = {
  morning: { greeting: 'Günaydın' },
  noon: { greeting: 'İyi günler' },
  evening: { greeting: 'İyi akşamlar' },
  night: { greeting: 'İyi geceler' },
}

export function phaseOf(hour) {
  if (hour >= 6 && hour < 11) return 'morning'
  if (hour >= 11 && hour < 17) return 'noon'
  if (hour >= 17 && hour < 20) return 'evening'
  return 'night'
}

/** Güneşin (gece ayın) gökteki yeri: yatayda % ve tepeden % olarak. */
export function orbPosition(hour) {
  const night = hour < 6 || hour >= 20
  const t = night ? ((hour + 4) % 24) / 10 : (hour - 6) / 14
  return { x: 46 + 44 * t, y: 52 - Math.sin(Math.PI * Math.min(t, 1)) * 38 }
}

const nowHour = () => new Date().getHours() + new Date().getMinutes() / 60

/** Yerel saate göre gün dilimi; dakikada bir güncellenir. */
export function useDayPhase(override) {
  const [clock, setHour] = useState(nowHour)
  useEffect(() => {
    const id = setInterval(() => setHour(nowHour()), 60_000)
    return () => clearInterval(id)
  }, [])
  const hour = override ?? clock
  const phase = phaseOf(hour)
  return { hour, phase, greeting: PHASES[phase].greeting }
}
