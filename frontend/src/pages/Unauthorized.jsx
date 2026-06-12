import { Link } from 'react-router-dom'

export default function Unauthorized() {
  return (
    <div className="text-center py-20">
      <h1 className="text-4xl font-bold text-red-600">403 — Unauthorized</h1>
      <p className="text-gray-500 mt-4">You don't have permission to access this page.</p>
      <Link to="/" className="btn-primary mt-6 inline-block">Go Home</Link>
    </div>
  )
}
