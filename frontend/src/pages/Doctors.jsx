import { useEffect, useState } from 'react'
import { api, dateKey, showDate, showTime } from '../api.js'

const DAYS = 14   // same as the server's booking window

function nextDays() {
  const out = []
  const today = new Date()
  for (let i = 0; i < DAYS; i++) {
    out.push(new Date(today.getFullYear(), today.getMonth(), today.getDate() + i))
  }
  return out
}

export default function Doctors({ session }) {
  const [doctors, setDoctors] = useState(null)
  const [error, setError] = useState('')
  const [open, setOpen] = useState(null)   // the doctor whose booking panel is open

  useEffect(() => {
    api('/api/doctors').then(setDoctors).catch(e => setError(e.message))
  }, [])

  if (error) return <p className="error" role="alert">{error}</p>
  if (!doctors) return <p className="muted">Loading doctors... The first visit can take up to a minute while the free server wakes up.</p>

  return (
    <section>
      <h1>Book a doctor</h1>
      <p className="muted">Pick a doctor, a day and a free time. Each slot can be booked by one person only.</p>
      <ul className="doctors">
        {doctors.map(d => (
          <li key={d.id} className="doctor">
            <div className="doctor-head">
              <div>
                <h2>{d.name}</h2>
                <p className="muted">{d.specialty} &middot; {showTime(d.startTime)} to {showTime(d.endTime)} &middot; {d.slotMinutes} min visits</p>
              </div>
              <button className={open === d.id ? 'ghost' : 'primary'} onClick={() => setOpen(open === d.id ? null : d.id)}
                      aria-expanded={open === d.id}>
                {open === d.id ? 'Close' : 'Book'}
              </button>
            </div>
            {open === d.id && <BookingPanel doctor={d} session={session} />}
          </li>
        ))}
        {doctors.length === 0 && <li className="muted">No doctors are listed yet.</li>}
      </ul>
    </section>
  )
}

function BookingPanel({ doctor, session }) {
  const days = nextDays()
  const [day, setDay] = useState(dateKey(days[0]))
  const [slots, setSlots] = useState(null)
  const [time, setTime] = useState(null)
  const [message, setMessage] = useState(null)   // { ok: boolean, text: string }
  const [busy, setBusy] = useState(false)

  function loadSlots(d = day) {
    setSlots(null)
    api(`/api/doctors/${doctor.id}/slots?date=${d}`)
      .then(setSlots)
      .catch(e => setMessage({ ok: false, text: e.message }))
  }

  useEffect(() => { setTime(null); loadSlots(day) /* eslint-disable-next-line react-hooks/exhaustive-deps */ }, [day])

  async function book() {
    if (!session) { window.location.hash = '#/login'; return }
    setBusy(true); setMessage(null)
    try {
      await api('/api/appointments', { method: 'POST', body: { doctorId: doctor.id, date: day, time } })
      setMessage({ ok: true, text: `Booked: ${showDate(day)} at ${showTime(time)}. See it under My appointments.` })
      setTime(null)
    } catch (e) {
      setMessage({ ok: false, text: e.message })
      setTime(null)
    } finally {
      setBusy(false)
      loadSlots()   // always show the real, current slots
    }
  }

  const freeCount = slots ? slots.filter(s => s.available).length : 0

  return (
    <div className="panel">
      <div className="dayrow" role="group" aria-label="Choose a day">
        {days.map(d => {
          const key = dateKey(d)
          return (
            <button key={key} className="day" aria-pressed={key === day} onClick={() => setDay(key)}>
              <span>{d.toLocaleDateString('en-IN', { weekday: 'short' })}</span>
              <b>{d.getDate()}</b>
              <span>{d.toLocaleDateString('en-IN', { month: 'short' })}</span>
            </button>
          )
        })}
      </div>

      {!slots ? <p className="muted">Loading times...</p> : (
        <>
          <p className="muted">{freeCount > 0 ? `${freeCount} free on ${showDate(day)}` : `No free times on ${showDate(day)}. Try another day.`}</p>
          <div className="slots" role="group" aria-label="Choose a time">
            {slots.map(s => (
              <button key={s.time} className="slot" disabled={!s.available} aria-pressed={time === s.time}
                      onClick={() => setTime(s.time)}>
                {showTime(s.time)}
              </button>
            ))}
          </div>
        </>
      )}

      {message && <p className={message.ok ? 'ok' : 'error'} role="status">{message.text}</p>}

      <div className="confirm">
        <button className="primary" disabled={!time || busy} onClick={book}>
          {busy ? 'Booking...' : session ? (time ? `Book ${showTime(time)}` : 'Choose a time') : 'Log in to book'}
        </button>
      </div>
    </div>
  )
}
