import { createContext, useContext, useEffect, useReducer } from 'react'
import { cartReducer, emptyCart } from './cartReducer.js'

const CartContext = createContext(null)
export const useCart = () => useContext(CartContext)

/** storageKey must include the customer session id so two people on one device/table never share a cart. */
export function CartProvider({ storageKey, children }) {
  const [cart, dispatch] = useReducer(cartReducer, emptyCart, () => {
    try { return JSON.parse(sessionStorage.getItem(storageKey)) || emptyCart } catch { return emptyCart }
  })
  useEffect(() => { try { sessionStorage.setItem(storageKey, JSON.stringify(cart)) } catch { /* storage unavailable */ } }, [cart, storageKey])
  return <CartContext.Provider value={{ cart, dispatch }}>{children}</CartContext.Provider>
}
