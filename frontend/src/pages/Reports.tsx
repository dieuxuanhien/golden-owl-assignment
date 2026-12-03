import { useState } from 'react'
import { getSubjectLevelReport } from '../api/client'
import { useApi } from '../hooks/useApi'
import { LEVELS } from '../levels'

type ChartType = 'distribution' | 'subject-bars'

export default function Reports() {
  const { data, loading, error } = useApi(getSubjectLevelReport, [])
  const [chartType, setChartType] = useState<ChartType>('distribution')

  return (
    <>
      <header className="page-heading">
        <h2>Score reports</h2>
        <p>Compare score-level distributions across subjects.</p>
      </header>
      <section className="card">
        <div className="chart-toolbar">
          <div>
            <h3>Students by score level</h3>
            <p className="muted">Compare the number of students in each score range.</p>
          </div>
          <label className="chart-type-select">
            <span>Choose chart type</span>
            <select
              value={chartType}
              onChange={(event) => setChartType(event.target.value as ChartType)}
            >
              <option value="distribution">Score distribution</option>
              <option value="subject-bars">Bars by subject</option>
            </select>
          </label>
        </div>
        {loading && <p className="muted" role="status">Loading the report…</p>}
        {error && <p className="error" role="alert">{error}</p>}
        {data?.length === 0 && <p className="muted">No report data is available yet.</p>}
        {data && data.length > 0 && (
          <>
            {chartType === 'distribution' ? (
              <>
                <div className="report-chart" aria-label="Score level distribution by subject">
                  {data.map((row) => (
                    <div className="report-chart-row" key={row.subject}>
                      <div className="report-chart-label">
                        <span>{row.subjectName}</span>
                        <span className="muted">{row.total.toLocaleString()} </span>
                      </div>
                      <div
                        className="report-chart-bar"
                        role="img"
                        aria-label={`${row.subjectName}: ${row.levels.map((level) => `${level.label} ${level.count.toLocaleString()}`).join(', ')}`}
                      >
                        {LEVELS.map((level) => {
                          const count = row.levels.find((item) => item.level === level.key)?.count ?? 0
                          const width = row.total > 0 ? (count / row.total) * 100 : 0

                          return (
                            <span
                              key={level.key}
                              className="report-chart-segment"
                              style={{ width: `${width}%`, backgroundColor: level.color }}
                              title={`${level.label}: ${count.toLocaleString()}`}
                            />
                          )
                        })}
                      </div>
                    </div>
                  ))}
                </div>
                <div className="report-chart-legend" aria-label="Score levels">
                  {LEVELS.map((level) => (
                    <span key={level.key}>
                      <i style={{ backgroundColor: level.color }} />
                      {level.label}
                    </span>
                  ))}
                </div>
              </>
            ) : (
              <div className="subject-bar-charts" aria-label="Score counts by subject">
                {data.map((row) => {
                  const counts = LEVELS.map((level) => ({
                    ...level,
                    count: row.levels.find((item) => item.level === level.key)?.count ?? 0,
                  }))
                  const maxCount = Math.max(...counts.map((level) => level.count), 0)

                  return (
                    <section className="subject-bar-chart" key={row.subject}>
                      <div className="subject-bar-chart-heading">
                        <h4>{row.subjectName}</h4>
                        <span className="muted">{row.total.toLocaleString()}</span>
                      </div>
                      <div className="subject-bar-chart-plot" role="img"
                        aria-label={`${row.subjectName}: ${counts.map((level) => `${level.label} ${level.count.toLocaleString()}`).join(', ')}`}>
                        {counts.map((level) => {
                          const height = maxCount > 0 ? (level.count / maxCount) * 100 : 0

                          return (
                            <div className="subject-bar-column" key={level.key}>
                              <span className="subject-bar-value">{level.count.toLocaleString()}</span>
                              <div className="subject-bar-track">
                                <span
                                  className="subject-bar-fill"
                                  style={{ height: `${height}%`, backgroundColor: level.color }}
                                />
                              </div>
                              <span className="subject-bar-label">{level.label}</span>
                            </div>
                          )
                        })}
                      </div>
                    </section>
                  )
                })}
              </div>
            )}
          </>
        )}
      </section>

      {data && data.length > 0 && (
        <section className="card">
          <h3>Subject totals</h3>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Subject</th>
                  {LEVELS.map((l) => <th key={l.key}>{l.label}</th>)}
                  <th>Total taken</th>
                  <th>Not taken</th>
                  <th>Registered</th>
                </tr>
              </thead>
              <tbody>
                {data.map((row) => (
                  <tr key={row.subject}>
                    <td>{row.subjectName}</td>
                    {row.levels.map((l) => <td key={l.level}>{l.count.toLocaleString()}</td>)}
                    <td><strong>{row.total.toLocaleString()}</strong></td>
                    <td>{(row.registeredTotal - row.total).toLocaleString()}</td>
                    <td>{row.registeredTotal.toLocaleString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </>
  )
}