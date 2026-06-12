import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Home() {
  const { isAuthenticated, user } = useAuth()
  const dash = user?.role === 'ADMIN' ? '/admin' : user?.role === 'DONOR' ? '/donor' : '/recipient'

  return (
    <div className="text-center space-y-8">
      <div className="py-12">
        <h1 className="text-5xl font-bold text-primary mb-4">LifeLink</h1>
        <p className="text-xl text-gray-600 dark:text-gray-300 max-w-2xl mx-auto">
          Connecting blood donors with recipients and hospitals across India — with military-grade encryption protecting your medical data.
        </p>
      </div>
      <div className="grid md:grid-cols-3 gap-6">
        {[
          { icon: '🔒', title: 'AES-256 Encryption', desc: 'Phone, age, and medical notes encrypted at rest' },
          { icon: '🩸', title: 'Smart Matching', desc: 'Find donors by blood group and city instantly' },
          { icon: '📊', title: 'Hospital Inventory', desc: 'Real-time blood stock tracking per hospital' },
        ].map((f) => (
          <div key={f.title} className="card text-center">
            <div className="text-4xl mb-3">{f.icon}</div>
            <h3 className="font-semibold text-lg mb-2">{f.title}</h3>
            <p className="text-gray-500 dark:text-gray-400 text-sm">{f.desc}</p>
          </div>
        ))}
      </div>
      <div className="flex gap-4 justify-center">
        <Link to="/search" className="btn-primary">Search Donors</Link>
        {isAuthenticated ? (
          <Link to={dash} className="btn-secondary">Go to Dashboard</Link>
        ) : (
          <Link to="/register" className="btn-secondary">Become a Donor</Link>
        )}
      </div>
    </div>
  )
}
