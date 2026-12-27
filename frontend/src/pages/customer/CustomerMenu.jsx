import { useEffect, useMemo, useState } from 'react'
import { useParams } from 'react-router-dom'
import axios from 'axios'
import { API_BASE } from '../../services/api.js'
import { CartProvider, useCart } from '../../context/CartContext.jsx'
import { calcTotals, formatMoney } from '../../utils/money.js'

const sessionKey = (slug, qr) => `qr.session.${slug}.${qr}`

export default function CustomerMenu() {
  const { slug, tableQr } = useParams()
  const [state, setState] = useState({ status: 'loading' })

  useEffect(() => {
    let cancelled = false
    ;(async () => {
      try {
        // Present our own previous token (if any) so a reload recovers OUR session; other people scanning get a new one.
        const saved = localStorage.getItem(sessionKey(slug, tableQr))
        const [menu, session] = await Promise.all([
          axios.get(`${API_BASE}/api/public/${slug}/menu`),
          axios.post(`${API_BASE}/api/public/sessions`, { slug, tableQr }, saved ? { headers: { 'X-Session-Token': saved } } : undefined),
        ])
        localStorage.setItem(sessionKey(slug, tableQr), session.data.sessionToken)
        if (!cancelled) setState({ status: 'ready', menu: menu.data, session: session.data })
      } catch (e) {
        if (!cancelled) setState({ status: 'error', notFound: e?.response?.status === 404 })
      }
    })()
    return () => { cancelled = true }
  }, [slug, tableQr])

  if (state.status === 'loading') return <p className="p-6 text-center text-sm">Loading menu…</p>
  if (state.status === 'error') return (
    <div className="p-8 text-center">
      <h1 className="text-xl font-bold">{state.notFound ? 'This QR code is not active' : 'Could not load the menu'}</h1>
      <p className="mt-2 text-sm">{state.notFound ? 'Ask a staff member for help.' : 'Check your connection and reload the page.'}</p>
    </div>
  )
  return (
    <CartProvider storageKey={`qr.cart.${state.session.sessionId}`}>
      <MenuView menu={state.menu} session={state.session} />
    </CartProvider>
  )
}

function MenuView({ menu, session }) {
  const { restaurant, categories, items } = menu
  const { cart, dispatch } = useCart()
  const [veg, setVeg] = useState('all')
  const [q, setQ] = useState('')
  const [open, setOpen] = useState(false)

  const filtered = useMemo(() => items.filter((i) =>
    (veg === 'all' || (veg === 'veg') === i.veg) && i.name.toLowerCase().includes(q.toLowerCase())), [items, veg, q])
  const groups = [...categories.map((c) => ({ id: c.id, name: c.name })), { id: null, name: 'Other' }]
    .map((g) => ({ ...g, items: filtered.filter((i) => (i.categoryId ?? null) === g.id) })).filter((g) => g.items.length)
  const count = cart.lines.reduce((s, l) => s + l.quantity, 0)
  const totals = calcTotals(cart.lines, restaurant.taxPercent)
  const qty = (id) => cart.lines.find((l) => l.id === id)?.quantity ?? 0

  return (
    <div className="mx-auto max-w-xl pb-24">
      <header className="border-b border-line bg-white p-4">
        <h1 className="text-xl font-bold">{restaurant.name}</h1>
        {restaurant.description && <p className="text-sm text-ink/70">{restaurant.description}</p>}
        <p className="mt-1 text-sm font-medium text-harbor">Table {session.tableNumber}</p>
      </header>

      <div className="sticky top-0 z-10 flex gap-2 border-b border-line bg-mist p-3">
        <label className="sr-only" htmlFor="search">Search dishes</label>
        <input id="search" className="field" placeholder="Search dishes" value={q} onChange={(e) => setQ(e.target.value)} />
        <label className="sr-only" htmlFor="vegf">Filter by type</label>
        <select id="vegf" className="field w-28" value={veg} onChange={(e) => setVeg(e.target.value)}>
          <option value="all">All</option><option value="veg">Veg</option><option value="nonveg">Non-veg</option>
        </select>
      </div>

      {groups.length === 0 && <p className="p-8 text-center text-sm">No dishes match. The menu may still be empty.</p>}
      {groups.map((g) => (
        <section key={g.name} className="p-3">
          <h2 className="mb-2 text-lg font-semibold">{g.name}</h2>
          <ul className="space-y-2">
            {g.items.map((i) => (
              <li key={i.id} className="flex gap-3 rounded-lg border border-line bg-white p-3">
                {i.imageUrl && <img src={i.imageUrl} alt="" loading="lazy" className="h-20 w-20 rounded-md object-cover" />}
                <div className="flex-1">
                  <p className="font-medium">
                    <span aria-label={i.veg ? 'Veg' : 'Non-veg'} className={`mr-2 inline-block h-3 w-3 rounded-sm border-2 ${i.veg ? 'border-green-700' : 'border-red-700'}`} />
                    {i.name}
                  </p>
                  {i.description && <p className="text-xs text-ink/70">{i.description}</p>}
                  <div className="mt-2 flex items-center justify-between">
                    <span className="text-sm font-semibold">{formatMoney(i.price, restaurant.currency)}</span>
                    {!i.available ? <span className="text-xs font-medium text-danger">Out of stock</span>
                      : qty(i.id) === 0 ? <button className="btn-primary px-3 py-1" onClick={() => dispatch({ type: 'add', item: i })}>Add</button>
                      : (
                        <span className="flex items-center gap-2">
                          <button className="btn-ghost px-3 py-1" aria-label={`Remove one ${i.name}`} onClick={() => dispatch({ type: 'decrease', id: i.id })}>−</button>
                          <span aria-live="polite" className="w-5 text-center text-sm">{qty(i.id)}</span>
                          <button className="btn-ghost px-3 py-1" aria-label={`Add one ${i.name}`} onClick={() => dispatch({ type: 'add', item: i })}>+</button>
                        </span>
                      )}
                  </div>
                </div>
              </li>
            ))}
          </ul>
        </section>
      ))}

      {count > 0 && (
        <div className="fixed inset-x-0 bottom-0 border-t border-line bg-white p-3">
          <div className="mx-auto max-w-xl">
            <button className="btn-accent w-full" onClick={() => setOpen(true)}>View cart · {count} item{count > 1 ? 's' : ''} · {formatMoney(totals.total, restaurant.currency)}</button>
          </div>
        </div>
      )}

      {open && (
        <div role="dialog" aria-modal="true" aria-label="Your cart" className="fixed inset-0 z-20 flex items-end bg-black/50">
          <div className="mx-auto max-h-[85vh] w-full max-w-xl overflow-auto rounded-t-xl bg-white p-4">
            <h2 className="text-lg font-bold">Your cart</h2>
            <ul className="my-3 divide-y divide-line">
              {cart.lines.map((l) => (
                <li key={l.id} className="flex items-center justify-between py-2 text-sm">
                  <span>{l.quantity} × {l.name}</span>
                  <span className="flex items-center gap-3">
                    {formatMoney(l.price * l.quantity, restaurant.currency)}
                    <button className="text-danger underline" onClick={() => dispatch({ type: 'remove', id: l.id })}>Remove</button>
                  </span>
                </li>
              ))}
            </ul>
            <dl className="space-y-1 text-sm">
              <div className="flex justify-between"><dt>Subtotal</dt><dd>{formatMoney(totals.subtotal, restaurant.currency)}</dd></div>
              <div className="flex justify-between"><dt>Tax ({restaurant.taxPercent}%)</dt><dd>{formatMoney(totals.tax, restaurant.currency)}</dd></div>
              <div className="flex justify-between font-bold"><dt>Total</dt><dd>{formatMoney(totals.total, restaurant.currency)}</dd></div>
            </dl>
            <p className="mt-3 rounded-md bg-harbor-soft p-2 text-xs">Placing orders is not built yet. This cart is private to your session on this table.</p>
            <button className="btn-ghost mt-3 w-full" onClick={() => setOpen(false)}>Keep browsing</button>
          </div>
        </div>
      )}
    </div>
  )
}
