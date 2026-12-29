import React, { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Layout, NavId } from './components/Layout'
import { OverviewPage } from './components/OverviewPage'
import { Module1StringPage } from './components/Module1StringPage'
import { Module2SuffixPage } from './components/Module2SuffixPage'
import { Module3DPPage } from './components/Module3DPPage'
import { Module4FlowPage, Module5NPPage, Module6RandomPage } from './components/AdvancedPages'
import { DataPage } from './components/DataPage'
import { TestsPage, VivaPage } from './components/GuidePages'
import { SystemLabPage } from './components/SystemLabPage'

export default function App() {
  const [active, setActive] = useState<NavId>('overview')
  const [health, setHealth] = useState<Awaited<ReturnType<typeof api.health>> | null>(null)
  const [data, setData] = useState<any>(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  const refresh = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const [h, d] = await Promise.all([api.health(), api.data()])
      setHealth(h)
      setData(d)
    } catch (e) {
      setHealth(null)
      setError(e instanceof Error ? e.message : 'Could not reach the Java backend')
    } finally { setLoading(false) }
  }, [])
  useEffect(() => { void refresh() }, [refresh])

  let page: React.ReactNode
  switch (active) {
    case 'system': page = <SystemLabPage />; break
    case 'm1': page = <Module1StringPage />; break
    case 'm2': page = <Module2SuffixPage />; break
    case 'm3': page = <Module3DPPage />; break
    case 'm4': page = <Module4FlowPage />; break
    case 'm5': page = <Module5NPPage />; break
    case 'm6': page = <Module6RandomPage />; break
    case 'data': page = <DataPage data={data} writable={!!health?.writable} onRefresh={refresh} />; break
    case 'tests': page = <TestsPage />; break
    case 'viva': page = <VivaPage />; break
    default: page = <OverviewPage data={data} onNavigate={setActive} />
  }
  return <Layout active={active} onSelect={setActive} backendOk={!!health} javaVersion={health?.javaVersion ?? ''}>
    {error && <div className="card p-4 mb-5 border-rose-200 text-rose-800">
      <p className="font-semibold">Java backend unavailable</p>
      <p className="text-sm mt-1">Start LifeDataServer on port 8080, then retry. {error}</p>
      <button className="btn-secondary mt-3" onClick={refresh}>Retry connection</button>
    </div>}
    {loading && !data ? <div className="card p-6 text-slate-600">Loading LifeData…</div> : page}
  </Layout>
}
