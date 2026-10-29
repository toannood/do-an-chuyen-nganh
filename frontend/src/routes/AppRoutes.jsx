import { useEffect, useState } from 'react'
import StorefrontLayout from '../layouts/StorefrontLayout'
import AdminLayout from '../layouts/AdminLayout'
import AuthPage from '../features/auth/AuthPage'
import SanPhamPage from '../features/sanpham/SanPhamPage'

const resolveViewFromHash = () => {
  const hash = window.location.hash.replace('#', '')
  if (hash === '/admin/san-pham' || hash === 'admin-san-pham') {
    return 'admin-san-pham'
  }
  return 'auth'
}

function AppRoutes() {
  const [currentView, setCurrentView] = useState(resolveViewFromHash)
  const [currentUser, setCurrentUser] = useState(null)

  useEffect(() => {
    const onHashChange = () => {
      setCurrentView(resolveViewFromHash())
    }
    window.addEventListener('hashchange', onHashChange)
    return () => window.removeEventListener('hashchange', onHashChange)
  }, [])

  const handleNavigate = (targetView) => {
    setCurrentView(targetView)
    if (targetView === 'admin-san-pham') {
      window.location.hash = '/admin/san-pham'
    } else {
      window.location.hash = '/dang-nhap'
    }
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  if (currentView === 'admin-san-pham') {
    return (
      <AdminLayout activeMenu="admin-san-pham" onNavigate={handleNavigate}>
        <SanPhamPage />
      </AdminLayout>
    )
  }

  return (
    <StorefrontLayout
      currentView={currentView}
      onNavigate={handleNavigate}
      currentUser={currentUser}
    >
      <AuthPage
        currentUser={currentUser}
        onAuthSuccess={(userData) => setCurrentUser(userData)}
        onLogout={() => setCurrentUser(null)}
        onNavigate={handleNavigate}
      />
    </StorefrontLayout>
  )
}

export default AppRoutes
