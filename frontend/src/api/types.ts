export type ScoreLevel = "EXCELLENT" | "GOOD" | "AVERAGE" | "POOR";
export type Subject =  
  | 'MATH'
  | 'LITERATURE'
  | 'FOREIGN_LANGUAGE'
  | 'PHYSICS'
  | 'CHEMISTRY'
  | 'BIOLOGY'
  | 'HISTORY'
  | 'GEOGRAPHY'
  | 'CIVIC_EDUCATION'
export type SubjectGroup = 'A' | 'B' | 'C' | 'D'

export interface SubjectScore {
    subject: Subject
    subjectName: string
    score: number
    level: ScoreLevel

}

export interface StudentScoreResponse{
  registrationNumber: string
  foreignLanguageCode: string
  scores: SubjectScore[]

}

export interface LevelCount {
  level: ScoreLevel
  label: string
  count: number
}

export interface SubjectLevelReport{
  subject: Subject
  subjectName: string
  total: number
  registeredTotal: number
  levels: LevelCount[]
}

export interface TopStudent {
  rank: number
  registrationNumber: string
  scores: SubjectScore[]
  totalScore: number
}

export interface ApiError {
  status: number
  message: string
}

