import React, { useState } from 'react'
import { ArrowRight, Cpu, Play } from 'lucide-react'
import { api } from '../api'
import { CorpusInput } from './CorpusInput'

const families = [
  ['Pattern search', 'String algorithms', 'O(n + m) with KMP'],
  ['Fuzzy matching', 'Dynamic programming', 'O(ab) per candidate'],
  ['Document similarity', 'Suffix structures', 'Depends on index construction'],
  ['Citation flow', 'Maximum flow', 'O(VE²) with Edmonds–Karp'],
  ['Project scheduling', 'NP-completeness', 'Exponential worst-case search'],
  ['Primality testing', 'Randomized algorithms', 'O(k log n) modular multiplications'],
]

export function SystemLabPage() {
  const [kind, setKind] = useState(0)
  const [word, setWord] = useState('running')
  const [candidates, setCandidates] = useState('running,yoga,studying,cooking')
  const [compare, setCompare] = useState('Morning running and sunrise yoga')
  const [text, setText] = useState('')
  const [result, setResult] = useState<any>(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const choose = (k: number) => {
    setKind(k); setResult(null); setError('')
    setWord(k === 1 ? 'H3artRate' : k === 5 ? '1000000007' : 'running')
    setCandidates(k === 1 ? 'HeartRate,Steps,SleepDuration' : 'running,yoga,studying,cooking')
  }
  const run = async () => {
    setBusy(true); setError('')
    try {
      let data: any
      switch (kind) {
        case 0: data = await api.module1({ pattern: word, multi: candidates, caseInsensitive: true, text }); break
        case 1: data = await api.fuzzy(word, candidates); break
        case 2: data = await api.module2({ query: word, minLen: 5, compare, text }); break
        case 3: data = await api.citationFlow(); break
        case 4: data = (await api.module5(120)).sat; break
        case 5: {
          const n = BigInt(word)
          if (n < 2n || n > 9223372036854775807n) throw new Error('Enter an integer from 2 to 9223372036854775807.')
          data = (await api.module6({ prime: word, rounds: 12, k: 4, seed: 42 })).primality
          break
        }
      }
      setResult(data)
    } catch (e) { setError(e instanceof Error ? e.message : 'Query failed') }
    finally { setBusy(false) }
  }
  return <div className="space-y-5">
    <div><span className="badge bg-indigo-50 text-indigo-700"><Cpu className="w-3.5 h-3.5" /> Module 1 · System Lab</span>
      <h1 className="text-2xl font-bold mt-2">Text analytics query lab</h1>
      <p className="text-sm text-slate-500 mt-1">Choose a query, run it through the Java engine and inspect the results.</p></div>
    <div className="card p-5 space-y-4">
      <label className="block text-sm font-medium">Query class
        <select className="input-field mt-1" value={kind} onChange={e => choose(Number(e.target.value))}>
          {families.map(([name], i) => <option key={name} value={i}>{name}</option>)}
        </select>
      </label>
      {(kind === 0 || kind === 1 || kind === 2 || kind === 5) &&
        <label className="block text-sm font-medium">{kind === 5 ? 'Integer candidate' : kind === 1 ? 'Word to match' : 'Search pattern'}
          <input className="input-field mt-1" value={word} onChange={e => setWord(e.target.value)} />
        </label>}
      {(kind === 0 || kind === 1) && <label className="block text-sm font-medium">Comma-separated patterns or candidates
        <input className="input-field mt-1" value={candidates} onChange={e => setCandidates(e.target.value)} /></label>}
      {kind === 2 && <label className="block text-sm font-medium">Comparison document
        <input className="input-field mt-1" value={compare} onChange={e => setCompare(e.target.value)} /></label>}
      {(kind === 0 || kind === 2) && <CorpusInput onChange={setText} />}
      {kind === 3 && <p className="text-sm text-slate-600">Runs Edmonds–Karp on an illustrative four-paper citation graph with assigned capacities.</p>}
      {kind === 4 && <p className="text-sm text-slate-600">Checks the scheduling constraints in the bundled sample instance.</p>}
      <button className="btn-primary" onClick={() => void run()} disabled={busy}><Play className="w-4 h-4" /> {busy ? 'Running…' : 'Run query'}</button>
      {error && <p role="alert" className="text-sm text-rose-700">{error}</p>}
    </div>
    {result && <div className="card p-5"><h2 className="font-semibold">Query result</h2>
      <pre className="mt-3 rounded-xl bg-slate-50 p-4 overflow-auto max-h-96 text-xs">{JSON.stringify(result, null, 2)}</pre></div>}
    <div className="card p-5"><h2 className="font-semibold mb-3">Algorithm routing</h2>
      <div className="divide-y divide-slate-100">{families.map(([name, family, cost], i) =>
        <button key={name} onClick={() => choose(i)} className="w-full py-3 text-left flex items-center gap-3">
          <span className="flex-1"><span className="font-medium text-sm">{name}</span>
            <span className="block text-xs text-slate-500">{family} · {cost}</span></span>
          <ArrowRight className="w-4 h-4 text-slate-400" />
        </button>)}</div>
    </div>
  </div>
}
