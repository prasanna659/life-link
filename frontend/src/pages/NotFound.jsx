import { Link } from 'react-router-dom'

export default function NotFound() {
  return (
    <div className="text-center py-20">
      <h1 className="text-6xl font-bold text-primary">404</h1>
      <p className="text-xl mt-4 text-gray-500">Page not found</p>
      <Link to="/" className="btn-primary mt-6 inline-block">Go Home</Link>
    </div>
  )
}
