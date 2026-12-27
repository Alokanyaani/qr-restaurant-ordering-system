import { describe, expect, it } from 'vitest'
import { cartReducer, emptyCart } from '../context/cartReducer.js'

const biryani = { id: 1, name: 'Biryani', price: 250, veg: false, available: true }
const paneer = { id: 2, name: 'Paneer', price: 180, veg: true, available: true }

describe('cartReducer', () => {
  it('adds and increments items', () => {
    let s = cartReducer(emptyCart, { type: 'add', item: biryani })
    s = cartReducer(s, { type: 'add', item: biryani })
    expect(s.lines).toEqual([expect.objectContaining({ id: 1, quantity: 2 })])
  })
  it('decreases and removes at zero', () => {
    let s = cartReducer(emptyCart, { type: 'add', item: biryani })
    s = cartReducer(s, { type: 'decrease', id: 1 })
    expect(s.lines).toHaveLength(0)
  })
  it('ignores unavailable items', () => {
    expect(cartReducer(emptyCart, { type: 'add', item: { ...biryani, available: false } })).toBe(emptyCart)
  })
  it('removes and clears', () => {
    let s = cartReducer(cartReducer(emptyCart, { type: 'add', item: biryani }), { type: 'add', item: paneer })
    s = cartReducer(s, { type: 'remove', id: 1 })
    expect(s.lines.map((l) => l.id)).toEqual([2])
    expect(cartReducer(s, { type: 'clear' }).lines).toEqual([])
  })
  it('keeps two sessions independent (separate state objects)', () => {
    const a = cartReducer(emptyCart, { type: 'add', item: biryani })
    const b = cartReducer(emptyCart, { type: 'add', item: paneer })
    expect(a.lines[0].id).toBe(1); expect(b.lines[0].id).toBe(2)
  })
  it('rejects malformed saved state', () => {
    expect(cartReducer(emptyCart, { type: 'load', state: { nope: true } })).toBe(emptyCart)
  })
})
