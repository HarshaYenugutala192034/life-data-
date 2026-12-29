const API_BASE = '/api'

async function fetchJson<T>(url: string): Promise<T> {
  const res = await fetch(url)
  if (!res.ok) {
    const body = await res.json().catch(() => null)
    throw new Error(body?.error || `Request failed (${res.status}) for ${url}`)
  }
  return res.json() as Promise<T>
}

export const api = {
  health: () => fetchJson<{ status: string; app: string; javaVersion: string; storage: string; writable: boolean }>(`${API_BASE}/health`),
  data: () => fetchJson<any>(`${API_BASE}/data`),
  tests: () => fetchJson<any>(`${API_BASE}/tests`),
  citationFlow: () => fetchJson<any>(`${API_BASE}/system/citation-flow`),
  fuzzy: (word: string, candidates: string) => fetchJson<any>(
    `${API_BASE}/system/fuzzy?${new URLSearchParams({ word, candidates })}`),
  module1: (params: { pattern: string; multi: string; caseInsensitive: boolean; text?: string }) => {
    const q = new URLSearchParams({
      pattern: params.pattern,
      multi: params.multi,
      caseInsensitive: String(params.caseInsensitive),
    })
    if (params.text) q.set('text', params.text)
    return fetchJson<any>(`${API_BASE}/module1/search?${q.toString()}`)
  },
  module2: (params: { query: string; minLen: number; compare: string; text?: string }) => {
    const q = new URLSearchParams({
      query: params.query,
      minLen: String(params.minLen),
      compare: params.compare,
    })
    if (params.text) q.set('text', params.text)
    return fetchJson<any>(`${API_BASE}/module2/analyze?${q.toString()}`)
  },
  module3: (params: { sensor: string; seqA: string; seqB: string; local: boolean; dims: string; sos: string }) => {
    const q = new URLSearchParams({
      sensor: params.sensor,
      seqA: params.seqA,
      seqB: params.seqB,
      local: String(params.local),
      dims: params.dims,
      sos: params.sos,
    })
    return fetchJson<any>(`${API_BASE}/module3/analyze?${q.toString()}`)
  },
  module4: () => fetchJson<any>(`${API_BASE}/module4/analyze`),
  module5: (budget: number) => fetchJson<any>(`${API_BASE}/module5/analyze?budget=${budget}`),
  module6: (params: { prime: string; rounds: number; k: number; seed: number }) => {
    const q = new URLSearchParams({
      prime: params.prime,
      rounds: String(params.rounds),
      k: String(params.k),
      seed: String(params.seed),
    })
    return fetchJson<any>(`${API_BASE}/module6/analyze?${q.toString()}`)
  },
}

export type RecordType = 'activities' | 'notes' | 'sensors'

export async function saveRecord(type: RecordType, value: Record<string, unknown>, id?: number) {
  const response = await fetch(`${API_BASE}/records/${type}${id === undefined ? '' : '/' + id}`, {
    method: id === undefined ? 'POST' : 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(value),
  })
  const body = await response.json()
  if (!response.ok) throw new Error(body.error || 'Could not save record')
  return body.id as number
}

export async function deleteRecord(type: RecordType, id: number) {
  const response = await fetch(`${API_BASE}/records/${type}/${id}`, { method: 'DELETE' })
  const body = await response.json()
  if (!response.ok) throw new Error(body.error || 'Could not delete record')
}
