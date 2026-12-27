import { Link, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './routes/ProtectedRoute.jsx'
import OwnerLayout from './layouts/OwnerLayout.jsx'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import Overview from './pages/owner/Overview.jsx'
import MenuManagement from './pages/owner/MenuManagement.jsx'
import Tables from './pages/owner/Tables.jsx'
import CustomerMenu from './pages/customer/CustomerMenu.jsx'

const NotFound = () => (
  <div className="p-10 text-center">
    <h1 className="text-xl font-bold">Page not found</h1>
    <Link className="mt-3 inline-block text-harbor underline" to="/login">Go to owner login</Link>
  </div>
)

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/r/:slug/t/:tableQr" element={<CustomerMenu />} />
      <Route element={<ProtectedRoute roles={['RESTAURANT_OWNER', 'RESTAURANT_MANAGER']} />}>
        <Route path="/owner" element={<OwnerLayout />}>
          <Route index element={<Overview />} />
          <Route path="menu" element={<MenuManagement />} />
          <Route path="tables" element={<Tables />} />
        </Route>
      </Route>
      <Route path="/" element={<Login />} />
      <Route path="*" element={<NotFound />} />
    </Routes>
  )
}
