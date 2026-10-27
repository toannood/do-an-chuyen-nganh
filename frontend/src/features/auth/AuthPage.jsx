import { useState } from 'react'
import { authApi } from './authApi'
import './AuthPage.css'

function AuthPage() {
  const [mode, setMode] = useState('dang-nhap')
  const [email, setEmail] = useState('')
  const [matKhau, setMatKhau] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [successMsg, setSuccessMsg] = useState('')
  const [currentUser, setCurrentUser] = useState(null)

  const switchMode = (newMode) => {
    setMode(newMode)
    setError('')
    setSuccessMsg('')
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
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
        const res = await authApi.dangNhap({ email, matKhau })
        setCurrentUser(res.data)
        setSuccessMsg(res.message || 'Đăng nhập thành công')
      }
    } catch (err) {
      setError(err.message || 'Không thể kết nối tới máy chủ Backend')
    } finally {
      setLoading(false)
    }
  }

  const handleLogout = () => {
    setCurrentUser(null)
    setEmail('')
    setMatKhau('')
    setError('')
    setSuccessMsg('')
  }

  return (
    <div className="auth-wrapper">
      <div className="auth-card">
        <h1 className="brand-title">TORANO SHOP</h1>
        <p className="brand-subtitle">Hệ thống thời trang nam</p>

        {currentUser ? (
          <div>
            <div className="alert alert-success">Đăng nhập thành công!</div>
            <div className="user-info">
              <p>
                <strong>Mã tài khoản:</strong> {currentUser.maTaiKhoan}
              </p>
              <p>
                <strong>Email:</strong> {currentUser.email}
              </p>
              <p>
                <strong>Vai trò:</strong> {currentUser.loaiTaiKhoan}
              </p>
            </div>
            <button type="button" className="logout-btn" onClick={handleLogout}>
              Đăng xuất
            </button>
          </div>
        ) : (
          <>
            <div className="tab-group">
              <button
                type="button"
                className={`tab-btn ${mode === 'dang-nhap' ? 'active' : ''}`}
                onClick={() => switchMode('dang-nhap')}
              >
                Đăng nhập
              </button>
              <button
                type="button"
                className={`tab-btn ${mode === 'dang-ky' ? 'active' : ''}`}
                onClick={() => switchMode('dang-ky')}
              >
                Đăng ký
              </button>
            </div>

            {error && <div className="alert alert-error">{error}</div>}
            {successMsg && <div className="alert alert-success">{successMsg}</div>}

            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label htmlFor="email">Email</label>
                <input
                  id="email"
                  type="email"
                  placeholder="Nhập email của bạn"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="matKhau">Mật khẩu</label>
                <input
                  id="matKhau"
                  type="password"
                  placeholder="Nhập mật khẩu"
                  value={matKhau}
                  onChange={(e) => setMatKhau(e.target.value)}
                  required
                />
              </div>

              <button type="submit" className="submit-btn" disabled={loading}>
                {loading
                  ? 'Đang xử lý...'
                  : mode === 'dang-nhap'
                    ? 'Đăng nhập'
                    : 'Đăng ký tài khoản'}
              </button>
            </form>
          </>
        )}
      </div>
    </div>
  )
}

export default AuthPage
