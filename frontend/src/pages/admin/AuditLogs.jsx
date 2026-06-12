import { useEffect, useState } from 'react'
import api from '../../api/axios'

export default function AuditLogs() {
  const [logs, setLogs] = useState([])

  useEffect(() => {
    api.get('/admin/audit-logs').then((res) => setLogs(res.data.content || []))
  }, [])

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Audit Logs</h1>
      <p className="text-sm text-gray-500 mb-4">Read-only audit trail of all sensitive actions.</p>
      <div className="overflow-x-auto">
        <table className="w-full card text-sm">
          <thead>
            <tr className="border-b">
              <th className="text-left p-3">Time</th>
              <th className="text-left p-3">Action</th>
              <th className="text-left p-3">By User</th>
              <th className="text-left p-3">Record</th>
              <th className="text-left p-3">Table</th>
              <th className="text-left p-3">IP</th>
            </tr>
          </thead>
          <tbody>
            {logs.map((l) => (
              <tr key={l.id} className="border-b">
                <td className="p-3">{new Date(l.createdAt).toLocaleString()}</td>
                <td className="p-3 font-medium">{l.actionType}</td>
                <td className="p-3">{l.performedBy}</td>
                <td className="p-3">{l.affectedRecordId}</td>
                <td className="p-3">{l.affectedTable}</td>
                <td className="p-3">{l.ipAddress}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
