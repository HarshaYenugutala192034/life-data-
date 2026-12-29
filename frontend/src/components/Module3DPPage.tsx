import React, { useEffect, useState } from 'react'
import { Binary, Loader2, Wand2 } from 'lucide-react'
import { api } from '../api'

export function Module3DPPage() {
  const [sensor, setSensor] = useState('H3artRate')
  const [seqA, setSeqA] = useState('HEARTBEAT')
  const [seqB, setSeqB] = useState('HERTBATE')
  const [local, setLocal] = useState(false)
  const [dims, setDims] = useState('10,30,5,60,15')
  const [sos, setSos] = useState('2,5,3,1,4,2,6,3')
  const [result, setResult] = useState<any>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const run = async () => {
    setLoading(true)
    setError('')
    try {
      setResult(await api.module3({ sensor, seqA, seqB, local, dims, sos }))
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Analysis failed')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    run()
  }, [])

  return (
    <div className="space-y-6">
      <div>
        <span className="badge bg-violet-50 text-violet-700 mb-2">Module 3 · Dynamic Programming</span>
        <h1 className="text-2xl font-bold text-slate-900">Edit Distance, Alignment, Interval, Bitmask, Tree &amp; SOS DP</h1>
        <p className="text-sm text-slate-500 mt-1">
          Autocorrect misspelled sensor readings (e.g., H3artRate), align sequences, optimize matrix chains, and solve Bitmask TSP.
        </p>
      </div>

      {/* Controls */}
      <div className="card p-5 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-12 gap-3">
          <div className="md:col-span-2">
            <label className="block text-xs font-medium text-slate-600 mb-1">Sensor Typo</label>
            <input className="input-field font-mono" value={sensor} onChange={(e) => setSensor(e.target.value)} />
          </div>
          <div className="md:col-span-2">
            <label className="block text-xs font-medium text-slate-600 mb-1">Sequence A</label>
            <input className="input-field font-mono" value={seqA} onChange={(e) => setSeqA(e.target.value)} />
          </div>
          <div className="md:col-span-2">
            <label className="block text-xs font-medium text-slate-600 mb-1">Sequence B</label>
            <input className="input-field font-mono" value={seqB} onChange={(e) => setSeqB(e.target.value)} />
          </div>
          <div className="md:col-span-2">
            <label className="block text-xs font-medium text-slate-600 mb-1">Matrix Dims</label>
            <input className="input-field font-mono" value={dims} onChange={(e) => setDims(e.target.value)} />
          </div>
          <div className="md:col-span-2">
            <label className="block text-xs font-medium text-slate-600 mb-1">SOS Values (8)</label>
            <input className="input-field font-mono" value={sos} onChange={(e) => setSos(e.target.value)} />
          </div>
          <div className="md:col-span-2 flex items-end">
            <button onClick={run} disabled={loading} className="btn-primary w-full">
              {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Binary className="w-4 h-4" />}
              Solve DP
            </button>
          </div>
        </div>
        <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-slate-500">
          <label className="inline-flex items-center gap-2 cursor-pointer">
            <input type="checkbox" checked={local} onChange={(e) => setLocal(e.target.checked)} className="rounded border-slate-300 text-indigo-600" />
            Use Smith-Waterman (Local alignment) instead of Needleman-Wunsch (Global)
          </label>
          <div className="flex gap-1.5">
            {['H3artRate', 'Sle3pDuration', 'St3ps', 'BodyTemp'].map((s) => (
              <button key={s} onClick={() => setSensor(s)} className="px-2 py-1 rounded bg-slate-100 hover:bg-violet-50 hover:text-violet-700 font-mono">
                {s}
              </button>
            ))}
          </div>
        </div>
      </div>

      {error && <p role="alert" className="text-sm text-rose-700">{error}</p>}
      {result && (
        <>
          {/* Sensor Autocorrection */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
            <div className="card p-5">
              <div className="flex items-center justify-between mb-3">
                <div>
                  <h2 className="font-semibold text-slate-900 flex items-center gap-2">
                    <Wand2 className="w-4 h-4 text-violet-600" />
                    Sensor Name Autocorrection
                  </h2>
                  <p className="text-xs text-slate-500 mt-0.5">Wagner-Fischer · Damerau-Levenshtein · Weighted</p>
                </div>
                <div className="text-right">
                  <div className="text-[11px] text-slate-400">Best Match</div>
                  <div className="font-mono font-bold text-emerald-600">{result.correction.suggested}</div>
                </div>
              </div>
              <div className="table-wrap">
                <table className="w-full text-xs text-left">
                  <thead className="bg-slate-50 text-slate-500 border-b border-slate-200">
                    <tr>
                      <th className="py-2 px-3">Canonical Sensor</th>
                      <th className="py-2 px-3">Levenshtein</th>
                      <th className="py-2 px-3">Damerau</th>
                      <th className="py-2 px-3">Weighted</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 font-mono">
                    {result.correction.rankings.map((r: any) => {
                      const isBest = r.candidate === result.correction.suggested
                      return (
                        <tr key={r.candidate} className={isBest ? 'bg-emerald-50/70' : ''}>
                          <td className={`py-1.5 px-3 ${isBest ? 'font-bold text-emerald-800' : 'text-slate-700'}`}>{r.candidate}</td>
                          <td className="py-1.5 px-3">{r.levenshtein}</td>
                          <td className="py-1.5 px-3 font-semibold text-violet-700">{r.damerau}</td>
                          <td className="py-1.5 px-3 text-slate-500">{r.weighted}</td>
                        </tr>
                      )
                    })}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Live Edit Distance Matrix */}
            <div className="card p-5">
              <h2 className="font-semibold text-slate-900 mb-1">Edit Distance DP Matrix</h2>
              <p className="text-xs text-slate-500 mb-3 font-mono">
                "{result.correction.input}" → "{result.correction.suggested}" (cost = {result.correction.bestDistance})
              </p>
              <div className="overflow-auto mono-scroll max-h-64">
                <table className="border-collapse font-mono text-[11px]">
                  <thead>
                    <tr>
                      <th className="p-1.5 bg-slate-50 border border-slate-200 text-slate-400">∅</th>
                      <th className="p-1.5 bg-slate-50 border border-slate-200 text-slate-400">∅</th>
                      {result.correction.suggested.slice(0, 14).split('').map((c: string, j: number) => (
                        <th key={j} className="p-1.5 bg-slate-50 border border-slate-200 text-slate-600">{c}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {result.correction.dpTable.map((row: number[], i: number) => (
                      <tr key={i}>
                        <th className="p-1.5 bg-slate-50 border border-slate-200 text-slate-600">
                          {i === 0 ? '∅' : result.correction.input[i - 1]}
                        </th>
                        {row.map((val, j) => (
                          <td
                            key={j}
                            className={`p-1.5 text-center border border-slate-200 min-w-[26px] ${
                              i === result.correction.dpTable.length - 1 && j === row.length - 1
                                ? 'bg-violet-600 text-white font-bold'
                                : val === 0
                                ? 'bg-emerald-50 text-emerald-700'
                                : 'text-slate-700'
                            }`}
                          >
                            {val}
                          </td>
                        ))}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>

          {/* Sequence Alignment */}
          <div className="card p-5">
            <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
              <div>
                <h2 className="font-semibold text-slate-900">{result.alignment.mode}</h2>
                <p className="text-xs text-slate-500">Match +2 · Mismatch −1 · Gap −2</p>
              </div>
              <span className="badge bg-indigo-50 text-indigo-700">Score: {result.alignment.score}</span>
            </div>
            <div className="p-4 rounded-xl bg-slate-900 text-slate-100 font-mono text-sm tracking-widest overflow-x-auto">
              <div>{result.alignment.alignedA}</div>
              <div className="text-emerald-400">{result.alignment.matchLine}</div>
              <div>{result.alignment.alignedB}</div>
            </div>
          </div>

          {/* Interval DP + Bitmask DP + Tree/SOS DP */}
          <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-5">
            <div className="card p-5">
              <span className="text-[11px] font-semibold uppercase tracking-wide text-violet-600">Interval DP</span>
              <h3 className="font-semibold text-slate-900 mt-1">Matrix Chain Multiplication</h3>
              <div className="mt-3 p-3 rounded-xl bg-slate-50 border border-slate-200/70 font-mono text-sm text-indigo-700 font-semibold">
                {result.matrixChain.optimalOrder}
              </div>
              <div className="mt-3 text-xs text-slate-600 space-y-1">
                <div>Min scalar multiplications: <strong>{result.matrixChain.minMultiplications.toLocaleString()}</strong></div>
                <div>Optimal BST root: <strong className="font-mono">{result.optimalBst.rootKey}</strong> (cost {result.optimalBst.optimalCost})</div>
              </div>
            </div>

            <div className="card p-5">
              <span className="text-[11px] font-semibold uppercase tracking-wide text-teal-600">Bitmask DP · O(2ⁿ · n²)</span>
              <h3 className="font-semibold text-slate-900 mt-1">Optimal Daily Route (TSP)</h3>
              <div className="mt-3 flex flex-wrap items-center gap-1.5 text-xs font-medium">
                {result.tsp.routeNames.map((loc: string, i: number) => (
                  <React.Fragment key={i}>
                    <span className="px-2 py-1 rounded-lg bg-teal-50 text-teal-800 border border-teal-100">{loc}</span>
                    {i < result.tsp.routeNames.length - 1 && <span className="text-slate-300">→</span>}
                  </React.Fragment>
                ))}
              </div>
              <div className="mt-3 text-xs text-slate-600">
                Total distance: <strong>{result.tsp.optimalTourCost}</strong> · States explored: <strong>{result.tsp.statesExplored}</strong>
              </div>
            </div>

            <div className="card p-5">
              <span className="text-[11px] font-semibold uppercase tracking-wide text-amber-600">Tree DP &amp; SOS DP</span>
              <h3 className="font-semibold text-slate-900 mt-1">Rerooting &amp; Sum Over Subsets</h3>
              <div className="mt-3 text-xs text-slate-600 space-y-1.5">
                <div>Tree Diameter: <strong>{result.treeDp.diameter}</strong> · Centroid: <strong>Node {result.treeDp.centroidNode}</strong></div>
                <div>Max-Weight Independent Set: <strong>{result.treeDp.maxWeightSubsetSum}</strong></div>
                <div className="pt-2 border-t border-slate-100">
                  <div className="text-slate-500 mb-1">SOS DP Subset Sums (O(n·2ⁿ)):</div>
                  <div className="flex flex-wrap gap-1 font-mono text-[11px]">
                    {result.sosDp.subsetSums.map((v: number, mask: number) => (
                      <span key={mask} className="px-1.5 py-0.5 rounded bg-amber-50 text-amber-800 border border-amber-100">
                        {mask.toString(2).padStart(3, '0')}:{v}
                      </span>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  )
}
