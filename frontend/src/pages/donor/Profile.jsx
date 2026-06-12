import { useEffect, useState } from 'react'
import { useAuth } from '../../context/AuthContext'
import api from '../../api/axios'

export default function DonorProfile() {
  const { user } = useAuth()
  const [donor, setDonor] = useState(null)
  const [notes, setNotes] = useState('')
  const [saved, setSaved] = useState(false)

  useEffect(() => {
    api.get('/donors', { params: { size: 100 } }).then((res) => {
      const match = (res.data.content || []).find((d) => d.userId === user.id)
      if (match) {
        api.get(`/donors/${match.id}`).then((r) => {
          setDonor(r.data)
          setNotes(r.data.medicalNotes || '')
        })
      }
    })
  }, [user])

  const save = async () => {
    await api.put(`/donors/${donor.id}`, { medicalNotes: notes })
    setSaved(true)
    setTimeout(() => setSaved(false), 3000)
  }

  const toggleAvailability = async () => {
    const { data } = await api.put(`/donors/${donor.id}/availability`, { available: !donor.available })
    setDonor(data)
  }

  if (!donor) return <p>Loading...</p>

  return (
    <div className="max-w-lg">
      <h1 className="text-2xl font-bold mb-6">My Donor Profile</h1>
      {saved && <div className="bg-green-100 text-green-700 p-3 rounded mb-4 text-sm">Saved!</div>}
      <div className="card space-y-4">
        <p><strong>Name:</strong> {donor.name}</p>
        <p><strong>Blood Group:</strong> {donor.bloodGroup?.replace('_',' ')}</p>
        <p><strong>City:</strong> {donor.city}</p>
        <p><strong>Phone:</strong> {donor.phone}</p>
        <p><strong>Age:</strong> {donor.age}</p>
        <div>
          <label className="block text-sm font-medium mb-1">Medical Notes (encrypted, only visible to you)</label>
          <textarea className="input-field h-24" value={notes} onChange={(e) => setNotes(e.target.value)} />
        </div>
        <button onClick={save} className="btn-primary">Save Medical Notes</button>
        <button onClick={toggleAvailability} className="btn-secondary w-full">
          {donor.available ? 'Set Unavailable' : 'Set Available'}
        </button>
      </div>
    </div>
  )
}
