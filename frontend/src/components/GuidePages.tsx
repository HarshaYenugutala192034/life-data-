import React, { useState } from 'react'
import { BookOpen, CheckCircle2, Play, XCircle } from 'lucide-react'
import { api } from '../api'

export function TestsPage() {
  const [result, setResult] = useState<any>(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const run = async () => {
    setBusy(true); setError('')
    try { setResult(await api.tests()) }
    catch (e) { setError(e instanceof Error ? e.message : 'Tests could not run') }
    finally { setBusy(false) }
  }
  return <div className="space-y-5">
    <div><span className="badge bg-emerald-50 text-emerald-700">Testing</span>
      <h1 className="text-2xl font-bold mt-2">Self-Test Suite</h1>
      <p className="text-sm text-slate-500 mt-1">Run the Java engine’s built-in checks across all six modules.</p></div>
    <button className="btn-primary" disabled={busy} onClick={() => void run()}><Play className="w-4 h-4" /> {busy ? 'Running…' : 'Run all tests'}</button>
    {error && <p role="alert" className="text-rose-700">{error}</p>}
    {result && <><div className="card p-5"><div className="text-2xl font-bold text-emerald-700">{result.passed} / {result.total} passed</div>
      <div className="h-2 bg-slate-100 rounded-full mt-3 overflow-hidden"><div className="h-full bg-emerald-500" style={{ width: `${100 * result.passed / Math.max(1, result.total)}%` }} /></div></div>
      <div className="card divide-y divide-slate-100">{result.tests.map((t: any, i: number) =>
        <div key={i} className="p-4 flex items-start gap-3">
          {t.passed ? <CheckCircle2 className="w-5 h-5 text-emerald-600 shrink-0" /> : <XCircle className="w-5 h-5 text-rose-600 shrink-0" />}
          <div className="flex-1"><div className="font-medium text-sm">{t.name}</div><div className="text-xs text-slate-500 mt-1">{t.module} · {t.detail}</div></div>
          <span className="text-xs text-slate-400">{t.runtimeMicros} µs</span>
        </div>)}</div></>}
  </div>
}

const guide = [
  ['System lab', 'The system routes pattern search, fuzzy matching, similarity, citation flow, scheduling and primality queries to the relevant algorithm families.', 'How do the layers connect?', 'The interface sends a request to the Java API. The engine processes the selected data and returns the result.'],
  ['String algorithms', 'KMP uses a prefix table to avoid rechecking matched characters. Z-values describe prefix matches. Rabin–Karp compares rolling hashes and verifies candidates. Aho–Corasick searches multiple patterns using a trie and failure links.', 'Why is KMP linear?', 'The text index never moves backward, and failure links reuse the matched prefix.'],
  ['Suffix structures', 'A suffix array orders suffixes lexicographically. Kasai computes adjacent longest common prefixes in linear time after the suffix array is built. A suffix automaton can count distinct substrings and find a longest common substring.', 'What does LCP measure?', 'The length of the shared prefix of two adjacent sorted suffixes.'],
  ['Dynamic programming', 'Edit distance and sequence alignment reuse smaller prefix results. Matrix-chain multiplication uses intervals. Bitmask DP represents subsets, while tree DP and SOS DP exploit structured states.', 'When is DP useful?', 'When subproblems overlap and the optimal solution can be built from optimal subproblem solutions.'],
  ['Network flow', 'A flow obeys edge capacities and conservation. Ford–Fulkerson augments paths, Edmonds–Karp uses BFS, and Dinic uses level graphs. A minimum cut has the same capacity as the maximum flow.', 'How does matching become flow?', 'Connect a source to one side, add allowed pairs, and connect the other side to a sink with unit capacities.'],
  ['NP-completeness and approximation', 'A proposed solution to an NP decision problem can be checked in polynomial time. Reductions relate problems. A maximal matching gives a 2-approximation for vertex cover.', 'What is a reduction?', 'A transformation that preserves the answer and takes polynomial time when used for polynomial reductions.'],
  ['Randomized and parallel algorithms', 'Randomized quicksort always sorts correctly. Miller–Rabin can report probable primality. Reservoir sampling selects a uniform sample from a stream. Parallel scan computes prefix aggregates.', 'What are work and span?', 'Work is total operations. Span is the longest dependency chain and limits achievable speedup.'],
]

export function VivaPage() {
  return <div className="space-y-5"><div><span className="badge bg-indigo-50 text-indigo-700"><BookOpen className="w-3.5 h-3.5" /> Study guide</span>
    <h1 className="text-2xl font-bold mt-2">Viva & Syllabus Guide</h1>
    <p className="text-sm text-slate-500 mt-1">Review the six algorithm families and practice explaining their trade-offs.</p></div>
    <div className="card p-5"><h2 className="font-semibold">Project overview</h2><p className="text-sm text-slate-600 mt-2">LifeData connects personal records to a Java DSA engine. The browser sends queries to the Java API, which loads records from MongoDB or sample files and returns analysis results.</p></div>
    {guide.map(([title, description, question, answer], i) => <div key={title} className="card p-5">
      <div className="text-xs text-indigo-600 font-semibold">Module {i === 0 ? 1 : Math.max(2, i)}</div><h2 className="font-semibold mt-1">{title}</h2>
      <p className="text-sm text-slate-600 mt-2">{description}</p>
      <details className="mt-3 text-sm"><summary className="cursor-pointer font-medium">{question}</summary><p className="text-slate-600 mt-2">{answer}</p></details>
    </div>)}
  </div>
}
