// All calls to the Spring Boot API live here.
const BASE = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '')

export function getSession() {
  try { return JSON.parse(localStorage.getItem('session')) } catch { return null }
}
export function saveSession(s) {
  try { localStorage.setItem('session', JSON.stringify(s)) } catch { /* private mode */ }
}
export function clearSession() {
  try { localStorage.removeItem('session') } catch { /* private mode */ }
}

// Turns any error body from the API into one readable sentence.
function messageFrom(data, status) {
  if (data && typeof data.message === 'string' && data.message) return data.message
  if (data && typeof data === 'object') {
    const first = Object.values(data).find(v => typeof v === 'string')
    if (first) return first
  }
  if (status === 401) return 'Please log in again.'
  return 'Something went wrong. Please try again.'
}

export async function api(path, { method = 'GET', body } = {}) {
  const headers = {}
  const session = getSession()
  if (session?.token) headers.Authorization = 'Bearer ' + session.token
  if (body) headers['Content-Type'] = 'application/json'

  let res
  try {
    res = await fetch(BASE + path, { method, headers, body: body ? JSON.stringify(body) : undefined })
  } catch {
    throw new Error('Cannot reach the server. It may be waking up - wait a minute and try again.')
  }
  const data = await res.json().catch(() => null)
  if (!res.ok) {
    const err = new Error(messageFrom(data, res.status))
    err.status = res.status
    throw err
  }
  return data
}

// ---- small helpers used by several pages ----
export function dateKey(d) {   // 2026-12-01, in the browser's own time zone
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${m}-${day}`
}
export function showTime(t) {  // "14:30:00" -> "2:30 PM"
  const [h, m] = String(t).split(':').map(Number)
  return `${h % 12 === 0 ? 12 : h % 12}:${String(m).padStart(2, '0')} ${h < 12 ? 'AM' : 'PM'}`
}
export function showDate(key) { // "2026-12-01" -> "Tue, 1 Dec 2026"
  const [y, m, d] = key.split('-').map(Number)
  return new Date(y, m - 1, d).toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' })
}

export const STATUS_LABEL = { BOOKED: 'Booked', CANCELLED: 'Cancelled', COMPLETED: 'Completed', NO_SHOW: 'No-show' }
export const ROLE_HOME = { ROLE_ADMIN: '#/admin', ROLE_DOCTOR: '#/doctor', ROLE_PATIENT: '#/mine' }
