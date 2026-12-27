// Pure reducer, one cart per customer session. Prices here are display-only; the server re-prices every order.
export const emptyCart = { lines: [] }

export function cartReducer(state, action) {
  switch (action.type) {
    case 'add': {
      const { item } = action
      if (!item.available) return state
      const found = state.lines.find((l) => l.id === item.id)
      const lines = found
        ? state.lines.map((l) => (l.id === item.id ? { ...l, quantity: l.quantity + 1 } : l))
        : [...state.lines, { id: item.id, name: item.name, price: item.price, veg: item.veg, quantity: 1 }]
      return { lines }
    }
    case 'decrease':
      return { lines: state.lines.flatMap((l) => (l.id !== action.id ? [l] : l.quantity > 1 ? [{ ...l, quantity: l.quantity - 1 }] : [])) }
    case 'remove':
      return { lines: state.lines.filter((l) => l.id !== action.id) }
    case 'clear':
      return emptyCart
    case 'load':
      return action.state && Array.isArray(action.state.lines) ? action.state : emptyCart
    default:
      return state
  }
}
