import React, { useEffect, useState } from 'react'
import { AlignLeft, Loader2, Search } from 'lucide-react'
import { api } from '../api'
import { CorpusInput } from './CorpusInput'

export function Module2SuffixPage() {
  const [query, setQuery] = useState('running')
  const [text, setText] = useState('')
  const [minLen, setMinLen] = useState(5)
  const [compare, setCompare] = useState('Morning running and sunrise yoga keep my heart rate steady and focused.')
  const [result, setResult] = useState<any>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const run = async () => {
    setLoading(true)
    setError('')
    try {
      setResult(await api.module2({ query, minLen, compare, text }))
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
        <span className="badge bg-sky-50 text-sky-700 mb-2">Module 2 · Suffix Structures</span>
        <h1 className="text-2xl font-bold text-slate-900">Suffix Array, Kasai LCP &amp; Suffix Automaton</h1>
        <p className="text-sm text-slate-500 mt-1">
          Indexes personal notes to detect repeated phrases, answer O(m log n) substring queries, and measure document similarity.
        </p>
      </div>

      <div className="card p-5 space-y-4">
        <CorpusInput onChange={(value, source) => {
          setText(value)
          if (source === 'wiki') { setQuery('भारत'); setCompare('भारत एक संघीय गणराज्य है।') }
          if (source === 'personal') { setQuery('running'); setCompare('Morning running and sunrise yoga keep my heart rate steady and focused.') }
        }} />
        <div className="grid grid-cols-1 md:grid-cols-12 gap-4">
          <div className="md:col-span-3">
            <label className="block text-xs font-medium text-slate-600 mb-1.5">SA Binary Search Query</label>
            <input className="input-field font-mono" value={query} onChange={(e) => setQuery(e.target.value)} />
          </div>
          <div className="md:col-span-2">
            <label className="block text-xs font-medium text-slate-600 mb-1.5">Min Phrase Len</label>
            <input
              type="number"
              min={3}
              max={20}
              className="input-field"
              value={minLen}
              onChange={(e) => setMinLen(Number(e.target.value) || 5)}
            />
          </div>
          <div className="md:col-span-5">
            <label className="block text-xs font-medium text-slate-600 mb-1.5">Compare Document (SAM LCS &amp; Similarity)</label>
            <input className="input-field" value={compare} onChange={(e) => setCompare(e.target.value)} />
          </div>
          <div className="md:col-span-2 flex items-end">
            <button onClick={run} disabled={loading} className="btn-primary w-full">
              {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Search className="w-4 h-4" />}
              Analyze
            </button>
          </div>
        </div>
      </div>

      {error && <p role="alert" className="text-sm text-rose-700">{error}</p>}
      {result && (
        <>
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="card p-4">
              <div className="text-xs text-slate-500">SA + Kasai Build Time</div>
              <div className="text-2xl font-bold text-slate-900 mt-1">{result.buildMicros} µs</div>
              <div className="text-[11px] text-slate-400 mt-1">Corpus: {result.textLength} chars</div>
            </div>
            <div className="card p-4">
              <div className="text-xs text-slate-500">Max LCP Value</div>
              <div className="text-2xl font-bold text-sky-600 mt-1">{result.maxLcp}</div>
              <div className="text-[11px] text-slate-400 mt-1">Kasai O(n) linear pass</div>
            </div>
            <div className="card p-4">
              <div className="text-xs text-slate-500">SAM States / Distinct Substrings</div>
              <div className="text-2xl font-bold text-indigo-600 mt-1">{result.sam.stateCount}</div>
              <div className="text-[11px] text-slate-400 mt-1">{result.sam.distinctSubstrings.toLocaleString()} distinct</div>
            </div>
            <div className="card p-4">
              <div className="text-xs text-slate-500">Document Similarity</div>
              <div className="text-2xl font-bold text-teal-600 mt-1">{result.sam.similarityPercent}%</div>
              <div className="text-[11px] text-slate-400 mt-1 truncate">LCS: "{result.sam.longestCommonSubstring}"</div>
            </div>
          </div>

          {/* Repeated Phrases */}
          <div className="card p-5">
            <div className="flex items-center justify-between mb-3">
              <div>
                <h2 className="font-semibold text-slate-900 flex items-center gap-2">
                  <AlignLeft className="w-4 h-4 text-sky-600" />
                  Repeated Phrases Detected (Kasai LCP)
                </h2>
                <p className="text-xs text-slate-500">
                  Query <span className="font-mono font-medium">"{result.query}"</span> matched {result.queryMatches.length} times at indices [{result.queryMatches.join(', ')}]
                </p>
              </div>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
              {result.repeatedPhrases.map((p: any, idx: number) => (
                <div key={idx} className="rounded-xl bg-slate-50 border border-slate-200/70 p-3 flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <div className="font-mono text-xs font-medium text-slate-800 truncate">"{p.phrase}"</div>
                    <div className="text-[11px] text-slate-400 mt-0.5">Length {p.length}</div>
                  </div>
                  <span className="badge bg-sky-100 text-sky-700 shrink-0">~{p.count}×</span>
                </div>
              ))}
            </div>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
            {/* Suffix Array + LCP Table */}
            <div className="card p-5 lg:col-span-2">
              <h2 className="font-semibold text-slate-900 mb-3">Suffix Array &amp; Kasai LCP Table (Top 24 Sorted)</h2>
              <div className="table-wrap max-h-80 overflow-y-auto mono-scroll">
                <table className="w-full text-left text-xs">
                  <thead className="bg-slate-50 text-slate-500 sticky top-0 border-b border-slate-200">
                    <tr>
                      <th className="py-2 px-3">Rank</th>
                      <th className="py-2 px-3">SA[i]</th>
                      <th className="py-2 px-3">LCP[i]</th>
                      <th className="py-2 px-3">Suffix Preview</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 font-mono">
                    {result.suffixTable.map((row: any) => (
                      <tr key={row.rank} className="hover:bg-slate-50">
                        <td className="py-1.5 px-3 text-slate-400">{row.rank}</td>
                        <td className="py-1.5 px-3 font-medium text-indigo-600">{row.saIndex}</td>
                        <td className="py-1.5 px-3">
                          <span className={`px-1.5 py-0.5 rounded ${row.lcp > 0 ? 'bg-sky-100 text-sky-700 font-semibold' : 'text-slate-400'}`}>
                            {row.lcp}
                          </span>
                        </td>
                        <td className="py-1.5 px-3 text-slate-700 truncate max-w-xs">{row.suffix}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Suffix Tree & SA-IS Concept Preview */}
            <div className="card p-5 space-y-4">
              <div>
                <h2 className="font-semibold text-slate-900">Compressed Suffix Tree Preview</h2>
                <p className="text-xs text-slate-500 mt-0.5 font-mono">sample: {result.suffixTreePreview.sample}</p>
                <div className="mt-3 space-y-1.5 max-h-52 overflow-y-auto mono-scroll">
                  {result.suffixTreePreview.edges.map((e: any, idx: number) => (
                    <div key={idx} className="flex items-center justify-between text-xs font-mono bg-slate-50 rounded-lg px-2.5 py-1.5 border border-slate-200/70">
                      <span className="text-slate-400">#{e.suffixIndex}</span>
                      <span className="text-indigo-700 truncate mx-2">{e.edgeLabel}</span>
                      <span className="text-[10px] text-slate-500">lcp:{e.sharedPrefixLen}</span>
                    </div>
                  ))}
                </div>
              </div>
              <div className="p-3 rounded-xl bg-sky-50 border border-sky-100 text-xs text-sky-900 leading-relaxed">
                <strong>SA-IS Concept:</strong> {result.saisNote}
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  )
}
