import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useTheme } from '../context/ThemeContext'
import NotificationBell from './NotificationBell'

export default function Layout({ children }) {
  const { user, logout, isAuthenticated } = useAuth()
  const { dark, toggle } = useTheme()
  const navigate = useNavigate()

  const handleLogout = async () => {
    await logout()
    navigate('/login')
  }

  const dashboardPath = user?.role === 'ADMIN' ? '/admin' : user?.role === 'DONOR' ? '/donor' : '/recipient'

  return (
    <div className="min-h-screen flex flex-col">
      <nav className="bg-primary text-white shadow-lg">
        <div className="max-w-7xl mx-auto px-4 py-3 flex items-center justify-between">
          <Link to="/" className="text-xl font-bold flex items-center gap-2">
            <span className="text-2xl">🩸</span> LifeLink
          </Link>
          <div className="flex items-center gap-4">
            <Link to="/search" className="hover:underline text-sm">Search Donors</Link>
            {isAuthenticated ? (
              <>
                <Link to={dashboardPath} className="hover:underline text-sm">Dashboard</Link>
                <Link to="/notifications" className="hover:underline text-sm">Notifications</Link>
                <Link to="/settings" className="hover:underline text-sm">Settings</Link>
                <NotificationBell />
                <span className="text-sm opacity-80">{user.name}</span>
                <button onClick={handleLogout} className="text-sm bg-white/20 px-3 py-1 rounded hover:bg-white/30">Logout</button>
              </>
            ) : (
              <>
                <Link to="/login" className="hover:underline text-sm">Login</Link>
                <Link to="/register" className="bg-white text-primary px-3 py-1 rounded font-medium text-sm hover:bg-gray-100">Register</Link>
              </>
            )}
            <button onClick={toggle} className="text-lg" aria-label="Toggle dark mode">{dark ? '☀️' : '🌙'}</button>
          </div>
        </div>
      </nav>
      <main className="flex-1 max-w-7xl mx-auto w-full px-4 py-8">{children}</main>
      <footer className="bg-gray-800 text-gray-400 text-center py-4 text-sm">
        © 2026 LifeLink — Encrypted blood donation platform for India
      </footer>
    </div>
  )
}
