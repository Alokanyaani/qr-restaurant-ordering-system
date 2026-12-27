import { describe, expect, it } from 'vitest'
import { calcTotals } from '../utils/money.js'

describe('calcTotals', () => {
  it('sums the three example bills to 1060 before tax', () => {
    const t = calcTotals([{ price: 350, quantity: 1 }, { price: 260, quantity: 1 }, { price: 450, quantity: 1 }], 0)
    expect(t.subtotal).toBe(1060); expect(t.total).toBe(1060)
  })
  it('avoids floating point drift', () => {
    const t = calcTotals([{ price: 0.1, quantity: 3 }], 0)
    expect(t.subtotal).toBe(0.3)
  })
  it('applies tax percent', () => {
    expect(calcTotals([{ price: 200, quantity: 1 }], 5).total).toBe(210)
  })
})
