import React from 'react'
import {
  Activity,
  AlignLeft,
  Binary,
  BookOpen,
  CheckCircle2,
  Cpu,
  Database,
  GitBranch,
  LayoutDashboard,
  Network,
  Search,
  Shuffle,
  Menu,
  X,
} from 'lucide-react'

export type NavId =
  | 'overview'
  | 'system'
  | 'm1'
  | 'm2'
  | 'm3'
  | 'm4'
  | 'm5'
  | 'm6'
  | 'data'
  | 'tests'
  | 'viva'

interface NavItem {
  id: NavId
  label: string
  subtitle?: string
  icon: React.ElementType
  section: 'core' | 'modules' | 'tools'
}

export const NAV_ITEMS: NavItem[] = [
  { id: 'overview', label: 'Dashboard', icon: LayoutDashboard, section: 'core' },
  { id: 'system', label: '1. System Lab', subtitle: 'Query families · design', icon: Cpu, section: 'modules' },
  { id: 'm1', label: '2. String Algorithms', subtitle: 'KMP · Z · RK · AC', icon: Search, section: 'modules' },
  { id: 'm2', label: '2. Suffix Structures', subtitle: 'SA · LCP · SAM', icon: AlignLeft, section: 'modules' },
  { id: 'm3', label: '3. Dynamic Programming', subtitle: 'Edit · Align · Bitmask', icon: Binary, section: 'modules' },
  { id: 'm4', label: '4. Network Flow', subtitle: 'FF · EK · Dinic · Cut', icon: Network, section: 'modules' },
  { id: 'm5', label: '5. NP-Completeness', subtitle: 'SAT · Clique · Approx', icon: GitBranch, section: 'modules' },
  { id: 'm6', label: '6. Randomized & Parallel', subtitle: 'QR · MR · Scan', icon: Shuffle, section: 'modules' },
  { id: 'data', label: 'Personal Data', icon: Database, section: 'tools' },
  { id: 'tests', label: 'Self-Test Suite', icon: CheckCircle2, section: 'tools' },
  { id: 'viva', label: 'Viva & Syllabus Guide', icon: BookOpen, section: 'tools' },
]

interface LayoutProps {
  active: NavId
  onSelect: (id: NavId) => void
  backendOk: boolean
  javaVersion: string
  children: React.ReactNode
}

export function Layout({ active, onSelect, backendOk, javaVersion, children }: LayoutProps) {
  const [mobileOpen, setMobileOpen] = React.useState(false)

  const renderGroup = (title: string, section: NavItem['section']) => (
    <div className="mb-5">
      <div className="px-3 mb-1.5 text-[11px] font-semibold uppercase tracking-wider text-slate-400">
        {title}
      </div>
      <div className="space-y-0.5">
        {NAV_ITEMS.filter((i) => i.section === section).map((item) => {
          const Icon = item.icon
          const isActive = active === item.id
          return (
            <button
              key={item.id}
              onClick={() => {
                onSelect(item.id)
                setMobileOpen(false)
              }}
              className={`w-full flex items-center gap-3 px-3 py-2 rounded-xl text-left transition-colors ${
                isActive
                  ? 'bg-indigo-50 text-indigo-700 font-medium'
                  : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
              }`}
            >
              <Icon className={`w-4 h-4 shrink-0 ${isActive ? 'text-indigo-600' : 'text-slate-400'}`} />
              <div className="min-w-0">
                <div className="text-[13px] truncate leading-tight">{item.label}</div>
                {item.subtitle && (
                  <div className={`text-[10px] truncate mt-0.5 ${isActive ? 'text-indigo-500' : 'text-slate-400'}`}>
                    {item.subtitle}
                  </div>
                )}
              </div>
            </button>
          )
        })}
      </div>
    </div>
  )

  const sidebarContent = (
    <div className="flex flex-col h-full bg-white border-r border-slate-200/80 w-64">
      <div className="px-5 py-5 border-b border-slate-100 flex items-center gap-3">
        <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-indigo-600 to-teal-500 flex items-center justify-center shadow-sm">
          <Activity className="w-5 h-5 text-white" />
        </div>
        <div>
          <div className="font-bold text-slate-900 text-base leading-none">LifeData</div>
          <div className="text-[11px] text-slate-500 mt-1">DSA-3 Analytics Engine</div>
        </div>
      </div>

      <nav className="flex-1 overflow-y-auto px-3 py-4 mono-scroll">
        {renderGroup('Overview', 'core')}
        {renderGroup('Algorithm Modules', 'modules')}
        {renderGroup('Data & Testing', 'tools')}
      </nav>

      <div className="p-4 border-t border-slate-100">
        <div className="rounded-xl bg-slate-50 border border-slate-200/70 p-3">
          <div className="flex items-center justify-between text-xs font-medium text-slate-700">
            <span className="flex items-center gap-1.5">
              <Cpu className="w-3.5 h-3.5 text-slate-500" />
              Java Engine
            </span>
            <span className={`inline-flex items-center gap-1 text-[11px] ${backendOk ? 'text-emerald-600' : 'text-rose-600'}`}>
              <span className={`w-2 h-2 rounded-full ${backendOk ? 'bg-emerald-500' : 'bg-rose-500'}`} />
              {backendOk ? 'Live' : 'Offline'}
            </span>
          </div>
          <div className="mt-1.5 text-[11px] text-slate-500 leading-snug">
            {backendOk ? `JDK ${javaVersion} · Zero java.util.* in engine` : 'Start LifeDataServer on :8080'}
          </div>
        </div>
      </div>
    </div>
  )

  return (
    <div className="min-h-screen flex bg-[#f6f8fb]">
      {/* Desktop Sidebar */}
      <aside className="hidden lg:block fixed inset-y-0 left-0 z-30">
        {sidebarContent}
      </aside>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="lg:hidden fixed inset-0 z-50 flex">
          <div className="fixed inset-0 bg-slate-900/40" onClick={() => setMobileOpen(false)} />
          <div className="relative z-10 h-full">{sidebarContent}</div>
          <button
            className="absolute top-4 left-[16.75rem] z-20 p-2 rounded-full bg-white shadow text-slate-700"
            onClick={() => setMobileOpen(false)}
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Main Content */}
      <div className="flex-1 lg:pl-64 flex flex-col min-w-0">
        <header className="lg:hidden sticky top-0 z-20 bg-white/95 backdrop-blur border-b border-slate-200 px-4 py-3 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <button onClick={() => setMobileOpen(true)} className="p-1.5 rounded-lg hover:bg-slate-100">
              <Menu className="w-5 h-5 text-slate-700" />
            </button>
            <span className="font-bold text-slate-900">LifeData</span>
          </div>
          <span className={`badge ${backendOk ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'}`}>
            {backendOk ? 'API Connected' : 'API Offline'}
          </span>
        </header>

        <main className="flex-1 p-5 sm:p-7 lg:p-8 max-w-7xl w-full mx-auto">
          {children}
        </main>
      </div>
    </div>
  )
}
