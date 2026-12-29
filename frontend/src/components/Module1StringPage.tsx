import React, { useEffect, useState } from 'react'
import { Loader2, Search, Sparkles } from 'lucide-react'
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { api } from '../api'
import { CorpusInput } from './CorpusInput'

function highlightText(text: string, positions: number[], patLen: number) {
  if (!positions || positions.length === 0 || patLen <= 0) return text
  const parts: React.ReactNode[] = []
  let cursor = 0
  for (const pos of positions) {
    if (pos < cursor || pos >= text.length) continue
    if (pos > cursor) parts.push(text.slice(cursor, pos))
    parts.push(
      <mark key={pos} className="bg-amber-200/90 text-slate-900 px-0.5 rounded font-medium">
        {text.slice(pos, pos + patLen)}
      </mark>,
    )
    cursor = pos + patLen
  }
  if (cursor < text.length) parts.push(text.slice(cursor))
  return parts
}

export function Module1StringPage() {
  const [pattern, setPattern] = useState('running')
  const [multi, setMulti] = useState('running,yoga,studying,cooking,heart rate')
  const [caseInsensitive, setCaseInsensitive] = useState(true)
  const [text, setText] = useState('')
  const [result, setResult] = useState<any>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const runSearch = async () => {
    setLoading(true)
    setError('')
    try {
      const res = await api.module1({ pattern, multi, caseInsensitive, text })
      setResult(res)
    } catch (e: any) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    runSearch()
  }, [])

  const algos = result?.search?.algorithms ?? []
  const kmpAlgo = algos.find((a: any) => a.algorithm === 'KMP')
  const zAlgo = algos.find((a: any) => a.algorithm === 'Z-Function')
  const ac = result?.ahoCorasick

  return (
    <div className="space-y-6">
      <div>
        <span className="badge bg-indigo-50 text-indigo-700 mb-2">Module 2 · String Algorithms</span>
        <h1 className="text-2xl font-bold text-slate-900">Pattern Search &amp; Multi-Keyword Scanning</h1>
        <p className="text-sm text-slate-500 mt-1">
          Compares Naive, KMP (LPS failure function), Z-Function, Rabin-Karp (double rolling hash), and Aho-Corasick trie directly in Java.
        </p>
      </div>

      {/* Controls */}
      <div className="card p-5 space-y-4">
        <CorpusInput onChange={(value, source) => {
          setText(value)
          if (source === 'wiki') { setPattern('भारत'); setMulti('भारत,भारत की,ಭಾರತ') }
          if (source === 'personal') { setPattern('running'); setMulti('running,yoga,studying,cooking,heart rate') }
        }} />
        <div className="grid grid-cols-1 md:grid-cols-12 gap-4">
          <div className="md:col-span-4">
            <label className="block text-xs font-medium text-slate-600 mb-1.5">Single Pattern (KMP / Z / RK / Naive)</label>
            <input
              className="input-field font-mono"
              value={pattern}
              onChange={(e) => setPattern(e.target.value)}
              placeholder="e.g. running"
            />
          </div>
          <div className="md:col-span-5">
            <label className="block text-xs font-medium text-slate-600 mb-1.5">Aho-Corasick Multi-Patterns (comma-separated)</label>
            <input
              className="input-field font-mono"
              value={multi}
              onChange={(e) => setMulti(e.target.value)}
            />
          </div>
          <div className="md:col-span-3 flex items-end gap-2">
            <button onClick={runSearch} disabled={loading} className="btn-primary w-full">
              {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Search className="w-4 h-4" />}
              Run Search
            </button>
          </div>
        </div>
        <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-slate-500">
          <label className="inline-flex items-center gap-2 cursor-pointer">
            <input
              type="checkbox"
              checked={caseInsensitive}
              onChange={(e) => setCaseInsensitive(e.target.checked)}
              className="rounded border-slate-300 text-indigo-600"
            />
            Case-insensitive search
          </label>
          <div className="flex gap-1.5">
            {['running', 'yoga', 'studying', 'heart rate', 'sleep'].map((q) => (
              <button
                key={q}
                onClick={() => setPattern(q)}
                className="px-2.5 py-1 rounded-lg bg-slate-100 hover:bg-indigo-50 hover:text-indigo-700 transition-colors"
              >
                {q}
              </button>
            ))}
          </div>
        </div>
      </div>

      {error && <div className="card p-4 border-rose-200 bg-rose-50 text-rose-700 text-sm">{error}</div>}

      {result && (
        <>
          {/* Algorithm Comparison Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
            {algos.map((a: any) => (
              <div key={a.algorithm} className="card p-4">
                <div className="flex items-center justify-between">
                  <span className="font-semibold text-sm text-slate-900">{a.algorithm}</span>
                  <span className="text-[10px] font-mono px-2 py-0.5 rounded bg-slate-100 text-slate-600">
                    {a.complexity}
                  </span>
                </div>
                <div className="mt-3 flex items-baseline gap-2">
                  <span className="text-2xl font-bold text-indigo-600">{a.comparisons.toLocaleString()}</span>
                  <span className="text-xs text-slate-500">comparisons</span>
                </div>
                <div className="mt-2 text-xs text-slate-500 flex items-center justify-between">
                  <span>Matches: <strong className="text-slate-800">{a.matchCount}</strong></span>
                  <span>{a.runtimeMicros} µs</span>
                </div>
                {a.algorithm.startsWith('Rabin') && (
                  <div className="mt-1 text-[11px] text-emerald-600">Spurious hash collisions: {a.hashCollisions}</div>
                )}
              </div>
            ))}
          </div>

          {/* Comparison Chart + Aux Arrays */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
            <div className="card p-5">
              <h2 className="font-semibold text-slate-900 mb-1">Character Comparison Efficiency</h2>
              <p className="text-xs text-slate-500 mb-4">Lower is better — measured live over {result.search.textLength} chars</p>
              <div className="h-56">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={algos}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
                    <XAxis dataKey="algorithm" tick={{ fontSize: 11, fill: '#64748b' }} axisLine={false} tickLine={false} />
                    <YAxis tick={{ fontSize: 11, fill: '#64748b' }} axisLine={false} tickLine={false} />
                    <Tooltip contentStyle={{ borderRadius: 12, borderColor: '#e2e8f0' }} />
                    <Bar dataKey="comparisons" fill="#4f46e5" radius={[6, 6, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="card p-5 space-y-4">
              <div>
                <h2 className="font-semibold text-slate-900">KMP Failure Function (LPS Array)</h2>
                <p className="text-xs text-slate-500 mt-0.5">Pattern: <span className="font-mono font-medium">{pattern}</span></p>
                <div className="flex flex-wrap gap-1.5 mt-3">
                  {pattern.split('').map((ch, idx) => (
                    <div key={idx} className="w-10 text-center rounded-lg border border-slate-200 overflow-hidden">
                      <div className="bg-slate-50 text-xs font-mono py-1 text-slate-700 border-b border-slate-200">{ch === ' ' ? '␣' : ch}</div>
                      <div className="bg-indigo-50/70 text-xs font-mono font-semibold py-1 text-indigo-700">
                        {kmpAlgo?.auxArray?.[idx] ?? 0}
                      </div>
                    </div>
                  ))}
                </div>
              </div>

              <div className="pt-3 border-t border-slate-100">
                <h3 className="font-semibold text-sm text-slate-900">Z-Array Preview</h3>
                <p className="text-xs text-slate-500 mt-0.5">Prefix of P + sentinel + Text</p>
                <div className="mt-2 flex flex-wrap gap-1 font-mono text-xs">
                  {(zAlgo?.auxArray ?? []).slice(0, 24).map((val: number, i: number) => (
                    <span
                      key={i}
                      className={`px-2 py-1 rounded ${
                        val === pattern.length && pattern.length > 0
                          ? 'bg-emerald-100 text-emerald-800 font-bold'
                          : 'bg-slate-100 text-slate-600'
                      }`}
                    >
                      {val}
                    </span>
                  ))}
                </div>
              </div>
            </div>
          </div>

          {/* Aho-Corasick */}
          {ac && (
            <div className="card p-5">
              <div className="flex flex-wrap items-center justify-between gap-2 mb-4">
                <div>
                  <h2 className="font-semibold text-slate-900 flex items-center gap-2">
                    <Sparkles className="w-4 h-4 text-teal-600" />
                    Aho-Corasick Multi-Pattern Automaton
                  </h2>
                  <p className="text-xs text-slate-500">
                    Scanned all {ac.matches.length} keywords simultaneously in 1 linear pass · {ac.nodeCount} trie states · {ac.runtimeMicros} µs
                  </p>
                </div>
                <span className="badge bg-teal-50 text-teal-700">{ac.totalMatches} Total Hits</span>
              </div>
              <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-5 gap-3">
                {ac.matches.map((m: any) => (
                  <div key={m.pattern} className="rounded-xl bg-slate-50 border border-slate-200/70 p-3">
                    <div className="font-mono text-xs text-slate-500 truncate">{m.pattern}</div>
                    <div className="text-xl font-bold text-slate-900 mt-0.5">{m.count}</div>
                    <div className="text-[10px] text-slate-400 truncate mt-1">
                      @{m.positions.slice(0, 4).join(', ')}{m.positions.length > 4 ? '…' : ''}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Highlighted Personal Notes Preview */}
          <div className="card p-5">
            <h2 className="font-semibold text-slate-900 mb-2">Matched Occurrences in Personal Notes</h2>
            <p className="text-xs text-slate-500 mb-3">
              Positions: <span className="font-mono">{kmpAlgo?.positions?.join(', ') || 'None'}</span>
            </p>
            <div className="p-4 rounded-xl bg-slate-50 border border-slate-200/70 text-sm leading-relaxed text-slate-700 max-h-60 overflow-y-auto mono-scroll">
              {highlightText(result.textPreview, kmpAlgo?.positions ?? [], pattern.length)}
            </div>
          </div>
        </>
      )}
    </div>
  )
}
