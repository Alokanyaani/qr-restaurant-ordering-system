import { useForm } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { toast } from 'react-toastify'
import AuthShell from '../components/AuthShell.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { errorMessage } from '../services/api.js'

export default function Register() {
  const { register: signUp } = useAuth()
  const navigate = useNavigate()
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm()

  const onSubmit = async (values) => {
    try { await signUp(values); toast.success('Account created'); navigate('/owner', { replace: true }) }
    catch (e) { toast.error(errorMessage(e)) }
  }
  const text = (id, label, rules, props = {}) => (
    <div>
      <label className="label" htmlFor={id}>{label}</label>
      <input id={id} className="field" {...props} {...register(id, rules)} />
      {errors[id] && <p className="err" role="alert">{errors[id].message}</p>}
    </div>
  )
  return (
    <AuthShell title="Create your restaurant account" subtitle="You can add tables and your menu right after.">
      <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
        {text('restaurantName', 'Restaurant name', { required: 'Enter the restaurant name' })}
        {text('fullName', 'Your name', { required: 'Enter your name' }, { autoComplete: 'name' })}
        {text('email', 'Email', { required: 'Enter your email', pattern: { value: /^\S+@\S+\.\S+$/, message: 'Enter a valid email' } }, { type: 'email', autoComplete: 'email' })}
        {text('password', 'Password', {
          required: 'Choose a password',
          pattern: { value: /^(?=.*[A-Za-z])(?=.*\d).{8,72}$/, message: 'Use 8+ characters with at least one letter and one number' },
        }, { type: 'password', autoComplete: 'new-password' })}
        <button className="btn-primary w-full" disabled={isSubmitting}>{isSubmitting ? 'Creating…' : 'Create account'}</button>
      </form>
      <p className="mt-4 text-sm">Already registered? <Link className="text-harbor underline" to="/login">Log in</Link></p>
    </AuthShell>
  )
}
