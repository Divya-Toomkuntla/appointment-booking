import { useEffect, useState } from 'react'
import { api, showDate, showTime, STATUS_LABEL } from '../api.js'

const EMPTY = { name: '', specialty: '', startTime: '09:00', endTime: '13:00', slotMinutes: 30 }

export default function Admin() {
  const [doctors, setDoctors] = useState(null)
  const [appts, setAppts] = useState(null)
  const [form, setForm] = useState(EMPTY)
  const [editing, setEditing] = useState(null)   // id of the doctor being changed
  const [stats, setStats] = useState(null)
  const [loginFor, setLoginFor] = useState(null)   // id of the doctor getting a login
  const [loginForm, setLoginForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')

  async function load() {
    try {
      setDoctors(await api('/api/admin/doctors'))
      setAppts(await api('/api/admin/appointments'))
      setStats(await api('/api/admin/stats'))
    } catch (e) { setError(e.message) }
  }
  useEffect(() => { load() }, [])

  const set = k => e => setForm({ ...form, [k]: e.target.value })

  async function save(e) {
    e.preventDefault()
    setError('')
    const body = { ...form, slotMinutes: Number(form.slotMinutes) }
    try {
      if (editing) await api('/api/admin/doctors/' + editing, { method: 'PUT', body })
      else await api('/api/admin/doctors', { method: 'POST', body })
      setForm(EMPTY); setEditing(null)
      load()
    } catch (err) { setError(err.message) }
  }

  function edit(d) {
    setEditing(d.id)
    setForm({ name: d.name, specialty: d.specialty, startTime: d.startTime.slice(0, 5),
              endTime: d.endTime.slice(0, 5), slotMinutes: d.slotMinutes })
    window.scrollTo(0, 0)
  }

  async function toggle(d) {
    try { await api(`/api/admin/doctors/${d.id}/toggle`, { method: 'POST' }) } catch (e) { setError(e.message) }
    load()
  }

  async function createLogin(e) {
    e.preventDefault()
    setError('')
    try {
      await api(`/api/admin/doctors/${loginFor}/login`, { method: 'POST', body: loginForm })
      setLoginFor(null); setLoginForm({ email: '', password: '' })
      load()
    } catch (err) { setError(err.message) }
  }

  async function cancel(a) {
    if (!window.confirm(`Cancel ${a.patientName}'s visit with ${a.doctorName}?`)) return
    try { await api(`/api/admin/appointments/${a.id}/cancel`, { method: 'POST' }) } catch (e) { setError(e.message) }
    load()
  }

  if (!doctors || !appts) return <p className="muted">{error || 'Loading...'}</p>

  return (
    <section>
      <h1>Manage the clinic</h1>
      {error && <p className="error" role="alert">{error}</p>}

      {stats && (
        <div className="stats">
          <div><b>{stats.today}</b><span>today</span></div>
          <div><b>{stats.booked}</b><span>booked</span></div>
          <div><b>{stats.completed}</b><span>completed</span></div>
          <div><b>{stats.noShow}</b><span>no-show</span></div>
          <div><b>{stats.cancelled}</b><span>cancelled</span></div>
        </div>
      )}

      <h2>{editing ? 'Change doctor' : 'Add a doctor'}</h2>
      <form onSubmit={save} className="grid-form">
        <label>Name<input value={form.name} onChange={set('name')} maxLength={100} required /></label>
        <label>Specialty<input value={form.specialty} onChange={set('specialty')} maxLength={100} required /></label>
        <label>Starts<input type="time" value={form.startTime} onChange={set('startTime')} required /></label>
        <label>Ends<input type="time" value={form.endTime} onChange={set('endTime')} required /></label>
        <label>Minutes per visit<input type="number" min="10" max="120" value={form.slotMinutes} onChange={set('slotMinutes')} required /></label>
        <div className="form-actions">
          <button className="primary">{editing ? 'Save changes' : 'Add doctor'}</button>
          {editing && <button type="button" className="ghost" onClick={() => { setEditing(null); setForm(EMPTY) }}>Stop editing</button>}
        </div>
      </form>

      <h2>Doctors</h2>
      <ul className="rows">
        {doctors.map(d => (
          <li key={d.id} className={d.active ? 'row' : 'row done'}>
            <div><b>{d.name}</b> <span className="muted">{d.specialty}</span><br />
              {showTime(d.startTime)} to {showTime(d.endTime)}, {d.slotMinutes} min</div>
            <div className="row-end">
              {d.loginEmail
                ? <span className="muted">Login: {d.loginEmail}</span>
                : <button className="ghost" onClick={() => { setLoginFor(loginFor === d.id ? null : d.id); setLoginForm({ email: '', password: '' }) }}>Create login</button>}
              <button className="ghost" onClick={() => edit(d)}>Edit</button>
              <button className="ghost" onClick={() => toggle(d)}>{d.active ? 'Hide' : 'Show'}</button>
            </div>
            {loginFor === d.id && (
              <form onSubmit={createLogin} className="grid-form login-form">
                <label>Doctor's email<input type="email" value={loginForm.email} onChange={e => setLoginForm({ ...loginForm, email: e.target.value })} required /></label>
                <label>Password (6+ characters)<input type="text" minLength={6} value={loginForm.password} onChange={e => setLoginForm({ ...loginForm, password: e.target.value })} required /></label>
                <div className="form-actions"><button className="primary">Create login</button></div>
              </form>
            )}
          </li>
        ))}
      </ul>

      <h2>All appointments</h2>
      {appts.length === 0 && <p className="muted">No appointments yet.</p>}
      <ul className="rows">
        {appts.map(a => (
          <li key={a.id} className={a.status === 'BOOKED' ? 'row' : 'row done'}>
            <div><b>{a.patientName}</b> with {a.doctorName}<br />{showDate(a.date)} at {showTime(a.time)}</div>
            <div className="row-end">
              <span className={'tag ' + a.status.toLowerCase()}>{STATUS_LABEL[a.status] || a.status}</span>
              {a.canCancel && <button className="ghost" onClick={() => cancel(a)}>Cancel</button>}
            </div>
          </li>
        ))}
      </ul>
    </section>
  )
}
