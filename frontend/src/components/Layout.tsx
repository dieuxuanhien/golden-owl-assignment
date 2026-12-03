import { useState } from 'react'
import { NavLink, Outlet } from 'react-router-dom'

const MENU = [
  { to: '/', label: 'Dashboard', icon: '01', end: true },
  { to: '/search', label: 'Search scores', icon: '02' },
  { to: '/reports', label: 'Reports', icon: '03' },
]

export default function Layout() {
  const [open, setOpen] = useState(false)

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          <span className="brand-mark" aria-hidden="true">G</span>
          <div>
            <h1>G-Scores</h1>
            <p>National exam results</p>
          </div>
        </div>
        <button
          className="menu-toggle"
          type="button"
          onClick={() => setOpen((value) => !value)}
          aria-label="Toggle navigation"
          aria-expanded={open}
          aria-controls="primary-navigation"
        >
          <span aria-hidden="true">{open ? '×' : '☰'}</span>
        </button>
      </header>
      <div className="body">
        <aside className={`sidebar ${open ? 'open' : ''}`}>
          <p className="nav-label">WORKSPACE</p>
          <nav id="primary-navigation" aria-label="Primary navigation">
            {MENU.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) => (isActive ? 'active' : '')}
                onClick={() => setOpen(false)}
              >
                <span className="nav-icon" aria-hidden="true">{item.icon}</span>
                {item.label}
              </NavLink>
            ))}
          </nav>
        </aside>
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}