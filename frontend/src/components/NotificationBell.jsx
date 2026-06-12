import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'

export default function NotificationBell() {
  const { user } = useAuth()
  const [count, setCount] = useState(0)

  useEffect(() => {
    if (!user) return
    api.get(`/notifications/${user.id}/unread-count`)
      .then((res) => setCount(res.data.count))
      .catch(() => {})
  }, [user])

  if (!user) return null

  return (
    <Link to="/notifications" className="relative">
      🔔
      {count > 0 && (
        <span className="absolute -top-2 -right-2 bg-yellow-400 text-black text-xs rounded-full w-5 h-5 flex items-center justify-center font-bold">
          {count > 9 ? '9+' : count}
        </span>
      )}
    </Link>
  )
}
