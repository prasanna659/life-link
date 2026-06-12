import { useEffect, useState } from 'react'
import { useAuth } from '../../context/AuthContext'
import api from '../../api/axios'

export default function DonationHistory() {
  const { user } = useAuth()
  const [donations, setDonations] = useState([])
  const [donorId, setDonorId] = useState(null)

  useEffect(() => {
    api.get('/donors', { params: { size: 100 } }).then((res) => {
      const match = (res.data.content || []).find((d) => d.userId === user.id)
      if (match) {
        setDonorId(match.id)
        api.get(`/donations/donor/${match.id}`).then((r) => setDonations(r.data.content || []))
      }
    })
  }, [user])

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Donation History</h1>
      <div className="space-y-3">
        {donations.map((d) => (
          <div key={d.id} className="card flex justify-between">
            <div>
              <p className="font-medium">{d.units} unit(s) donated</p>
              <p className="text-sm text-gray-500">{new Date(d.donatedAt).toLocaleDateString()}</p>
            </div>
            {donorId && <a href={`/api/donations/${d.id}/certificate`} className="text-primary text-sm hover:underline">Certificate</a>}
          </div>
        ))}
        {donations.length === 0 && <p className="text-gray-500">No donations recorded yet</p>}
      </div>
    </div>
  )
}
