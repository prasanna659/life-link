import { useEffect, useState } from 'react'
import { useSearchParams, Link } from 'react-router-dom'
import api from '../api/axios'

export default function Verify() {
  const [params] = useSearchParams()
  const [status, setStatus] = useState('verifying')

  useEffect(() => {
    const token = params.get('token')
    if (!token) { setStatus('error'); return }
    api.get(`/auth/verify?token=${token}`)
      .then(() => setStatus('success'))
      .catch(() => setStatus('error'))
  }, [params])

  return (
    <div className="max-w-md mx-auto card text-center">
      {status === 'verifying' && <p>Verifying your email...</p>}
      {status === 'success' && (
        <>
          <h2 className="text-xl font-bold text-green-600">Email Verified!</h2>
          <Link to="/login" className="btn-primary mt-4 inline-block">Login Now</Link>
        </>
      )}
      {status === 'error' && (
        <>
          <h2 className="text-xl font-bold text-red-600">Verification Failed</h2>
          <p className="text-gray-500 mt-2">Link may be expired or invalid.</p>
        </>
      )}
    </div>
  )
}
