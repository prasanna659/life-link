import { useEffect, useState } from 'react'
import api from '../../api/axios'

export default function BrowseRequests() {
  const [requests, setRequests] = useState([])

  useEffect(() => {
    api.get('/requests').then((res) => setRequests(res.data.content || []))
  }, [])

  const respond = async (id) => {
    try {
      await api.put(`/requests/${id}/respond`)
      alert('Response submitted! Recipient will be notified.')
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to respond')
    }
  }

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Open Blood Requests</h1>
      <div className="space-y-4">
        {requests.map((r) => (
          <div key={r.id} className="card flex justify-between items-center">
            <div>
              <h3 className="font-semibold">{r.bloodGroup?.replace('_',' ')} — {r.units} unit(s)</h3>
              <p className="text-sm text-gray-500">{r.hospital} · {r.city}</p>
              <p className="text-sm">Urgency: <span className="font-medium">{r.urgency}</span> · Deadline: {r.deadline}</p>
            </div>
            {r.status === 'OPEN' && (
              <button onClick={() => respond(r.id)} className="btn-primary text-sm">Respond</button>
            )}
          </div>
        ))}
        {requests.length === 0 && <p className="text-gray-500">No open requests</p>}
      </div>
    </div>
  )
}
