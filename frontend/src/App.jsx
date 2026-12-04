import { useEffect, useState } from 'react'
import { api, clearSession, getSession, saveSession, ROLE_HOME } from './api.js'
import Doctors from './pages/Doctors.jsx'
import Login from './pages/Login.jsx'
import MyAppointments from './pages/MyAppointments.jsx'
import Admin from './pages/Admin.jsx'
import DoctorSchedule from './pages/DoctorSchedule.jsx'

// Tiny hash router: the address ends with #/login, #/mine or #/admin.
function useRoute() {
  const read = () => window.location.hash.replace(/^#/, '') || '/'
  const [route, setRoute] = useState(read)
  useEffect(() => {
    const onChange = () => { setRoute(read()); window.scrollTo(0, 0) }
    window.addEventListener('hashchange', onChange)
    return () => window.removeEventListener('hashchange', onChange)
  }, [])
  return route
}

export default function App() {
  const route = useRoute()
  const [session, setSession] = useState(getSession())

  // If the saved token is old or wrong, forget it
  useEffect(() => {
    if (!session) return
    api('/api/me').catch(err => { if (err.status === 401) logout() })
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  function login(s) { saveSession(s); setSession(s); window.location.hash = ROLE_HOME[s.role] || '#/' }
  function logout() { clearSession(); setSession(null); window.location.hash = '#/' }

  const isAdmin = session?.role === 'ROLE_ADMIN'
  const isDoctor = session?.role === 'ROLE_DOCTOR'
  const isPatient = session && !isAdmin && !isDoctor
  let page
  if (route === '/login') page = <Login onLogin={login} />
  else if (route === '/mine') page = session ? <MyAppointments /> : <Login onLogin={login} note="Log in to see your appointments." />
  else if (route === '/doctor') page = isDoctor ? <DoctorSchedule /> : <Login onLogin={login} note="Doctors only. Log in with your doctor account." />
  else if (route === '/admin') page = isAdmin ? <Admin /> : <Login onLogin={login} note="Admins only. Log in with the admin account." />
  else page = <Doctors session={session} />

  const link = (to, label) => (
    <a href={'#' + to} aria-current={route === to ? 'page' : undefined}>{label}</a>
  )

  return (
    <>
      <header className="top">
        <a className="brand" href="#/"><span className="mark">+</span> CareSlot</a>
        <nav>
          {!isDoctor && link('/', 'Doctors')}
          {isPatient && link('/mine', 'My appointments')}
          {isDoctor && link('/doctor', 'My schedule')}
          {isAdmin && link('/admin', 'Manage')}
          {session
            ? <button className="ghost" onClick={logout}>Log out ({session.name.split(' ')[0]})</button>
            : link('/login', 'Log in')}
        </nav>
      </header>
      <main>{page}</main>
      <footer>Portfolio project by Divya Toomkuntla. React, Spring Boot, MySQL.</footer>
    </>
  )
}
