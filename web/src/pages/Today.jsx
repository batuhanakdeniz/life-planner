import { useCallback, useEffect, useState } from 'react'
import { api } from '../api.js'
import { addDays, formatDate, MOODS, PRIORITY, startOfWeek, today } from '../util.js'
import { PaymentRow } from './finance/PaymentsView.jsx'
import HeroBanner from '../design/HeroBanner.jsx'
import HabitPlant from '../design/HabitPlant.jsx'
import { InkStamp, RewardToast, StreakFlame, WeekSummary } from '../design/Rewards.jsx'

export default function Today() {
  const [date, setDate] = useState(today())
  const [data, setData] = useState(null)
  const [error, setError] = useState(null)
  const [newTask, setNewTask] = useState('')
  // Ödül anı: işaretlenen şeye göre kısa bir bildirim (sayaç her artışta bir kez gösterir)
  const [reward, setReward] = useState({ n: 0, text: '' })
  const celebrate = (text) => setReward((r) => ({ n: r.n + 1, text }))

  const load = useCallback(() => {
    api.dashboard(date).then(setData).catch((e) => setError(e.message))
  }, [date])

  useEffect(load, [load])

  const run = (fn) => fn().then(load).catch((e) => setError(e.message))

  const addTask = (e) => {
    e.preventDefault()
    if (!newTask.trim()) return
    run(() => api.createTask({ title: newTask.trim(), dueDate: date }))
    setNewTask('')
  }

  if (!data) return error ? <div className="error">{error}</div> : <p className="muted">Yükleniyor…</p>

  const { summary, tasks, habits, activeGoals, journal, duePayments } = data
  const scheduledHabits = habits.filter((h) => h.scheduled)
  const isToday = date === today()

  return (
    <>
      <RewardToast trigger={reward.n}>{reward.text}</RewardToast>
      <HeroBanner
        subtitle={formatDate(date)}
        summary={daySummary(summary, isToday)}
        actions={<>
          <button className="btn" aria-label="Önceki gün" onClick={() => setDate(addDays(date, -1))}>‹</button>
          {!isToday && <button className="btn" onClick={() => setDate(today())}>Bugün</button>}
          <button className="btn" aria-label="Sonraki gün" onClick={() => setDate(addDays(date, 1))}>›</button>
        </>}
      />

      {error && <div className="error" onClick={() => setError(null)}>{error}</div>}

      {isSunday(date) && <WeekCard sunday={date} habits={habits} />}

      <div className="stats">
        <Stat value={`${summary.tasksDone}/${summary.tasksTotal}`} label="Görev tamamlandı" />
        <Stat value={`${summary.habitsDone}/${summary.habitsScheduled}`} label="Alışkanlık yapıldı" />
        <Stat value={activeGoals.length} label="Aktif hedef" />
        <Stat value={journal?.mood ? MOODS[journal.mood - 1] : '—'} label="Ruh hali" plain />
      </div>

      {duePayments?.length > 0 && (
        <section className="card due-card" style={{ marginBottom: 20 }}>
          <div className="row" style={{ marginBottom: 4 }}>
            <h2 style={{ margin: 0 }}>💳 Yaklaşan ödemeler</h2>
            <div className="spacer" />
            <a className="muted" href="#finance" onClick={() => { try { localStorage.setItem('financeView', 'payments') } catch { /* yoksay */ } }}>Tümü →</a>
          </div>
          <ul className="list">{duePayments.map((p) => <PaymentRow key={p.id} p={p} run={run} compact />)}</ul>
        </section>
      )}

      <div className="grid-2">
        <section className="card">
          <h2>✓ Görevler</h2>
          <form className="row" onSubmit={addTask} style={{ marginBottom: 8 }}>
            <input style={{ flex: 1 }} placeholder="Yeni görev ekle…" value={newTask} onChange={(e) => setNewTask(e.target.value)} />
            <button className="btn primary">Ekle</button>
          </form>
          <ul className="list">
            {tasks.length === 0 && <li className="empty">Bu gün için görev yok 🎉</li>}
            {tasks.map((t) => (
              <li key={t.id} className={`item ${t.completed ? 'done' : ''}`}>
                <input type="checkbox" className="check" checked={t.completed}
                  onChange={() => {
                    if (!t.completed) celebrate('Görev tamam')
                    run(() => api.setTaskDone(t.id, !t.completed))
                  }} />
                <span className="title">{t.title}</span>
                {t.overdue && <span className="tag overdue">Gecikti</span>}
                {t.goalTitle && <span className="tag goal">🎯 {t.goalTitle}</span>}
                {t.priority !== 'MEDIUM' && <span className={`tag ${t.priority}`}>{PRIORITY[t.priority]}</span>}
              </li>
            ))}
          </ul>
        </section>

        <section className="card">
          <h2>🔁 Alışkanlıklar</h2>
          <ul className="list">
            {scheduledHabits.length === 0 && <li className="empty">Bugüne planlı alışkanlık yok</li>}
            {scheduledHabits.map((h) => (
              <li key={h.id} className="item" style={{ '--hc': h.color || undefined }}>
                <InkStamp done={h.doneOnDate} color={h.color || undefined}
                  label={`${h.name}: ${h.doneOnDate ? 'işareti kaldır' : 'yapıldı olarak işaretle'}`}
                  onToggle={(done) => {
                    if (done && isToday) celebrate(`${h.name}: ${h.currentStreak + 1} günlük seri`)
                    run(() => api.setHabitDone(h.id, date, done))
                  }} />
                <div className="title">
                  <div>{h.icon && <span aria-hidden="true" style={{ marginRight: 6 }}>{h.icon}</span>}{h.name}</div>
                  <div className="dots" style={{ marginTop: 4 }}>
                    {h.last7Days.map((d) => (
                      <span key={d.date} title={d.date} className={`dot ${d.done ? 'done' : ''} ${d.scheduled ? '' : 'off'}`} />
                    ))}
                  </div>
                </div>
                <StreakFlame days={h.currentStreak} />
                <HabitPlant streak={h.currentStreak} />
              </li>
            ))}
          </ul>
        </section>

        <section className="card">
          <h2>🎯 Aktif hedefler</h2>
          {activeGoals.length === 0 && <p className="empty">Henüz hedef yok</p>}
          {activeGoals.map((g) => (
            <div key={g.id} style={{ marginBottom: 14 }}>
              <div className="row" style={{ marginBottom: 6 }}>
                <span>{g.title}</span>
                <div className="spacer" />
                <span className="muted">%{g.progress}</span>
              </div>
              <div className="progress"><div style={{ width: `${g.progress}%` }} /></div>
            </div>
          ))}
        </section>

        <JournalCard date={date} entry={journal} onSaved={load} onError={setError} />
      </div>
    </>
  )
}

function daySummary({ tasksTotal, tasksDone }, isToday) {
  const day = isToday ? 'Bugün' : 'Bu gün'
  if (tasksTotal === 0) return `${day} için görev yok.`
  if (tasksDone === tasksTotal) return `${tasksTotal} görevin tamamı bitti.`
  return `${tasksTotal} görevden ${tasksDone} tanesi tamam.`
}

function isSunday(iso) {
  const [y, m, d] = iso.split('-').map(Number)
  return new Date(y, m - 1, d).getDay() === 0
}

/**
 * Pazar günü haftayı kapatan özet. Alışkanlıkların son 7 günü (Pzt–Paz) bu haftaya denk gelir;
 * en az bir alışkanlığın yapıldığı gün "dolu gün" sayılır.
 */
function WeekCard({ sunday, habits }) {
  const [tasksDone, setTasksDone] = useState(null)
  const monday = startOfWeek(sunday)
  useEffect(() => {
    api.tasksInRange(monday, sunday).then((ts) => setTasksDone(ts.filter((t) => t.completed).length)).catch(() => setTasksDone(null))
  }, [monday, sunday])

  const activeDays = new Set(habits.flatMap((h) => h.last7Days.filter((d) => d.done).map((d) => d.date))).size
  const best = habits.reduce((a, h) => (h.currentStreak > (a?.currentStreak ?? 0) ? h : a), null)
  const parts = []
  if (tasksDone != null) parts.push(`${tasksDone} görev tamamlandı`)
  if (best) parts.push(`en uzun seri ${best.name}: ${best.currentStreak} gün`)
  if (activeDays === 0 && !tasksDone) return null

  return (
    <div style={{ marginBottom: 20 }}>
      <WeekSummary daysDone={activeDays} title={activeDays >= 5 ? 'Güzel bir hafta oldu' : 'Hafta kapanıyor'}>
        {parts.length ? `Bu hafta ${parts.join(', ')}.` : null}
      </WeekSummary>
    </div>
  )
}

function Stat({ value, label, plain }) {
  return (
    <div className="card stat">
      <div className={`value ${plain ? 'plain' : ''}`}>{value}</div>
      <div className="label">{label}</div>
    </div>
  )
}

function JournalCard({ date, entry, onSaved, onError }) {
  const [content, setContent] = useState(entry?.content ?? '')
  const [mood, setMood] = useState(entry?.mood ?? null)

  useEffect(() => {
    setContent(entry?.content ?? '')
    setMood(entry?.mood ?? null)
  }, [entry, date])

  const save = (m = mood) => api.saveJournal(date, { content, mood: m }).then(onSaved).catch((e) => onError(e.message))

  return (
    <section className="card">
      <h2>📓 Günün notu</h2>
      <div className="moods" style={{ marginBottom: 10 }}>
        {MOODS.map((m, i) => (
          <button key={m} className={mood === i + 1 ? 'on' : ''} onClick={() => { setMood(i + 1); save(i + 1) }}>{m}</button>
        ))}
      </div>
      <textarea style={{ minHeight: 100 }} placeholder="Bugün nasıl geçti?" value={content}
        onChange={(e) => setContent(e.target.value)} onBlur={() => content !== (entry?.content ?? '') && save()} />
      <p className="muted">Alandan çıkınca otomatik kaydedilir.</p>
    </section>
  )
}
