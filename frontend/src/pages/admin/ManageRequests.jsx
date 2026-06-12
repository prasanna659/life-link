import { useEffect, useState } from 'react'
import api from '../../api/axios'

export default function ManageRequests() {
  const [requests, setRequests] = useState([])

  const load = () => api.get('/admin/requests').then((res) => setRequests(res.data.content || []))
  useEffect(() => { load() }, [])

  const updateStatus = async (id, status) => {
    await api.put(`/requests/${id}/status`, { status })
    load()
  }

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Manage Blood Requests</h1>
      <div className="space-y-4">
        {requests.map((r) => (
          <div key={r.id} className="card flex justify-between items-center">
            <div>
              <h3 className="font-semibold">#{r.id} — {r.bloodGroup?.replace('_',' ')} ({r.units} units)</h3>
              <p className="text-sm text-gray-500">{r.hospital} · {r.city} · {r.urgency}</p>
              <span className="text-xs bg-gray-100 px-2 py-0.5 rounded">{r.status}</span>
            </div>
            <div className="flex gap-2">
              {r.status === 'OPEN' && (
                <>
                  <button onClick={() => updateStatus(r.id, 'IN_PROGRESS')} className="btn-secondary text-xs">In Progress</button>
                  <button onClick={() => updateStatus(r.id, 'FULFILLED')} className="btn-primary text-xs">Fulfilled</button>
                </>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
