import { useForm } from 'react-hook-form'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { toast } from 'react-toastify'
import AuthShell from '../components/AuthShell.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { errorMessage } from '../services/api.js'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm()

  const onSubmit = async (values) => {
    try {
      await login(values)
      navigate(location.state?.from?.pathname || '/owner', { replace: true })
    } catch (e) { toast.error(errorMessage(e)) }
  }

  return (
    <AuthShell title="Log in" subtitle="Manage your menu, tables and orders.">
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
        <div>
          <label className="label" htmlFor="email">Email</label>
          <input id="email" type="email" autoComplete="email" className="field"
            {...register('email', { required: 'Enter your email' })} />
          {errors.email && <p className="err" role="alert">{errors.email.message}</p>}
        </div>
        <div>
          <label className="label" htmlFor="password">Password</label>
          <input id="password" type="password" autoComplete="current-password" className="field"
            {...register('password', { required: 'Enter your password' })} />
          {errors.password && <p className="err" role="alert">{errors.password.message}</p>}
        </div>
        <button className="btn-primary w-full" disabled={isSubmitting}>{isSubmitting ? 'Logging in…' : 'Log in'}</button>
      </form>
      <p className="mt-4 text-sm">New restaurant? <Link className="text-harbor underline" to="/register">Create an account</Link></p>
    </AuthShell>
  )
}
