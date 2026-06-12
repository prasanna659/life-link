import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'

export default function Settings() {
  const { user } = useAuth()
  const [profile, setProfile] = useState(null)
  const [saved, setSaved] = useState(false)
  const { register, handleSubmit, reset, formState: { isSubmitting } } = useForm()

  useEffect(() => {
    if (!user) return
    api.get(`/profile/${user.id}`).then((res) => {
      setProfile(res.data)
      reset(res.data)
    })
  }, [user, reset])

  const onSubmit = async (data) => {
    await api.put(`/profile/${user.id}`, data)
    setSaved(true)
    setTimeout(() => setSaved(false), 3000)
  }

  if (!profile) return <p>Loading...</p>

  return (
    <div className="max-w-lg">
      <h1 className="text-2xl font-bold mb-6">Settings</h1>
      {saved && <div className="bg-green-100 text-green-700 p-3 rounded mb-4 text-sm">Settings saved!</div>}
      <form onSubmit={handleSubmit(onSubmit)} className="card space-y-4">
        <div>
          <label className="block text-sm font-medium mb-1">Name</label>
          <input className="input-field" {...register('name')} />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Phone</label>
          <input className="input-field" {...register('phone')} />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">City</label>
          <input className="input-field" {...register('city')} />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Age</label>
          <input className="input-field" type="number" {...register('age')} />
        </div>
        <label className="flex items-center gap-2">
          <input type="checkbox" {...register('contactVisible')} />
          <span className="text-sm">Allow logged-in users to see my contact number</span>
        </label>
        <button type="submit" className="btn-primary" disabled={isSubmitting}>Save Settings</button>
      </form>
    </div>
  )
}
