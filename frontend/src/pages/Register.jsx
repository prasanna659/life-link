import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const BLOOD_GROUPS = ['A_POS','A_NEG','B_POS','B_NEG','AB_POS','AB_NEG','O_POS','O_NEG']

export default function Register() {
  const { register: doRegister } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [success, setSuccess] = useState(false)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm()

  const onSubmit = async (data) => {
    setError('')
    try {
      await doRegister({
        name: data.name.trim(),
        email: data.email.trim(),
        password: data.password,
        phone: data.phone.trim(),
        city: data.city.trim(),
        age: parseInt(data.age),
        bloodGroup: data.bloodGroup,
        role: data.role,
      })
      setSuccess(true)
      setTimeout(() => navigate('/login'), 2000)
    } catch (err) {
      const msg = err.response?.data
      setError(typeof msg === 'object' ? Object.values(msg).join(', ') : msg?.error || 'Registration failed')
    }
  }

  if (success) return (
    <div className="max-w-md mx-auto card text-center">
      <h2 className="text-xl font-bold text-green-600">Registration Successful!</h2>
      <p className="mt-2 text-gray-500">Redirecting to login...</p>
    </div>
  )

  return (
    <div className="max-w-lg mx-auto card">
      <h1 className="text-2xl font-bold mb-6 text-center">Join LifeLink</h1>
      {error && <div className="bg-red-100 text-red-700 p-3 rounded mb-4 text-sm">{error}</div>}
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <div>
          <label className="block text-sm font-medium mb-1">Full Name</label>
          <input className="input-field" {...register('name', { required: 'Required', minLength: { value: 3, message: 'Min 3 chars' } })} />
          {errors.name && <p className="text-red-500 text-xs mt-1">{errors.name.message}</p>}
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Email</label>
          <input className="input-field" type="email" {...register('email', { required: 'Required' })} />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Password</label>
          <input className="input-field" type="password" {...register('password', {
            required: 'Required',
            pattern: { value: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&]).{8,}$/, message: 'Must include upper, lower, number, special char' }
          })} />
          {errors.password && <p className="text-red-500 text-xs mt-1">{errors.password.message}</p>}
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium mb-1">Phone</label>
            <input className="input-field" {...register('phone', { required: 'Required', pattern: { value: /^[6-9]\d{9}$/, message: '10-digit Indian mobile' } })} />
            {errors.phone && <p className="text-red-500 text-xs mt-1">{errors.phone.message}</p>}
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Age</label>
            <input className="input-field" type="number" {...register('age', { required: 'Required', min: 18, max: 65 })} />
          </div>
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium mb-1">City</label>
            <input className="input-field" {...register('city', { required: 'Required' })} />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Blood Group</label>
            <select className="input-field" {...register('bloodGroup', { required: 'Required' })}>
              <option value="">Select</option>
              {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{bg.replace('_',' ')}</option>)}
            </select>
          </div>
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">I am a</label>
          <select className="input-field" {...register('role', { required: 'Required' })}>
            <option value="">Select role</option>
            <option value="DONOR">Blood Donor</option>
            <option value="RECIPIENT">Recipient (Need Blood)</option>
          </select>
        </div>
        <button type="submit" className="btn-primary w-full" disabled={isSubmitting}>Register</button>
      </form>
      <p className="text-center text-sm mt-4 text-gray-500">Have an account? <Link to="/login" className="text-primary hover:underline">Login</Link></p>
    </div>
  )
}
