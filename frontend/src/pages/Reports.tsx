import { useState } from 'react'
import { getSubjectLevelReport } from '../api/client'
import { useApi } from '../hooks/useApi'
import { LEVELS } from '../levels'

type ChartType = 'distribution' | 'subject-bars'

const CHART = { left: 72, right: 700, top: 24, bottom: 242 }
const CHART_HEIGHT = CHART.bottom - CHART.top
const CHART_WIDTH = CHART.right - CHART.left

function getAxisStep(maxValue: number) {
  if (maxValue <= 0) return 1

  const rawStep = Math.max(1, maxValue / 4)
  const magnitude = 10 ** Math.floor(Math.log10(rawStep))
  const normalizedStep = rawStep / magnitude
  const niceStep = normalizedStep <= 1 ? 1 : normalizedStep <= 2 ? 2 : normalizedStep <= 5 ? 5 : 10

  return niceStep * magnitude
}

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
                  const highestCount = Math.max(...counts.map((level) => level.count), 0)
                  const axisStep = getAxisStep(highestCount)
                  const axisMax = Math.max(axisStep, Math.ceil(highestCount / axisStep) * (axisStep)) + axisStep
                  const ticks = Array.from(
                    { length: Math.round(axisMax / axisStep) + 1 },
                    (_, index) => index * axisStep,
                  )
                  const slotWidth = CHART_WIDTH / counts.length
                  const barWidth = slotWidth * 0.48

                  return (
                    <section className="subject-bar-chart" key={row.subject}>
                      <div className="subject-bar-chart-heading">
                        <h4>{row.subjectName}</h4>
                        <span className="muted">{row.total.toLocaleString()}</span>
                      </div>
                      <svg
                        className="subject-bar-plot"
                        viewBox="0 0 720 300"
                        role="img"
                        aria-label={`${row.subjectName} score counts. Vertical axis shows number of students. ${counts.map((level) => `${level.label}: ${level.count.toLocaleString()}`).join(', ')}`}
                      >
                        {ticks.map((tick) => {
                          const y = CHART.bottom - (tick / axisMax) * CHART_HEIGHT

                          return (
                            <g key={tick}>
                              <line
                                x1={CHART.left}
                                y1={y}
                                x2={CHART.right}
                                y2={y}
                                className="subject-chart-gridline"
                              />
                              <text
                                x={CHART.left - 10}
                                y={y + 4}
                                textAnchor="end"
                                className="subject-chart-tick"
                              >
                                {tick.toLocaleString()}
                              </text>
                            </g>
                          )
                        })}
                        <line
                          x1={CHART.left}
                          y1={CHART.top}
                          x2={CHART.left}
                          y2={CHART.bottom}
                          className="subject-chart-axis"
                        />
                        <line
                          x1={CHART.left}
                          y1={CHART.bottom}
                          x2={CHART.right}
                          y2={CHART.bottom}
                          className="subject-chart-axis"
                        />
                        {counts.map((level, index) => {
                          const barHeight = (level.count / axisMax) * CHART_HEIGHT
                          const x = CHART.left + index * slotWidth + (slotWidth - barWidth) / 2
                          const y = CHART.bottom - barHeight
                          const centerX = x + barWidth / 2
                          const labelY = Math.max(CHART.top + 14, y - 8)

                          return (
                            <g key={level.key}>
                              <rect
                                x={x}
                                y={y}
                                width={barWidth}
                                height={barHeight}
                                rx="5"
                                fill={level.color}
                              >
                                <title>{`${level.label}: ${level.count.toLocaleString()} students`}</title>
                              </rect>
                              <text
                                x={centerX}
                                y={labelY}
                                textAnchor="middle"
                                className="subject-chart-value"
                              >
                                {level.count.toLocaleString()}
                              </text>
                              <text
                                x={centerX}
                                y={CHART.bottom + 27}
                                textAnchor="middle"
                                className="subject-chart-category"
                              >
                                {level.label}
                              </text>
                            </g>
                          )
                        })}
                      </svg>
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