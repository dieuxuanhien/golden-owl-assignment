import type { FormEvent } from 'react'
import { useState } from 'react'
import { getStudentScore } from '../api/client'
import type { StudentScoreResponse } from '../api/types'
import { fmt, LEVELS } from '../levels'

export default function SearchScores() {
  const [regNo, setRegNo] = useState('')
  const [fieldError, setFieldError] = useState('')
  const [result, setResult] = useState<StudentScoreResponse | null>(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const value = regNo.trim()
    setResult(null)
    setError('')
    if (!/^[0-9]{8}$/.test(value)) {
      setFieldError('Registration number must be exactly 8 digits.')
      return
    }
    setFieldError('')
    setLoading(true)
    try {
      setResult(await getStudentScore(value))
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Request failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <>
      <header className="page-heading">
        <h2>Search scores</h2>
        <p>Look up an individual student's 2024 examination results.</p>
      </header>
      <section className="card">
        <h3>Find a student</h3>
        <form onSubmit={handleSubmit} noValidate>
          <label className="form-label" htmlFor="regNo">Registration number</label>
          <div className="form-row">
            <input
              id="regNo"
              inputMode="numeric"
              autoComplete="off"
              aria-invalid={Boolean(fieldError)}
              aria-describedby={fieldError ? 'regNo-error' : 'regNo-hint'}
              maxLength={8}
              placeholder="Enter 8-digit number"
              value={regNo}
              onChange={(e) => {
                setRegNo(e.target.value.replace(/[^0-9]/g, ''))
                setFieldError('')
              }}
            />
            <button className="primary" type="submit" disabled={loading}>
              {loading ? 'Searching…' : 'Search scores'}
            </button>
          </div>
          {fieldError
            ? <p id="regNo-error" className="error" role="alert">{fieldError}</p>
            : <p id="regNo-hint" className="form-hint">Enter exactly 8 digits to search.</p>}
        </form>
      </section>

      <section className="card">
        <h3>Exam results</h3>
        {!result && !error && !loading && <p className="muted">Student scores will appear here after a search.</p>}
        {loading && <p className="muted" role="status">Looking up this registration number…</p>}
        {error && <p className="error" role="alert">{error}</p>}
        {result && (
          <>
            <div className="student-meta">
              <span>Registration number: <strong>{result.registrationNumber}</strong></span>
              {result.foreignLanguageCode && (
                <span>Foreign language code: <strong>{result.foreignLanguageCode}</strong></span>
              )}
            </div>
            {result.scores.length === 0
              ? <p className="muted">No subject scores are recorded for this student.</p>
              : (
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr><th>Subject</th><th>Score</th><th>Level</th></tr>
                    </thead>
                    <tbody>
                      {result.scores.map((s) => (
                        <tr key={s.subject}>
                          <td>{s.subjectName}</td>
                          <td>{fmt(s.score)}</td>
                          <td>
                            <span className={`badge lvl-${s.level}`}>
                              {LEVELS.find((l) => l.key === s.level)?.label ?? s.level}
                            </span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
          </>
        )}
      </section>
    </>
  )
}