import type { ScoreLevel } from './api/types'

export const LEVELS: { key: ScoreLevel; label: string; color: string }[] = [
  { key: 'EXCELLENT', label: '≥ 8', color: '#2e9e5b' },
  { key: 'GOOD', label: '6 to < 8', color: '#3b82f6' },
  { key: 'AVERAGE', label: '4 to < 6', color: '#f59e0b' },
  { key: 'POOR', label: '< 4', color: '#ef4444' },
]

export const fmt = (n: number | null | undefined) => (n == null ? '-' : n.toFixed(2))