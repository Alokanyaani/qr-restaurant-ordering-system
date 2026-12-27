import { useCallback, useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { toast } from 'react-toastify'
import api, { errorMessage } from '../../services/api.js'
import { formatMoney } from '../../utils/money.js'

const blank = { name: '', description: '', price: '', categoryId: '', veg: 'true', imageUrl: '', available: true }

export default function MenuManagement() {
  const [items, setItems] = useState(null)
  const [categories, setCategories] = useState([])
  const [editing, setEditing] = useState(null)
  const [query, setQuery] = useState('')
  const [newCategory, setNewCategory] = useState('')
  const { register, handleSubmit, reset, formState: { errors, isSubmitting } } = useForm({ defaultValues: blank })

  const load = useCallback(async () => {
    try {
      const [i, c] = await Promise.all([api.get('/api/owner/menu'), api.get('/api/owner/categories')])
      setItems(i.data); setCategories(c.data)
    } catch (e) { toast.error(errorMessage(e)); setItems([]) }
  }, [])
  useEffect(() => { load() }, [load])

  const startEdit = (item) => {
    setEditing(item.id)
    reset({ ...item, categoryId: item.categoryId ?? '', veg: String(item.veg), description: item.description ?? '', imageUrl: item.imageUrl ?? '' })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
  const cancel = () => { setEditing(null); reset(blank) }

  const onSubmit = async (v) => {
    const body = { name: v.name, description: v.description || null, price: Number(v.price), veg: v.veg === 'true',
      categoryId: v.categoryId ? Number(v.categoryId) : null, imageUrl: v.imageUrl || null, available: !!v.available }
    try {
      if (editing) await api.put(`/api/owner/menu/${editing}`, body); else await api.post('/api/owner/menu', body)
      toast.success(editing ? 'Item updated' : 'Item added'); cancel(); load()
    } catch (e) { toast.error(errorMessage(e)) }
  }
  const remove = async (item) => {
    if (!window.confirm(`Delete "${item.name}"? Past orders keep their record.`)) return
    try { await api.delete(`/api/owner/menu/${item.id}`); toast.success('Item deleted'); load() } catch (e) { toast.error(errorMessage(e)) }
  }
  const toggle = async (item) => {
    try {
      await api.put(`/api/owner/menu/${item.id}`, { name: item.name, description: item.description, price: item.price,
        veg: item.veg, categoryId: item.categoryId, imageUrl: item.imageUrl, available: !item.available })
      load()
    } catch (e) { toast.error(errorMessage(e)) }
  }
  const addCategory = async (e) => {
    e.preventDefault()
    if (!newCategory.trim()) return
    try { await api.post('/api/owner/categories', { name: newCategory.trim() }); setNewCategory(''); load() } catch (er) { toast.error(errorMessage(er)) }
  }
  const catName = (id) => categories.find((c) => c.id === id)?.name ?? 'Uncategorised'
  const shown = (items ?? []).filter((i) => i.name.toLowerCase().includes(query.toLowerCase()))

  return (
    <div className="space-y-8">
      <h1 className="text-2xl font-bold">Menu</h1>

      <section className="rounded-lg border border-line bg-white p-4">
        <h2 className="mb-3 font-semibold">Categories</h2>
        <form onSubmit={addCategory} className="flex gap-2">
          <label className="sr-only" htmlFor="cat">New category</label>
          <input id="cat" className="field max-w-xs" placeholder="e.g. Starters" value={newCategory} onChange={(e) => setNewCategory(e.target.value)} />
          <button className="btn-ghost">Add category</button>
        </form>
        <p className="mt-2 text-sm text-ink/70">{categories.length ? categories.map((c) => c.name).join(', ') : 'No categories yet.'}</p>
      </section>

      <section className="rounded-lg border border-line bg-white p-4">
        <h2 className="mb-3 font-semibold">{editing ? 'Edit item' : 'Add item'}</h2>
        <form onSubmit={handleSubmit(onSubmit)} noValidate className="grid gap-3 md:grid-cols-2">
          <div>
            <label className="label" htmlFor="name">Name</label>
            <input id="name" className="field" {...register('name', { required: 'Enter a name' })} />
            {errors.name && <p className="err" role="alert">{errors.name.message}</p>}
          </div>
          <div>
            <label className="label" htmlFor="price">Price (₹)</label>
            <input id="price" type="number" step="0.01" min="0" className="field"
              {...register('price', { required: 'Enter a price', min: { value: 0, message: 'Price cannot be negative' } })} />
            {errors.price && <p className="err" role="alert">{errors.price.message}</p>}
          </div>
          <div>
            <label className="label" htmlFor="categoryId">Category</label>
            <select id="categoryId" className="field" {...register('categoryId')}>
              <option value="">Uncategorised</option>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </div>
          <div>
            <label className="label" htmlFor="veg">Type</label>
            <select id="veg" className="field" {...register('veg')}>
              <option value="true">Veg</option><option value="false">Non-veg</option>
            </select>
          </div>
          <div className="md:col-span-2">
            <label className="label" htmlFor="description">Description</label>
            <textarea id="description" rows="2" className="field" {...register('description')} />
          </div>
          <div className="md:col-span-2">
            <label className="label" htmlFor="imageUrl">Image URL</label>
            <input id="imageUrl" className="field" placeholder="https://…" {...register('imageUrl')} />
            <p className="mt-1 text-xs text-ink/60">Image upload is not built yet; paste a link to a hosted image.</p>
          </div>
          <label className="flex items-center gap-2 text-sm"><input type="checkbox" {...register('available')} /> Available to order</label>
          <div className="flex gap-2 md:col-span-2">
            <button className="btn-primary" disabled={isSubmitting}>{editing ? 'Save changes' : 'Add item'}</button>
            {editing && <button type="button" className="btn-ghost" onClick={cancel}>Cancel</button>}
          </div>
        </form>
      </section>

      <section>
        <div className="mb-3 flex items-center justify-between gap-3">
          <h2 className="font-semibold">Items</h2>
          <label className="sr-only" htmlFor="q">Search items</label>
          <input id="q" className="field max-w-xs" placeholder="Search items" value={query} onChange={(e) => setQuery(e.target.value)} />
        </div>
        {items === null && <p className="text-sm">Loading menu…</p>}
        {items && shown.length === 0 && <p className="rounded-lg border border-dashed border-line p-6 text-center text-sm">No items yet. Add your first dish above.</p>}
        <ul className="space-y-2">
          {shown.map((i) => (
            <li key={i.id} className="flex flex-wrap items-center justify-between gap-2 rounded-lg border border-line bg-white p-3">
              <div>
                <p className="font-medium">
                  <span aria-label={i.veg ? 'Veg' : 'Non-veg'} className={`mr-2 inline-block h-3 w-3 rounded-sm border-2 ${i.veg ? 'border-green-700' : 'border-red-700'}`} />
                  {i.name}
                </p>
                <p className="text-xs text-ink/60">{catName(i.categoryId)} · {formatMoney(i.price)} · {i.available ? 'Available' : 'Out of stock'}</p>
              </div>
              <div className="flex gap-2">
                <button className="btn-ghost" onClick={() => toggle(i)}>{i.available ? 'Mark out of stock' : 'Mark available'}</button>
                <button className="btn-ghost" onClick={() => startEdit(i)}>Edit</button>
                <button className="btn-danger" onClick={() => remove(i)}>Delete</button>
              </div>
            </li>
          ))}
        </ul>
      </section>
    </div>
  )
}
