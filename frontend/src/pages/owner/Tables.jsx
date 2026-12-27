import { useCallback, useEffect, useState } from 'react'
import { toast } from 'react-toastify'
import api, { errorMessage } from '../../services/api.js'

export default function Tables() {
  const [tables, setTables] = useState(null)
  const [number, setNumber] = useState('')
  const [qr, setQr] = useState(null) // { table, url }

  const load = useCallback(async () => {
    try { setTables((await api.get('/api/owner/tables')).data) } catch (e) { toast.error(errorMessage(e)); setTables([]) }
  }, [])
  useEffect(() => { load() }, [load])
  useEffect(() => () => { if (qr?.url) URL.revokeObjectURL(qr.url) }, [qr])

  const add = async (e) => {
    e.preventDefault()
    if (!number.trim()) return
    try { await api.post('/api/owner/tables', { tableNumber: number.trim() }); setNumber(''); toast.success('Table added'); load() }
    catch (er) { toast.error(errorMessage(er)) }
  }
  const setActive = async (t, active) => {
    try { await api.put(`/api/owner/tables/${t.id}`, { tableNumber: t.tableNumber, active }); load() } catch (e) { toast.error(errorMessage(e)) }
  }
  const remove = async (t) => {
    if (!window.confirm(`Delete table ${t.tableNumber}? Its QR code will stop working.`)) return
    try { await api.delete(`/api/owner/tables/${t.id}`); toast.success('Table deleted'); load() } catch (e) { toast.error(errorMessage(e)) }
  }
  const showQr = async (t) => {
    try {
      const { data } = await api.get(`/api/owner/tables/${t.id}/qr?size=640`, { responseType: 'blob' })
      setQr({ table: t, url: URL.createObjectURL(data) })
    } catch (e) { toast.error(errorMessage(e)) }
  }

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Tables & QR codes</h1>
      <form onSubmit={add} className="flex gap-2">
        <label className="sr-only" htmlFor="tn">Table number</label>
        <input id="tn" className="field max-w-xs" placeholder="Table number, e.g. 5" value={number} onChange={(e) => setNumber(e.target.value)} />
        <button className="btn-primary">Add table</button>
      </form>

      {tables === null && <p className="text-sm">Loading tables…</p>}
      {tables && tables.length === 0 && <p className="rounded-lg border border-dashed border-line p-6 text-center text-sm">No tables yet. Add table 1 to get its QR code.</p>}
      <ul className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
        {(tables ?? []).map((t) => (
          <li key={t.id} className="rounded-lg border border-line bg-white p-4">
            <p className="text-lg font-semibold">Table {t.tableNumber}</p>
            <p className="text-xs text-ink/60">{t.active ? 'Active' : 'Inactive'} · {t.activeSessions} customer session{t.activeSessions === 1 ? '' : 's'}</p>
            <p className="mt-2 break-all text-xs text-ink/60">{t.qrUrl}</p>
            <div className="mt-3 flex flex-wrap gap-2">
              <button className="btn-primary" onClick={() => showQr(t)}>View QR</button>
              <button className="btn-ghost" onClick={() => setActive(t, !t.active)}>{t.active ? 'Deactivate' : 'Activate'}</button>
              <button className="btn-danger" onClick={() => remove(t)}>Delete</button>
            </div>
          </li>
        ))}
      </ul>

      {qr && (
        <div role="dialog" aria-modal="true" aria-label={`QR code for table ${qr.table.tableNumber}`}
          className="fixed inset-0 z-10 flex items-center justify-center bg-black/50 p-4">
          <div className="w-full max-w-sm rounded-lg bg-white p-5 text-center">
            <h2 className="text-lg font-semibold">Table {qr.table.tableNumber}</h2>
            <img src={qr.url} alt={`QR code for table ${qr.table.tableNumber}`} className="mx-auto my-3 h-64 w-64" />
            <div className="no-print flex justify-center gap-2">
              <a className="btn-primary" href={qr.url} download={`table-${qr.table.tableNumber}-qr.png`}>Download PNG</a>
              <button className="btn-ghost" onClick={() => window.print()}>Print</button>
              <button className="btn-ghost" onClick={() => setQr(null)}>Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
