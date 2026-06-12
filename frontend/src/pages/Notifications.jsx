import { useEffect, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'

export default function Notifications() {
  const { user } = useAuth()
  const [notifications, setNotifications] = useState([])

  useEffect(() => {
    if (!user) return
    api.get(`/notifications/${user.id}`).then((res) => setNotifications(res.data.content || []))
  }, [user])

  const markRead = async (id) => {
    await api.put(`/notifications/${id}/read`)
    setNotifications((prev) => prev.map((n) => n.id === id ? { ...n, read: true } : n))
  }

  const markAllRead = async () => {
    await api.put(`/notifications/read-all/${user.id}`)
    setNotifications((prev) => prev.map((n) => ({ ...n, read: true })))
  }

  return (
    <div>
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold">Notifications</h1>
        <button onClick={markAllRead} className="btn-secondary text-sm">Mark all read</button>
      </div>
      <div className="space-y-3">
        {notifications.map((n) => (
          <div key={n.id} className={`card flex justify-between items-center ${!n.read ? 'border-l-4 border-l-primary' : ''}`}>
            <div>
              <p className="text-sm">{n.message}</p>
              <p className="text-xs text-gray-400 mt-1">{new Date(n.createdAt).toLocaleString()}</p>
            </div>
            {!n.read && <button onClick={() => markRead(n.id)} className="text-xs text-primary hover:underline">Mark read</button>}
          </div>
        ))}
        {notifications.length === 0 && <p className="text-gray-500 text-center">No notifications</p>}
      </div>
    </div>
  )
}
