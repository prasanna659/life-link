import { useEffect, useState } from 'react'
import api from '../../api/axios'

export default function ManageDonors() {
  const [donors, setDonors] = useState([])

  useEffect(() => {
    api.get('/admin/donors').then((res) => setDonors(res.data.content || []))
  }, [])

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Manage Donors</h1>
      <p className="text-sm text-gray-500 mb-4">Phone numbers are masked. Medical notes are hidden per encryption policy.</p>
      <div className="overflow-x-auto">
        <table className="w-full card">
          <thead>
            <tr className="border-b dark:border-gray-700">
              <th className="text-left p-3">Name</th>
              <th className="text-left p-3">Blood Group</th>
              <th className="text-left p-3">City</th>
              <th className="text-left p-3">Phone</th>
              <th className="text-left p-3">Available</th>
              <th className="text-left p-3">Donations</th>
            </tr>
          </thead>
          <tbody>
            {donors.map((d) => (
              <tr key={d.id} className="border-b dark:border-gray-700">
                <td className="p-3">{d.name}</td>
                <td className="p-3">{d.bloodGroup?.replace('_',' ')}</td>
                <td className="p-3">{d.city}</td>
                <td className="p-3">{d.phone}</td>
                <td className="p-3">{d.available ? '✅' : '❌'}</td>
                <td className="p-3">{d.totalDonations}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
