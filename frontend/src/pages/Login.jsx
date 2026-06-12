import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm()

  const onSubmit = async (data) => {
    setError('')
    try {
      const res = await login(data.email.trim(), data.password)
      const path = res.role === 'ADMIN' ? '/admin' : res.role === 'DONOR' ? '/donor' : '/recipient'
      navigate(path)
    } catch (err) {
      setError(err.response?.data?.error || 'Login failed')
    }
  }

  return (
    <div className="max-w-md mx-auto card">
      <h1 className="text-2xl font-bold mb-6 text-center">Login to LifeLink</h1>
      {error && <div className="bg-red-100 text-red-700 p-3 rounded mb-4 text-sm">{error}</div>}
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <div>
          <label className="block text-sm font-medium mb-1">Email</label>
          <input className="input-field" type="email" {...register('email', { required: 'Email required' })} />
          {errors.email && <p className="text-red-500 text-xs mt-1">{errors.email.message}</p>}
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Password</label>
          <input className="input-field" type="password" {...register('password', { required: 'Password required' })} />
          {errors.password && <p className="text-red-500 text-xs mt-1">{errors.password.message}</p>}
        </div>
        <button type="submit" className="btn-primary w-full" disabled={isSubmitting}>
          {isSubmitting ? 'Logging in...' : 'Login'}
        </button>
      </form>
      <p className="text-center text-sm mt-4 text-gray-500">
        No account? <Link to="/register" className="text-primary hover:underline">Register</Link>
      </p>
      <p className="text-center text-xs mt-2 text-gray-400">Dev admin: admin@lifelink.in / Admin@12345</p>
    </div>
  )
}
