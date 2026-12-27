// Display and cart-estimate helpers. The server is the source of truth for billed amounts.
// Work in integer paise to avoid floating point drift.
const toPaise = (v) => Math.round(Number(v) * 100)
export const fromPaise = (p) => p / 100

export function formatMoney(value, currency = 'INR') {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(Number(value) || 0)
}

export function calcTotals(lines, taxPercent = 0) {
  const subtotal = lines.reduce((s, l) => s + toPaise(l.price) * l.quantity, 0)
  const tax = Math.round((subtotal * Number(taxPercent)) / 100)
  return { subtotal: fromPaise(subtotal), tax: fromPaise(tax), total: fromPaise(subtotal + tax) }
}
