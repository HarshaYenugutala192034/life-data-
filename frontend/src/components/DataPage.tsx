import React, { useState } from 'react'
import { Database, Pencil, Plus, RefreshCw, Trash2, X } from 'lucide-react'
import { deleteRecord, RecordType, saveRecord } from '../api'

type Field = { key: string; label: string; kind?: 'number' | 'date' | 'datetime' | 'long'; optional?: boolean }
const fields: Record<RecordType, Field[]> = {
  activities: [
    { key: 'date', label: 'Date', kind: 'date' }, { key: 'name', label: 'Activity name' },
    { key: 'category', label: 'Category' }, { key: 'durationMin', label: 'Duration (minutes)', kind: 'number' },
    { key: 'calories', label: 'Calories', kind: 'number' }, { key: 'intensity', label: 'Intensity', kind: 'number' },
    { key: 'notes', label: 'Notes', kind: 'long', optional: true },
  ],
  notes: [
    { key: 'date', label: 'Date', kind: 'date' }, { key: 'title', label: 'Title' },
    { key: 'body', label: 'Journal entry', kind: 'long' },
  ],
  sensors: [
    { key: 'timestamp', label: 'Timestamp', kind: 'datetime' }, { key: 'sensorName', label: 'Sensor name' },
    { key: 'value', label: 'Value', kind: 'number' }, { key: 'unit', label: 'Unit' },
    { key: 'status', label: 'Status' },
  ],
}
const types: RecordType[] = ['activities', 'notes', 'sensors']
const labels = { activities: 'Activities', notes: 'Notes', sensors: 'Sensor readings' }

export function DataPage({ data, writable, onRefresh }: { data: any; writable: boolean; onRefresh: () => Promise<void> }) {
  const [type, setType] = useState<RecordType>('activities')
  const [editing, setEditing] = useState<number | 'new' | null>(null)
  const [form, setForm] = useState<Record<string, string>>({})
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const rows: any[] = data?.[type] ?? []

  const open = (row?: any) => {
    const next: Record<string, string> = {}
    for (const f of fields[type]) next[f.key] = row ? String(row[f.key] ?? '') : ''
    setForm(next); setEditing(row ? row.id : 'new'); setMessage('')
  }
  const submit = async (e: React.FormEvent) => {
    e.preventDefault()
    setBusy(true); setMessage('')
    try {
      const record: Record<string, unknown> = {}
      for (const f of fields[type]) record[f.key] = f.kind === 'number' ? Number(form[f.key]) : form[f.key]
      await saveRecord(type, record, typeof editing === 'number' ? editing : undefined)
      setEditing(null)
      await onRefresh()
      setMessage('Record saved.')
    } catch (err) { setMessage(err instanceof Error ? err.message : 'Could not save record') }
    finally { setBusy(false) }
  }
  const remove = async (id: number) => {
    if (!window.confirm('Delete this record from MongoDB?')) return
    setBusy(true); setMessage('')
    try { await deleteRecord(type, id); setEditing(null); await onRefresh(); setMessage('Record deleted.') }
    catch (err) { setMessage(err instanceof Error ? err.message : 'Could not delete record') }
    finally { setBusy(false) }
  }
  return <div className="space-y-5">
    <div>
      <span className="badge bg-teal-50 text-teal-700"><Database className="w-3.5 h-3.5" /> Personal data</span>
      <h1 className="text-2xl font-bold mt-2">Records</h1>
      <p className="text-sm text-slate-500 mt-1">Manage the records used by the dashboard and algorithm modules.</p>
    </div>
    {!writable && <div className="card p-4 text-sm text-amber-800 bg-amber-50">File mode is read-only. Start the backend with MongoDB to edit records.</div>}
    <div className="flex flex-wrap gap-2 items-center">
      {types.map(t => <button key={t} className={t === type ? 'btn-primary' : 'btn-secondary'}
        onClick={() => { setType(t); setEditing(null); setMessage('') }}>{labels[t]}</button>)}
      <button className="btn-secondary ml-auto" onClick={() => void onRefresh()} disabled={busy}><RefreshCw className="w-4 h-4" /> Refresh</button>
      {writable && <button className="btn-primary" onClick={() => open()} disabled={busy}><Plus className="w-4 h-4" /> Add record</button>}
    </div>
    {message && <div role="status" className="card p-3 text-sm text-slate-700">{message}</div>}
    {editing !== null && <form onSubmit={submit} className="card p-5 space-y-4">
      <div className="flex justify-between items-center"><h2 className="font-semibold">{editing === 'new' ? 'Add record' : 'Edit record'}</h2>
        <button type="button" onClick={() => setEditing(null)} aria-label="Close form"><X className="w-5 h-5" /></button></div>
      <div className="grid sm:grid-cols-2 gap-4">
        {fields[type].map(f => <label key={f.key} className={f.kind === 'long' ? 'sm:col-span-2' : ''}>
          <span className="block text-sm font-medium text-slate-700 mb-1">{f.label}</span>
          {f.kind === 'long'
            ? <textarea className="input-field" rows={3} required={!f.optional} value={form[f.key]} onChange={e => setForm({ ...form, [f.key]: e.target.value })} />
            : <input className="input-field" type={f.kind === 'datetime' ? 'datetime-local' : f.kind || 'text'}
                step={f.kind === 'number' ? (type === 'sensors' ? 'any' : '1') : undefined}
                min={f.kind === 'number' && type !== 'sensors' ? 0 : undefined}
                required={!f.optional} value={form[f.key]} onChange={e => setForm({ ...form, [f.key]: e.target.value })} />}
        </label>)}
      </div>
      <button className="btn-primary" disabled={busy}>{busy ? 'Saving…' : 'Save record'}</button>
    </form>}
    <div className="card p-5">
      <h2 className="font-semibold mb-3">{labels[type]} <span className="text-sm text-slate-400">({rows.length})</span></h2>
      <div className="table-wrap">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-slate-500"><tr><th className="p-3">ID</th>
            {fields[type].map(f => <th key={f.key} className="p-3 whitespace-nowrap">{f.label}</th>)}
            {writable && <th className="p-3">Actions</th>}</tr></thead>
          <tbody className="divide-y divide-slate-100">{rows.map(row => <tr key={row.id}>
            <td className="p-3 text-slate-400">{row.id}</td>
            {fields[type].map(f => <td key={f.key} className="p-3 min-w-[90px] max-w-sm break-words">{String(row[f.key] ?? '')}</td>)}
            {writable && <td className="p-3"><div className="flex gap-2">
              <button aria-label="Edit record" onClick={() => open(row)} disabled={busy}><Pencil className="w-4 h-4 text-indigo-600" /></button>
              <button aria-label="Delete record" onClick={() => void remove(row.id)} disabled={busy}><Trash2 className="w-4 h-4 text-rose-600" /></button>
            </div></td>}
          </tr>)}</tbody>
        </table>
      </div>
      {!rows.length && <p className="text-sm text-slate-500 mt-3">No records yet.</p>}
    </div>
  </div>
}
