import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { useNavigate } from 'react-router-dom'
import api from '../../api/axios'

const BLOOD_GROUPS = ['A_POS','A_NEG','B_POS','B_NEG','AB_POS','AB_NEG','O_POS','O_NEG']

export default function PostRequest() {
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const { register, handleSubmit, formState: { isSubmitting } } = useForm()

  const onSubmit = async (data) => {
    setError('')
    try {
      await api.post('/requests', { ...data, units: parseInt(data.units) })
      navigate('/recipient/requests')
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to post request')
    }
  }

  return (
    <div className="max-w-lg">
      <h1 className="text-2xl font-bold mb-6">Post Blood Request</h1>
      {error && <div className="bg-red-100 text-red-700 p-3 rounded mb-4 text-sm">{error}</div>}
      <form onSubmit={handleSubmit(onSubmit)} className="card space-y-4">
        <div>
          <label className="block text-sm font-medium mb-1">Blood Group</label>
          <select className="input-field" {...register('bloodGroup', { required: true })}>
            {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{bg.replace('_',' ')}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Units Needed (1-10)</label>
          <input className="input-field" type="number" min="1" max="10" {...register('units', { required: true })} />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Hospital</label>
          <input className="input-field" {...register('hospital', { required: true })} />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">City</label>
          <input className="input-field" {...register('city', { required: true })} />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Urgency</label>
          <select className="input-field" {...register('urgency', { required: true })}>
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
            <option value="CRITICAL">Critical</option>
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Deadline</label>
          <input className="input-field" type="date" {...register('deadline', { required: true })} />
        </div>
        <button type="submit" className="btn-primary w-full" disabled={isSubmitting}>Post Request</button>
      </form>
    </div>
  )
}
