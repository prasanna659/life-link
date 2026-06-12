import { Routes, Route } from 'react-router-dom'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import Home from './pages/Home'
import Search from './pages/Search'
import Login from './pages/Login'
import Register from './pages/Register'
import Verify from './pages/Verify'
import DonorDashboard from './pages/donor/Dashboard'
import DonorProfile from './pages/donor/Profile'
import BrowseRequests from './pages/donor/BrowseRequests'
import DonationHistory from './pages/donor/DonationHistory'
import RecipientDashboard from './pages/recipient/Dashboard'
import PostRequest from './pages/recipient/PostRequest'
import MyRequests from './pages/recipient/MyRequests'
import AdminDashboard from './pages/admin/Dashboard'
import ManageDonors from './pages/admin/ManageDonors'
import ManageRequests from './pages/admin/ManageRequests'
import ManageInventory from './pages/admin/ManageInventory'
import AuditLogs from './pages/admin/AuditLogs'
import Notifications from './pages/Notifications'
import Settings from './pages/Settings'
import NotFound from './pages/NotFound'
import Unauthorized from './pages/Unauthorized'

export default function App() {
  return (
    <Layout>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/search" element={<Search />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/verify" element={<Verify />} />
        <Route path="/unauthorized" element={<Unauthorized />} />

        <Route path="/donor" element={<ProtectedRoute roles={['DONOR']}><DonorDashboard /></ProtectedRoute>} />
        <Route path="/donor/profile" element={<ProtectedRoute roles={['DONOR']}><DonorProfile /></ProtectedRoute>} />
        <Route path="/donor/requests" element={<ProtectedRoute roles={['DONOR']}><BrowseRequests /></ProtectedRoute>} />
        <Route path="/donor/history" element={<ProtectedRoute roles={['DONOR']}><DonationHistory /></ProtectedRoute>} />

        <Route path="/recipient" element={<ProtectedRoute roles={['RECIPIENT']}><RecipientDashboard /></ProtectedRoute>} />
        <Route path="/recipient/post" element={<ProtectedRoute roles={['RECIPIENT']}><PostRequest /></ProtectedRoute>} />
        <Route path="/recipient/requests" element={<ProtectedRoute roles={['RECIPIENT']}><MyRequests /></ProtectedRoute>} />

        <Route path="/admin" element={<ProtectedRoute roles={['ADMIN']}><AdminDashboard /></ProtectedRoute>} />
        <Route path="/admin/donors" element={<ProtectedRoute roles={['ADMIN']}><ManageDonors /></ProtectedRoute>} />
        <Route path="/admin/requests" element={<ProtectedRoute roles={['ADMIN']}><ManageRequests /></ProtectedRoute>} />
        <Route path="/admin/inventory" element={<ProtectedRoute roles={['ADMIN']}><ManageInventory /></ProtectedRoute>} />
        <Route path="/admin/audit" element={<ProtectedRoute roles={['ADMIN']}><AuditLogs /></ProtectedRoute>} />

        <Route path="/notifications" element={<ProtectedRoute><Notifications /></ProtectedRoute>} />
        <Route path="/settings" element={<ProtectedRoute><Settings /></ProtectedRoute>} />
        <Route path="*" element={<NotFound />} />
      </Routes>
    </Layout>
  )
}
