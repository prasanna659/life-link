import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../../api/axios'

export default function RecipientDashboard() {
  const [stats, setStats] = useState({ total: 0, fulfilled: 0, pending: 0 })

  useEffect(() => {
    api.get('/requests', { params: { size: 100 } }).then((res) => {
      const reqs = res.data.content || []
      setStats({
        total: reqs.length,
        fulfilled: reqs.filter((r) => r.status === 'FULFILLED').length,
        pending: reqs.filter((r) => r.status === 'OPEN').length,
      })
    })
  }, [])

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Recipient Dashboard</h1>
      <div className="grid md:grid-cols-3 gap-4 mb-8">
        <div className="card text-center"><p className="text-3xl font-bold text-primary">{stats.total}</p><p className="text-sm text-gray-500">Total Requests</p></div>
        <div className="card text-center"><p className="text-3xl font-bold text-green-600">{stats.fulfilled}</p><p className="text-sm text-gray-500">Fulfilled</p></div>
        <div className="card text-center"><p className="text-3xl font-bold text-yellow-600">{stats.pending}</p><p className="text-sm text-gray-500">Pending</p></div>
      </div>
      <div className="flex gap-4">
        <Link to="/recipient/post" className="btn-primary">Post Blood Request</Link>
        <Link to="/recipient/requests" className="btn-secondary">My Requests</Link>
      </div>
    </div>
  )
}
