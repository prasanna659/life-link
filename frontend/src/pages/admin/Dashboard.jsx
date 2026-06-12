import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts'
import api from '../../api/axios'

export default function AdminDashboard() {
  const [stats, setStats] = useState(null)

  useEffect(() => {
    api.get('/admin/dashboard').then((res) => setStats(res.data))
  }, [])

  if (!stats) return <p>Loading...</p>

  const chartData = Object.entries(stats.inventoryByBloodGroup || {}).map(([group, units]) => ({
    group: group.replace('_', ' '), units
  }))

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Admin Dashboard</h1>
      <div className="grid md:grid-cols-4 gap-4 mb-8">
        <div className="card text-center"><p className="text-3xl font-bold text-primary">{stats.totalDonors}</p><p className="text-sm text-gray-500">Total Donors</p></div>
        <div className="card text-center"><p className="text-3xl font-bold">{stats.totalRequests}</p><p className="text-sm text-gray-500">Total Requests</p></div>
        <div className="card text-center"><p className="text-3xl font-bold text-green-600">{stats.fulfilledRequests}</p><p className="text-sm text-gray-500">Fulfilled</p></div>
        <div className="card text-center"><p className="text-3xl font-bold text-yellow-600">{stats.pendingRequests}</p><p className="text-sm text-gray-500">Pending</p></div>
      </div>
      <div className="card mb-8">
        <h2 className="font-semibold mb-4">Inventory by Blood Group</h2>
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={chartData}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="group" />
            <YAxis />
            <Tooltip />
            <Bar dataKey="units" fill="#dc2626" />
          </BarChart>
        </ResponsiveContainer>
      </div>
      <div className="flex gap-4 flex-wrap">
        <Link to="/admin/donors" className="btn-primary">Manage Donors</Link>
        <Link to="/admin/requests" className="btn-secondary">Manage Requests</Link>
        <Link to="/admin/inventory" className="btn-secondary">Manage Inventory</Link>
        <Link to="/admin/audit" className="btn-secondary">Audit Logs</Link>
      </div>
    </div>
  )
}
