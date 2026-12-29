import React, { useEffect, useState } from 'react'
import { Binary, GitBranch, Network, Play, Shuffle } from 'lucide-react'
import { api } from '../api'

function useAnalysis(run: () => Promise<any>) {
  const [result, setResult] = useState<any>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const analyze = async () => {
    setLoading(true); setError('')
    try { setResult(await run()) }
    catch (e) { setError(e instanceof Error ? e.message : 'Analysis failed') }
    finally { setLoading(false) }
  }
  useEffect(() => { void analyze() }, [])
  return { result, loading, error, analyze }
}
function Heading({ number, title, description, icon: Icon }: {
  number: number; title: string; description: string; icon: React.ElementType
}) {
  return <div>
    <span className="badge bg-indigo-50 text-indigo-700"><Icon className="w-3.5 h-3.5" /> Module {number}</span>
    <h1 className="text-2xl font-bold text-slate-900 mt-2">{title}</h1>
    <p className="text-sm text-slate-500 mt-1">{description}</p>
  </div>
}
function RunButton({ loading, run }: { loading: boolean; run: () => void }) {
  return <button className="btn-primary" disabled={loading} onClick={run}><Play className="w-4 h-4" /> {loading ? 'Analyzing…' : 'Run analysis'}</button>
}
function ErrorMessage({ error }: { error: string }) {
  return error ? <p role="alert" className="text-rose-700 text-sm">{error}</p> : null
}
function Details({ title, value }: { title: string; value: any }) {
  return <details className="card p-4">
    <summary className="font-semibold cursor-pointer text-slate-800">{title}</summary>
    <pre className="mt-3 p-3 rounded-xl bg-slate-50 text-xs overflow-auto max-h-96">{JSON.stringify(value, null, 2)}</pre>
  </details>
}
function Metric({ label, value }: { label: string; value: React.ReactNode }) {
  return <div className="card p-4"><div className="text-xs text-slate-500">{label}</div>
    <div className="text-xl font-bold text-indigo-700 mt-1 break-words">{value}</div></div>
}

export function Module4FlowPage() {
  const { result: r, loading, error, analyze } = useAnalysis(api.module4)
  return <div className="space-y-5">
    <Heading number={4} title="Network Flow" icon={Network} description="Compare augmenting-path and level-graph algorithms on the sample data pipeline." />
    <RunButton loading={loading} run={analyze} /><ErrorMessage error={error} />
    {r && <>
      <div className="grid sm:grid-cols-3 gap-3">{r.algorithms.map((a: any) =>
        <Metric key={a.algorithm} label={a.algorithm} value={`Flow ${a.maxFlow}`} />)}</div>
      <div className="card p-5">
        <h2 className="font-semibold">Pipeline edges and bottlenecks</h2>
        <p className="text-xs text-slate-500 mt-1 mb-3">Flow and capacity from the first algorithm. Cut edges are highlighted.</p>
        <div className="table-wrap"><table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-slate-500"><tr><th className="p-3">From</th><th className="p-3">To</th><th className="p-3">Flow / capacity</th><th className="p-3">Cut</th></tr></thead>
          <tbody className="divide-y divide-slate-100">{r.algorithms[0].edges.map((e: any, i: number) =>
            <tr key={i} className={e.isMinCut ? 'bg-amber-50' : ''}>
              <td className="p-3">{r.graph.labels[e.from] ?? e.from}</td><td className="p-3">{r.graph.labels[e.to] ?? e.to}</td>
              <td className="p-3"><div className="flex items-center gap-2"><div className="h-2 w-24 bg-slate-200 rounded-full overflow-hidden">
                <div className="h-full bg-teal-500" style={{ width: `${e.capacity ? 100 * e.flow / e.capacity : 0}%` }} /></div>{e.flow}/{e.capacity}</div></td>
              <td className="p-3">{e.isMinCut ? 'Yes' : '—'}</td>
            </tr>)}</tbody>
        </table></div>
      </div>
      <div className="grid md:grid-cols-2 gap-3">
        <Details title="Minimum-cost maximum flow" value={r.minCostMaxFlow} />
        <Details title="Bipartite assignment" value={r.bipartiteMatching} />
        <Details title="Project selection via min-cut" value={r.projectSelection} />
        <Details title="Algorithm comparisons" value={r.algorithms} />
      </div>
    </>}
  </div>
}

export function Module5NPPage() {
  const [budget, setBudget] = useState(120)
  const { result: r, loading, error, analyze } = useAnalysis(() => api.module5(budget))
  return <div className="space-y-5">
    <Heading number={5} title="NP-Completeness & Approximation" icon={GitBranch} description="Explore a scheduling SAT instance, graph reductions, vertex cover and knapsack." />
    <div className="card p-4 flex flex-wrap items-end gap-3">
      <label className="text-sm text-slate-600">Time budget (minutes)<input className="input-field mt-1" type="number" min={30} max={300}
        value={budget} onChange={e => setBudget(Math.max(30, Math.min(300, Number(e.target.value))))} /></label>
      <RunButton loading={loading} run={analyze} />
    </div>
    <ErrorMessage error={error} />
    {r && <>
      <div className="grid sm:grid-cols-3 gap-3">
        <Metric label="SAT result" value={r.sat.satisfiable ? 'Satisfiable' : 'Unsatisfiable'} />
        <Metric label="Vertex cover approximation" value={`${r.vertexCover.ratio}×`} />
        <Metric label="Knapsack value" value={r.knapsack.maxValue} />
      </div>
      <div className="card p-5"><h2 className="font-semibold mb-3">SAT assignment</h2>
        <div className="flex flex-wrap gap-2">{r.sat.assignment.map((a: any) =>
          <span key={a.variable} className={`badge ${a.value ? 'bg-emerald-50 text-emerald-700' : 'bg-slate-100 text-slate-600'}`}>
            {a.variable} = {String(a.value)}</span>)}</div>
        <p className="text-sm text-slate-500 mt-3">Search nodes explored: {r.sat.nodesExplored}. Verification: {String(r.sat.verifiedInPolyTime)}</p>
      </div>
      <div className="grid md:grid-cols-2 gap-3">
        <Details title="Reduction chain" value={r.reductionChain} /><Details title="Conflict graph" value={r.conflictGraph} />
        <Details title="Vertex cover comparison" value={r.vertexCover} /><Details title="Knapsack and subset sum" value={{ knapsack: r.knapsack, subsetSum: r.subsetSum }} />
      </div>
      <Details title="Complexity and approximation notes" value={r.complexityNotes} />
    </>}
  </div>
}

export function Module6RandomPage() {
  const [prime, setPrime] = useState('1000000007')
  const [rounds, setRounds] = useState(12)
  const [k, setK] = useState(4)
  const [seed, setSeed] = useState(42)
  const { result: r, loading, error, analyze } = useAnalysis(() => api.module6({ prime, rounds, k, seed }))
  return <div className="space-y-5">
    <Heading number={6} title="Randomized & Parallel Algorithms" icon={Shuffle} description="Explore randomized sorting, primality testing, streaming samples and parallel prefix sums." />
    <div className="card p-4 flex flex-wrap items-end gap-3">
      <label className="text-sm text-slate-600">Integer candidate<input className="input-field mt-1" value={prime} onChange={e => setPrime(e.target.value)} /></label>
      <label className="text-sm text-slate-600">Rounds<input className="input-field mt-1 w-24" type="number" min={1} max={30} value={rounds} onChange={e => setRounds(Math.max(1, Math.min(30, Number(e.target.value))))} /></label>
      <label className="text-sm text-slate-600">Sample size<input className="input-field mt-1 w-24" type="number" min={1} max={100} value={k} onChange={e => setK(Math.max(1, Math.min(100, Number(e.target.value))))} /></label>
      <label className="text-sm text-slate-600">Seed<input className="input-field mt-1 w-24" type="number" value={seed} onChange={e => setSeed(Number(e.target.value))} /></label>
      <RunButton loading={loading} run={analyze} />
    </div>
    <ErrorMessage error={error} />
    {r && <>
      <div className="grid sm:grid-cols-3 gap-3">
        <Metric label="Miller–Rabin" value={r.primality.probablyPrime ? 'Probably prime' : 'Composite'} />
        <Metric label="Quicksort comparisons" value={r.quicksort.comparisons} />
        <Metric label="Parallel sum" value={r.parallel.parallelSum} />
      </div>
      <div className="card p-5"><h2 className="font-semibold">Reservoir sample</h2>
        <p className="text-sm text-slate-500 mt-1">A uniform sample from the step readings.</p>
        <div className="flex flex-wrap gap-2 mt-3">{r.reservoirSampling.sample.map((v: number, i: number) =>
          <span key={i} className="badge bg-teal-50 text-teal-700">{v}</span>)}</div>
      </div>
      <div className="grid md:grid-cols-2 gap-3">
        <Details title="Quicksort" value={r.quicksort} /><Details title="Primality and Carmichael example" value={{ primality: r.primality, example: r.carmichaelDemo }} />
        <Details title="Universal hashing" value={r.universalHashing} /><Details title="Parallel reduce and scan" value={r.parallel} />
      </div>
    </>}
  </div>
}
