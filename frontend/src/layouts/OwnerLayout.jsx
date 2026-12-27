import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

const links = [
  ['/owner', 'Overview', true],
  ['/owner/menu', 'Menu'],
  ['/owner/tables', 'Tables & QR'],
]

export default function OwnerLayout() {
  const { restaurant, user, logout } = useAuth()
  const navigate = useNavigate()
  const cls = ({ isActive }) =>
    `block rounded-md px-3 py-2 text-sm font-medium ${isActive ? 'bg-harbor text-white' : 'text-ink hover:bg-harbor-soft'}`
  return (
    <div className="min-h-screen md:flex">
      <aside className="no-print border-b border-line bg-white p-4 md:w-60 md:border-b-0 md:border-r">
        <p className="text-lg font-bold">{restaurant?.name}</p>
        <p className="mb-4 text-xs text-ink/60">{user?.fullName}</p>
        <nav className="flex gap-2 md:block md:space-y-1" aria-label="Owner navigation">
          {links.map(([to, label, end]) => <NavLink key={to} to={to} end={end} className={cls}>{label}</NavLink>)}
        </nav>
        <button className="btn-ghost mt-4 w-full" onClick={async () => { await logout(); navigate('/login') }}>Log out</button>
      </aside>
      <main className="flex-1 p-4 md:p-8"><Outlet /></main>
    </div>
  )
}
