import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import api from '../../api/axios'

export default function DonorDashboard() {
  const { user } = useAuth()
  const [donor, setDonor] = useState(null)

  useEffect(() => {
    api.get('/donors', { params: { size: 100 } }).then((res) => {
      const match = (res.data.content || []).find((d) => d.userId === user.id)
      if (match) {
        api.get(`/donors/${match.id}`).then((r) => setDonor(r.data))
      }
    })
  }, [user])

  if (!donor) return <p>Loading dashboard...</p>

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Donor Dashboard</h1>
      <div className="grid md:grid-cols-3 gap-4 mb-8">
        <div className="card text-center">
          <p className="text-3xl font-bold text-primary">{donor.totalDonations}</p>
          <p className="text-sm text-gray-500">Total Donations</p>
        </div>
        <div className="card text-center">
          <p className="text-lg font-semibold">{donor.lastDonation || 'Never'}</p>
          <p className="text-sm text-gray-500">Last Donation</p>
        </div>
        <div className="card text-center">
          <p className={`text-lg font-semibold ${donor.eligible ? 'text-green-600' : 'text-red-600'}`}>
            {donor.eligible ? 'Eligible' : 'Not Eligible'}
          </p>
          <p className="text-sm text-gray-500">Donation Status</p>
        </div>
      </div>
      {donor.badges?.length > 0 && (
        <div className="card mb-6">
          <h2 className="font-semibold mb-2">Badges</h2>
          <div className="flex gap-2 flex-wrap">
            {donor.badges.map((b) => <span key={b} className="bg-yellow-100 text-yellow-800 px-3 py-1 rounded-full text-sm">{b}</span>)}
          </div>
        </div>
      )}
      <div className="flex gap-4 flex-wrap">
        <Link to="/donor/profile" className="btn-primary">My Profile</Link>
        <Link to="/donor/requests" className="btn-secondary">Browse Requests</Link>
        <Link to="/donor/history" className="btn-secondary">Donation History</Link>
      </div>
    </div>
  )
}
