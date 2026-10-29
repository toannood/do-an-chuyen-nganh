import { useEffect, useState } from 'react'
import { authApi } from './authApi'
import { useAuth } from '../../context/AuthContext'
import './AuthPage.css'

function AuthPage({ onClose, onSuccess, initialMode = 'dang-nhap' }) {
  const { user, isAuthenticated, login, logout } = useAuth()
  const [mode, setMode] = useState(initialMode)
  const [email, setEmail] = useState('')
  const [matKhau, setMatKhau] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [successMsg, setSuccessMsg] = useState('')

  useEffect(() => {
    if (!onClose) return undefined
    const closeOnEscape = (event) => {
      if (event.key === 'Escape') onClose()
    }
    document.addEventListener('keydown', closeOnEscape)
    return () => document.removeEventListener('keydown', closeOnEscape)
  }, [onClose])

  const switchMode = (newMode) => {
    setMode(newMode)
    setError('')
    setSuccessMsg('')
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSuccessMsg('')
    setLoading(true)

    try {
      if (mode === 'dang-ky') {
        await authApi.dangKy({ email, matKhau })
        setSuccessMsg('Đăng ký thành công! Bạn có thể đăng nhập ngay.')
        setMode('dang-nhap')
        setMatKhau('')
      } else {
        const response = await authApi.dangNhap({ email, matKhau })
        const authenticatedUser = response.data
        login(authenticatedUser, authenticatedUser?.token || response.token || null)
        setSuccessMsg(response.message || 'Đăng nhập thành công')
        if (onSuccess) onSuccess(authenticatedUser)
        else {
          window.history.pushState({}, '', '/')
          window.dispatchEvent(new PopStateEvent('popstate'))
        }
      }
    } catch (submitError) {
      setError(submitError.message || 'Không thể kết nối tới máy chủ Backend')
    } finally {
      setLoading(false)
    }
  }

  const handleLogout = () => {
    logout()
    if (onClose) onClose()
    else {
      window.history.pushState({}, '', '/')
      window.dispatchEvent(new PopStateEvent('popstate'))
    }
  }

  return (
    <>
    {!onClose && <div className="container auth-breadcrumb"><a href="/" onClick={(event) => { event.preventDefault(); window.history.pushState({}, '', '/'); window.dispatchEvent(new PopStateEvent('popstate')) }}>Trang chủ</a><span>›</span><span>{mode === 'dang-nhap' ? 'Đăng nhập tài khoản' : 'Đăng ký tài khoản'}</span></div>}
    <div className={`auth-wrapper${onClose ? ' auth-modal' : ''}`} onMouseDown={(event) => { if (event.target === event.currentTarget) onClose?.() }}>
      <div className="auth-card" role={onClose ? 'dialog' : undefined} aria-modal={onClose ? 'true' : undefined} aria-labelledby="auth-title">
        {onClose && <button type="button" className="auth-close" onClick={onClose} aria-label="Đóng">×</button>}
        <h1 className="brand-title" id="auth-title">TORANO SHOP</h1>
        <p className="brand-subtitle">Hệ thống thời trang nam</p>

        {isAuthenticated ? (
          <div>
            <div className="alert alert-success">Đăng nhập thành công!</div>
            <div className="user-info">
              <p><strong>Mã tài khoản:</strong> {user?.maTaiKhoan || '—'}</p>
              <p><strong>Email:</strong> {user?.email}</p>
              <p><strong>Vai trò:</strong> {user?.loaiTaiKhoan}</p>
            </div>
            <button type="button" className="logout-btn" onClick={handleLogout}>Đăng xuất</button>
          </div>
        ) : (
          <>
            <div className="tab-group">
              <button type="button" className={`tab-btn ${mode === 'dang-nhap' ? 'active' : ''}`} onClick={() => switchMode('dang-nhap')}>Đăng nhập</button>
              <button type="button" className={`tab-btn ${mode === 'dang-ky' ? 'active' : ''}`} onClick={() => switchMode('dang-ky')}>Đăng ký</button>
            </div>

            {error && <div className="alert alert-error">{error}</div>}
            {successMsg && <div className="alert alert-success">{successMsg}</div>}

            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label htmlFor="email">Email</label>
                <input id="email" type="email" placeholder="Nhập email của bạn" value={email} onChange={(event) => setEmail(event.target.value)} required />
              </div>
              <div className="form-group">
                <label htmlFor="matKhau">Mật khẩu</label>
                <input id="matKhau" type="password" placeholder="Nhập mật khẩu" value={matKhau} onChange={(event) => setMatKhau(event.target.value)} required />
              </div>
              <button type="submit" className="submit-btn" disabled={loading}>
                {loading ? 'Đang xử lý...' : mode === 'dang-nhap' ? 'Đăng nhập' : 'Đăng ký tài khoản'}
              </button>
            </form>
          </>
        )}
      </div>
    </div>
    </>
  )
}

export default AuthPage
