import { useEffect, useState } from 'react'
import api from '../../api/axios'

export default function MyRequests() {
  const [requests, setRequests] = useState([])

  const load = () => api.get('/requests').then((res) => setRequests(res.data.content || []))
  useEffect(() => { load() }, [])

  const cancel = async (id) => {
    await api.delete(`/requests/${id}`)
    load()
  }

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">My Blood Requests</h1>
      <div className="space-y-4">
        {requests.map((r) => (
          <div key={r.id} className="card flex justify-between items-center">
            <div>
              <h3 className="font-semibold">{r.bloodGroup?.replace('_',' ')} — {r.units} unit(s)</h3>
              <p className="text-sm text-gray-500">{r.hospital} · {r.city}</p>
              <span className={`text-xs px-2 py-0.5 rounded mt-1 inline-block ${
                r.status === 'OPEN' ? 'bg-yellow-100 text-yellow-800' :
                r.status === 'FULFILLED' ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-600'
              }`}>{r.status}</span>
            </div>
            {r.status === 'OPEN' && (
              <button onClick={() => cancel(r.id)} className="text-red-600 text-sm hover:underline">Cancel</button>
            )}
          </div>
        ))}
        {requests.length === 0 && <p className="text-gray-500">No requests yet</p>}
      </div>
    </div>
  )
}
