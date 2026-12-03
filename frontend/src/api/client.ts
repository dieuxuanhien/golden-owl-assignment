import type {
    StudentScoreResponse,
    SubjectGroup,
    SubjectLevelReport,
    TopStudent,
} from './types'


const BASE = import.meta.env.VITE_API_BASE_URL || ''

async function get<T>(path: string): Promise<T> {
    const response = await fetch(`${BASE}${path}`)
    const body: unknown = await response.json().catch(() => null)
    if (!response.ok){
        const message = 
        typeof body === 'object' && body !== null && 'message' in body && typeof body.message === 'string'
            ? body.message
            : response.statusText || `Request failed (${response.status})`
        throw new Error(message)
    }
    return body as T
}

export async function getStudentScore(registrationNumber: string): Promise<StudentScoreResponse>{
    return get<StudentScoreResponse>(`/api/scores/${encodeURIComponent(registrationNumber)}`)

}

export async function getSubjectLevelReport() {
    return get<SubjectLevelReport[]>(`/api/reports/subject-level-report`)
}
// pass as query parameter
export async function getTopStudents(subjectGroup: SubjectGroup = 'A', limit: number = 10): Promise<TopStudent[]> {
    return get<TopStudent[]>(`/api/reports/top-students?subjectGroup=${encodeURIComponent(subjectGroup)}&limit=${limit}`)
}