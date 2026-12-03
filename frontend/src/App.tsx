
import './App.css'
import { Link, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import Dashboard from './pages/Dashboard'
import Reports from './pages/Reports'
import SearchScores from './pages/SearchScores'

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<Dashboard />} />
        <Route path="search" element={<SearchScores />} />
        <Route path="reports" element={<Reports />} />
        <Route
          path="*"
          element={
            <section className="card empty-state">
              <span className="empty-state-icon" aria-hidden="true">?</span>
              <h2>Page not found</h2>
              <p className="muted">The page you requested doesn't exist.</p>
              <Link className="primary-link" to="/">Back to dashboard</Link>
            </section>
          }
        />
      </Route>
    </Routes>
  )
}
