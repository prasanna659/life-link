import { useState } from 'react'
import api from '../api/axios'

const BLOOD_GROUPS = ['A_POS','A_NEG','B_POS','B_NEG','AB_POS','AB_NEG','O_POS','O_NEG']

export default function Search() {
  const [bloodGroup, setBloodGroup] = useState('')
  const [city, setCity] = useState('')
  const [donors, setDonors] = useState([])
  const [loading, setLoading] = useState(false)

  const search = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      const params = {}
      if (bloodGroup) params.bloodGroup = bloodGroup
      if (city) params.city = city
      const { data } = await api.get('/donors', { params })
      setDonors(data.content || [])
    } catch {
      setDonors([])
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Search Blood Donors</h1>
      <form onSubmit={search} className="card mb-6 flex flex-wrap gap-4 items-end">
        <div>
          <label className="block text-sm font-medium mb-1">Blood Group</label>
          <select className="input-field" value={bloodGroup} onChange={(e) => setBloodGroup(e.target.value)}>
            <option value="">All</option>
            {BLOOD_GROUPS.map((bg) => <option key={bg} value={bg}>{bg.replace('_',' ')}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">City</label>
          <input className="input-field" value={city} onChange={(e) => setCity(e.target.value)} placeholder="Mumbai" />
        </div>
        <button type="submit" className="btn-primary" disabled={loading}>{loading ? 'Searching...' : 'Search'}</button>
      </form>
      <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
        {donors.map((d) => (
          <div key={d.id} className="card">
            <h3 className="font-semibold">{d.name}</h3>
            <p className="text-sm text-gray-500">{d.bloodGroup?.replace('_',' ')} · {d.city}</p>
            <p className="text-sm mt-2">
              <span className={`inline-block px-2 py-0.5 rounded text-xs ${d.available ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-600'}`}>
                {d.available ? 'Available' : 'Unavailable'}
              </span>
            </p>
            {d.badges?.length > 0 && (
              <div className="flex gap-1 mt-2 flex-wrap">
                {d.badges.map((b) => <span key={b} className="text-xs bg-yellow-100 text-yellow-800 px-2 py-0.5 rounded">{b}</span>)}
              </div>
            )}
          </div>
        ))}
        {!loading && donors.length === 0 && <p className="text-gray-500 col-span-full text-center">No donors found. Try different filters.</p>}
      </div>
    </div>
  )
}
