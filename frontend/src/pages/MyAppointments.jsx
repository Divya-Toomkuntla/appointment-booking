import { useEffect, useState } from 'react'
import { api, showDate, showTime } from '../api.js'

export default function MyAppointments() {
  const [list, setList] = useState(null)
  const [error, setError] = useState('')

  const load = () => api('/api/appointments/mine').then(setList).catch(e => setError(e.message))
  useEffect(() => { load() }, [])

  async function cancel(a) {
    if (!window.confirm(`Cancel your visit with ${a.doctorName} on ${showDate(a.date)} at ${showTime(a.time)}?`)) return
    setError('')
    try { await api(`/api/appointments/${a.id}/cancel`, { method: 'POST' }) } catch (e) { setError(e.message) }
    load()
  }

  if (!list) return <p className="muted">{error || 'Loading your appointments...'}</p>

  return (
    <section>
      <h1>My appointments</h1>
      {error && <p className="error" role="alert">{error}</p>}
      {list.length === 0 && <p className="muted">You have nothing booked yet. <a href="#/">Find a doctor</a>.</p>}
      <ul className="rows">
        {list.map(a => (
          <li key={a.id} className={a.status === 'CANCELLED' ? 'row done' : 'row'}>
            <div>
              <b>{a.doctorName}</b> <span className="muted">{a.specialty}</span><br />
              {showDate(a.date)} at {showTime(a.time)}
            </div>
            <div className="row-end">
              <span className={'tag ' + a.status.toLowerCase()}>{a.status === 'BOOKED' ? 'Booked' : 'Cancelled'}</span>
              {a.canCancel && <button className="ghost" onClick={() => cancel(a)}>Cancel</button>}
            </div>
          </li>
        ))}
      </ul>
    </section>
  )
}
