import './AdminLayout.css'

function AdminLayout({ activeMenu, onNavigate, children }) {
  return (
    <div className="owen-admin-shell">
      <aside className="owen-admin-sidebar">
        <div className="owen-admin-brand">
          <span className="owen-admin-brand-logo">TORANO</span>
          <span className="owen-admin-brand-tag">ADMIN PORTAL</span>
        </div>

        <div className="owen-admin-section-label">QUẢN LÝ CỬA HÀNG</div>
        <nav className="owen-admin-nav" aria-label="Menu quản trị">
          <button
            type="button"
            className={`owen-admin-nav-btn ${activeMenu === 'admin-san-pham' ? 'active' : ''}`}
            onClick={() => onNavigate('admin-san-pham')}
          >
            <span>Sản phẩm &amp; Biến thể</span>
            <span className="owen-admin-nav-dot" />
          </button>
          <button
            type="button"
            className={`owen-admin-nav-btn ${activeMenu === 'admin-don-hang' ? 'active' : ''}`}
            onClick={() => onNavigate('admin-don-hang')}
          >
            <span>Quản lý đơn hàng</span>
            <span className="owen-admin-nav-dot" />
          </button>
        </nav>

        <div className="owen-admin-sidebar-footer">
          <button
            type="button"
            className="owen-admin-back-store"
            onClick={() => onNavigate('storefront')}
            style={{ marginBottom: '8px' }}
          >
            ← Về Cửa Hàng
          </button>
          <button
            type="button"
            className="owen-admin-back-store"
            onClick={() => onNavigate('auth')}
          >
            ← Trang đăng nhập / Tài khoản
          </button>
        </div>
      </aside>

      <div className="owen-admin-workspace">
        <header className="owen-admin-topbar">
          <div className="owen-admin-breadcrumb">
            <span className="owen-admin-bc-muted">HỆ THỐNG QUẢN TRỊ</span>
            <span className="owen-admin-bc-sep">/</span>
            <span className="owen-admin-bc-current">{activeMenu === 'admin-don-hang' ? 'QUẢN LÝ ĐƠN HÀNG' : 'QUẢN LÝ SẢN PHẨM & BIẾN THỂ'}</span>
          </div>

          <div className="owen-admin-topbar-right">
            <button
              type="button"
              className="owen-admin-view-store-btn"
              onClick={() => onNavigate('storefront')}
            >
              Trang đăng nhập / Đăng ký
            </button>
          </div>
        </header>

        <main className="owen-admin-content">{children}</main>
      </div>
    </div>
  )
}

export default AdminLayout
