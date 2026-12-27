import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext.jsx'

export default function Overview() {
  const { restaurant } = useAuth()
  return (
    <div className="max-w-2xl">
      <h1 className="text-2xl font-bold">Welcome, {restaurant?.name}</h1>
      <p className="mt-2 text-sm text-ink/70">
        Set up your menu and tables first. Live orders, the kitchen view, billing and analytics are not built yet.
      </p>
      <ol className="mt-6 list-decimal space-y-3 pl-5 text-sm">
        <li><Link className="text-harbor underline" to="/owner/menu">Add categories and menu items</Link></li>
        <li><Link className="text-harbor underline" to="/owner/tables">Add tables and download their QR codes</Link></li>
        <li>Scan a QR code with a phone to see the customer menu.</li>
      </ol>
    </div>
  )
}
