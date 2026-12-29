import React from 'react'
import {
  Activity,
  AlignLeft,
  ArrowRight,
  Binary,
  Flame,
  Footprints,
  GitBranch,
  HeartPulse,
  Network,
  NotebookPen,
  Search,
  ShieldCheck,
  Shuffle,
} from 'lucide-react'
import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import { NavId } from './Layout'

interface OverviewProps {
  data: any
  onNavigate: (id: NavId) => void
}

const MODULES: { id: NavId; num: string; title: string; algos: string; desc: string; icon: React.ElementType; color: string }[] = [
  {
    id: 'm1',
    num: 'Module 02',
    title: 'String Algorithms',
    algos: 'Naive · KMP · Z-Function · Rabin-Karp · Aho-Corasick',
    desc: 'Search keywords across personal notes and compare character comparisons.',
    icon: Search,
    color: 'bg-indigo-50 text-indigo-600',
  },
  {
    id: 'm2',
    num: 'Module 02',
    title: 'Suffix Structures',
    algos: 'Suffix Array · Kasai LCP · Suffix Automaton · Tree Preview',
    desc: 'Discover repeated phrases, distinct substrings, and note similarity.',
    icon: AlignLeft,
    color: 'bg-sky-50 text-sky-600',
  },
  {
    id: 'm3',
    num: 'Module 03',
    title: 'Dynamic Programming',
    algos: 'Edit Distance · Alignment · Matrix Chain · Bitmask TSP · Tree/SOS DP',
    desc: 'Fix misspelled sensors like H3artRate and optimize routes & schedules.',
    icon: Binary,
    color: 'bg-violet-50 text-violet-600',
  },
  {
    id: 'm4',
    num: 'Module 04',
    title: 'Network Flow',
    algos: 'Ford-Fulkerson · Edmonds-Karp · Dinic · Min-Cut · MCMF',
    desc: 'Analyze data pipeline throughput, bottlenecks, and activity matching.',
    icon: Network,
    color: 'bg-teal-50 text-teal-600',
  },
  {
    id: 'm5',
    num: 'Module 05',
    title: 'NP-Completeness',
    algos: '3-SAT · Clique · Ind. Set · Vertex Cover 2-Approx · Knapsack',
    desc: 'Resolve activity scheduling constraints and explore polynomial reductions.',
    icon: GitBranch,
    color: 'bg-amber-50 text-amber-600',
  },
  {
    id: 'm6',
    num: 'Module 06',
    title: 'Randomized & Parallel',
    algos: 'QuickSort · Miller-Rabin · Reservoir · Blelloch Scan · Reduce',
    desc: 'Rank activities, test large primes, sample streams, and sum steps in parallel.',
    icon: Shuffle,
    color: 'bg-rose-50 text-rose-600',
  },
]

export function OverviewPage({ data, onNavigate }: OverviewProps) {
  const summary = data?.summary ?? {
    activityCount: 0,
    noteCount: 0,
    sensorCount: 0,
    totalSteps: 0,
    totalCalories: 0,
    totalDurationMin: 0,
    avgHeartRate: 0,
  }

  const categoryMap: Record<string, { category: string; calories: number; minutes: number }> = {}
  for (const a of data?.activities ?? []) {
    if (!categoryMap[a.category]) {
      categoryMap[a.category] = { category: a.category, calories: 0, minutes: 0 }
    }
    categoryMap[a.category].calories += a.calories
    categoryMap[a.category].minutes += a.durationMin
  }
  const categoryData = Object.values(categoryMap)

  const stepsChart = (data?.sensors ?? [])
    .filter((s: any) => s.sensorName === 'Steps' || s.sensorName === 'St3ps')
    .map((s: any) => ({ day: s.timestamp.slice(5, 10), steps: s.value }))

  const kpis = [
    { label: 'Total Steps Logged', value: summary.totalSteps.toLocaleString(), icon: Footprints, accent: 'text-teal-600 bg-teal-50' },
    { label: 'Calories Burned', value: `${summary.totalCalories.toLocaleString()} kcal`, icon: Flame, accent: 'text-orange-600 bg-orange-50' },
    { label: 'Avg Heart Rate', value: `${Math.round(summary.avgHeartRate)} bpm`, icon: HeartPulse, accent: 'text-rose-600 bg-rose-50' },
    { label: 'Activities & Notes', value: `${summary.activityCount} / ${summary.noteCount}`, icon: NotebookPen, accent: 'text-indigo-600 bg-indigo-50' },
  ]

  return (
    <div className="space-y-6">
      {/* Hero Banner */}
      <div className="card p-6 sm:p-7 bg-gradient-to-br from-slate-900 via-indigo-950 to-slate-900 text-white border-0 overflow-hidden relative">
        <div className="relative z-10 flex flex-col lg:flex-row lg:items-center lg:justify-between gap-6">
          <div className="max-w-2xl">
            <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-white/10 text-indigo-200 text-xs font-medium mb-3">
              <ShieldCheck className="w-3.5 h-3.5" />
              Pure Java Engine · Zero java.util.* inside DSA Modules
            </div>
            <h1 className="text-2xl sm:text-3xl font-bold tracking-tight">LifeData Personal Analytics Platform</h1>
            <p className="mt-2 text-slate-300 text-sm sm:text-base leading-relaxed">
              Explore six advanced Data Structures &amp; Algorithms modules powered live by your Java backend —
              analyzing daily activities, personal journals, and sensor streams in real time.
            </p>
          </div>
          <div className="flex flex-wrap gap-2.5 shrink-0">
            <button onClick={() => onNavigate('system')} className="btn-primary bg-white text-indigo-950 hover:bg-indigo-50">
              Launch System Lab
              <ArrowRight className="w-4 h-4" />
            </button>
            <button onClick={() => onNavigate('tests')} className="btn-secondary bg-white/10 text-white hover:bg-white/20">
              Run Self-Tests (T)
            </button>
          </div>
        </div>
      </div>

      {/* KPI Row */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        {kpis.map((k) => {
          const Icon = k.icon
          return (
            <div key={k.label} className="card p-5 flex items-center justify-between">
              <div>
                <div className="text-xs font-medium text-slate-500">{k.label}</div>
                <div className="text-2xl font-bold text-slate-900 mt-1">{k.value}</div>
              </div>
              <div className={`w-11 h-11 rounded-xl flex items-center justify-center ${k.accent}`}>
                <Icon className="w-5 h-5" />
              </div>
            </div>
          )
        })}
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        <div className="card p-5">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h2 className="font-semibold text-slate-900">Daily Step Stream</h2>
              <p className="text-xs text-slate-500">Step readings from the current data store</p>
            </div>
            <Activity className="w-4 h-4 text-slate-400" />
          </div>
          <div className="h-56">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={stepsChart}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
                <XAxis dataKey="day" tick={{ fontSize: 12, fill: '#64748b' }} axisLine={false} tickLine={false} />
                <YAxis tick={{ fontSize: 12, fill: '#64748b' }} axisLine={false} tickLine={false} />
                <Tooltip contentStyle={{ borderRadius: 12, borderColor: '#e2e8f0' }} />
                <Bar dataKey="steps" fill="#0d9488" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-5">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h2 className="font-semibold text-slate-900">Activity Breakdown by Category</h2>
              <p className="text-xs text-slate-500">Calories burned and minutes invested by category</p>
            </div>
            <Flame className="w-4 h-4 text-slate-400" />
          </div>
          <div className="h-56">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={categoryData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
                <XAxis dataKey="category" tick={{ fontSize: 12, fill: '#64748b' }} axisLine={false} tickLine={false} />
                <YAxis tick={{ fontSize: 12, fill: '#64748b' }} axisLine={false} tickLine={false} />
                <Tooltip contentStyle={{ borderRadius: 12, borderColor: '#e2e8f0' }} />
                <Bar dataKey="calories" name="Calories" fill="#4f46e5" radius={[6, 6, 0, 0]} />
                <Bar dataKey="minutes" name="Minutes" fill="#94a3b8" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* 6 Modules Grid */}
      <div>
        <div className="flex items-center justify-between mb-3">
          <h2 className="text-lg font-semibold text-slate-900">Algorithm Labs</h2>
          <span className="text-xs text-slate-500">Input Data → Custom DSA Engine → Live Results</span>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {MODULES.map((m) => {
            const Icon = m.icon
            return (
              <button
                key={m.id}
                onClick={() => onNavigate(m.id)}
                className="card p-5 text-left hover:border-indigo-300 hover:shadow-md transition-all group flex flex-col justify-between"
              >
                <div>
                  <div className="flex items-center justify-between mb-3">
                    <div className={`w-10 h-10 rounded-xl flex items-center justify-center ${m.color}`}>
                      <Icon className="w-5 h-5" />
                    </div>
                    <span className="text-[11px] font-semibold uppercase tracking-wide text-slate-400">
                      {m.num}
                    </span>
                  </div>
                  <h3 className="font-semibold text-slate-900 group-hover:text-indigo-700 transition-colors">
                    {m.title}
                  </h3>
                  <p className="text-xs text-slate-500 mt-1 leading-relaxed">{m.desc}</p>
                </div>
                <div className="mt-4 pt-3 border-t border-slate-100 flex items-center justify-between gap-2">
                  <span className="text-[11px] font-mono text-slate-500 truncate">{m.algos}</span>
                  <ArrowRight className="w-4 h-4 text-slate-300 group-hover:text-indigo-600 shrink-0 transition-transform group-hover:translate-x-0.5" />
                </div>
              </button>
            )
          })}
        </div>
      </div>
    </div>
  )
}
