import { useState } from 'react'
import { getTopStudents } from '../api/client'
import { useApi } from '../hooks/useApi'
import { fmt } from '../levels'
import type { Subject, SubjectGroup, TopStudent } from '../api/types'

const scoreOf = (student: TopStudent, subject: Subject) =>
  student.scores.find((score) => score.subject === subject)?.score

const GROUPS: Record<SubjectGroup, Subject[]> = {
  A: ['MATH', 'PHYSICS', 'CHEMISTRY'],
  B: ['MATH', 'CHEMISTRY', 'BIOLOGY'],
  C: ['LITERATURE', 'HISTORY', 'GEOGRAPHY'],
  D: ['MATH', 'LITERATURE', 'FOREIGN_LANGUAGE'],
}

const GROUP_OPTIONS: SubjectGroup[] = ['A', 'B', 'C', 'D']

export default function Dashboard() {
  const [group, setGroup] = useState<SubjectGroup>('A')
  const { data, loading, error } = useApi(() => getTopStudents(group, 10), [group])
  const selectedSubjects = GROUPS[group]
  const subjectNames = selectedSubjects.map(
    (subject) => data?.[0]?.scores.find((score) => score.subject === subject)?.subjectName,
  )
  const hasSubjectNames = subjectNames.every(
    (name): name is string => typeof name === 'string' && name.trim().length > 0,
  )
  const description = hasSubjectNames
    ? `Ranked by ${subjectNames.join(', ')} total.`
    : loading
      ? 'Loading subject names…'
      : 'Subject names are unavailable.'

  return (
    <>
      <header className="page-heading">
        <h2>Dashboard</h2>
        <p>Explore top exam results and subject performance.</p>
      </header>
      <section className="card">
        <div className="dashboard-card-heading">
          <div>
            <h3>Top 10 · Group {group}</h3>
            <p className="muted">
              {hasSubjectNames
                ? <>Ranked by {subjectNames.map((name, index) => (
                    <span lang="vi" key={selectedSubjects[index]}>
                      {index > 0 ? ', ' : ''}{name}
                    </span>
                  ))} total.</>
                : description}
            </p>
          </div>
          <label className="group-select">
            <span>Choose group</span>
            <select value={group} onChange={(event) => setGroup(event.target.value as SubjectGroup)}>
              {GROUP_OPTIONS.map((item) => (
                <option key={item} value={item}>Group {item}</option>
              ))}
            </select>
          </label>
        </div>
        {loading && <p className="muted" role="status">Loading top students…</p>}
        {error && <p className="error" role="alert">{error}</p>}
        {!loading && !error && data?.length === 0 && <p className="muted">No students are available for this report.</p>}
        {!loading && !error && data && data.length > 0 && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>#</th>
                  <th>SBD</th>
                  {selectedSubjects.map((subject, index) => (
                    <th key={subject} lang="vi">{subjectNames[index] ?? 'Subject'}</th>
                  ))}
                  <th>Total</th>
                </tr>
              </thead>
              <tbody>
                {data.map((student) => (
                  <tr key={student.registrationNumber}>
                    <td>{student.rank}</td>
                    <td>{student.registrationNumber}</td>
                    {selectedSubjects.map((subject) => (
                      <td key={subject}>{fmt(scoreOf(student, subject))}</td>
                    ))}
                    <td><strong>{fmt(student.totalScore)}</strong></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  )
}