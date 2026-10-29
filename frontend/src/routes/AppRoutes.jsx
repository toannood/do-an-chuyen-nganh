import { useEffect, useState } from 'react'
import ClientLayout from '../layouts/ClientLayout'
import HomePage from '../features/home/HomePage'
import AuthPage from '../features/auth/AuthPage'

function AppRoutes() {
  const [pathname, setPathname] = useState(window.location.pathname)

  useEffect(() => {
    const syncPath = () => setPathname(window.location.pathname)
    window.addEventListener('popstate', syncPath)
    return () => window.removeEventListener('popstate', syncPath)
  }, [])

  const isAuthPage = pathname === '/dang-nhap' || pathname === '/dang-ky'
  return <ClientLayout>{isAuthPage ? <AuthPage initialMode={pathname === '/dang-ky' ? 'dang-ky' : 'dang-nhap'} /> : <HomePage />}</ClientLayout>
}

export default AppRoutes
