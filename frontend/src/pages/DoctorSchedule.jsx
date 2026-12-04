import { useEffect, useState } from 'react'
import { api, dateKey, showDate, showTime, STATUS_LABEL } from '../api.js'

export default function DoctorSchedule() {
  const [list, setList] = useState(null)
  const [error, setError] = useState('')

  const load = () => api('/api/doctor/appointments').then(setList).catch(e => setError(e.message))
  useEffect(() => { load() }, [])

  async function mark(a, status) {
    setError('')
    try { await api(`/api/doctor/appointments/${a.id}/status`, { method: 'POST', body: { status } }) } catch (e) { setError(e.message) }
    load()
  }

  async function cancel(a) {
    if (!window.confirm(`Cancel ${a.patientName}'s visit on ${showDate(a.date)} at ${showTime(a.time)}?`)) return
    setError('')
    try { await api(`/api/doctor/appointments/${a.id}/cancel`, { method: 'POST' }) } catch (e) { setError(e.message) }
    load()
  }

  if (!list) return <p className="muted">{error || 'Loading your schedule...'}</p>

  const today = dateKey(new Date())
  const todays = list.filter(a => a.date === today)
  const coming = list.filter(a => a.date > today && a.status === 'BOOKED')
  const earlier = list.filter(a => a.date < today || (a.date > today && a.status !== 'BOOKED')).reverse()

  return (
    <section>
      <h1>My schedule</h1>
      {error && <p className="error" role="alert">{error}</p>}
      <Group title="Today" empty="No visits today." items={todays} mark={mark} cancel={cancel} />
      <Group title="Coming up" empty="No upcoming visits." items={coming} mark={mark} cancel={cancel} />
      <Group title="Earlier" empty="Nothing earlier." items={earlier} mark={mark} cancel={cancel} />
    </section>
  )
}

function Group({ title, empty, items, mark, cancel }) {
  return (
    <>
      <h2>{title}</h2>
      {items.length === 0 && <p className="muted">{empty}</p>}
      <ul className="rows">
        {items.map(a => (
          <li key={a.id} className={a.status === 'BOOKED' ? 'row' : 'row done'}>
            <div><b>{a.patientName}</b><br />{showDate(a.date)} at {showTime(a.time)}</div>
            <div className="row-end">
              <span className={'tag ' + a.status.toLowerCase()}>{STATUS_LABEL[a.status] || a.status}</span>
              {a.canMark && <>
                <button className="ghost" onClick={() => mark(a, 'COMPLETED')}>Completed</button>
                <button className="ghost" onClick={() => mark(a, 'NO_SHOW')}>No-show</button>
              </>}
              {a.canCancel && <button className="ghost" onClick={() => cancel(a)}>Cancel</button>}
            </div>
          </li>
        ))}
      </ul>
    </>
  )
}
