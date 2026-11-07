import { useEffect, useState } from 'react'
import ClientLink from '../../components/ClientLink'
import { donHangApi } from './donHangApi'
import { useAuth } from '../../context/AuthContext'
import './DonHangPage.css'

function formatStatusLabel(status) {
  const map = {
    CHO_XAC_NHAN: 'Chờ xác nhận',
    CHO_LAY_HANG: 'Chờ lấy hàng',
    DANG_GIAO: 'Đang giao hàng',
    DANG_GIAO_HANG: 'Đang giao hàng',
    HOAN_THANH: 'Hoàn thành',
    DA_GIAO: 'Đã giao hàng',
    DA_HUY: 'Đã hủy',
    HUY: 'Đã hủy',
    DA_TIEP_NHAN: 'Đã tiếp nhận'
  }
  return map[status] || status || 'Đã tiếp nhận'
}

function formatStatusColor(status) {
  if (status === 'HOAN_THANH' || status === 'DA_GIAO') return '#27AE60'
  if (status === 'DA_HUY' || status === 'HUY') return '#DB2C38'
  return '#0066CC'
}

export default function DonHangPage({ onNavigate }) {
  const { user: currentUser, logout, isAdmin } = useAuth()
  const [activeMenu, setActiveMenu] = useState('don-hang')
  const [orders, setOrders] = useState([])
  const [savedAddresses, setSavedAddresses] = useState([])
  const [loading, setLoading] = useState(true)
  const [selectedOrder, setSelectedOrder] = useState(null)
  const [activeTab, setActiveTab] = useState('online')

  useEffect(() => {
    let resolvedUser = currentUser
    if (!resolvedUser) {
      try {
        const stored = localStorage.getItem('torano-auth') || localStorage.getItem('torano_user')
        if (stored) {
          const parsed = JSON.parse(stored)
          resolvedUser = parsed.user || parsed
        }
      } catch {}
    }

    const maTaiKhoan = resolvedUser?.maTaiKhoan || resolvedUser?.id || null
    const email = resolvedUser?.email || null
    const phone = resolvedUser?.soDienThoai || null

    if (maTaiKhoan) {
      donHangApi.getAddressRecommendations(maTaiKhoan)
        .then((res) => {
          if (Array.isArray(res?.data)) {
            setSavedAddresses(res.data)
          }
        })
        .catch(() => {})
    }

    donHangApi.getOrderHistory(maTaiKhoan, email, phone)
      .then((res) => {
        let list = res?.data || []
        try {
          const lastOrderRaw = sessionStorage.getItem('torano_last_order')
          if (lastOrderRaw) {
            const lastOrder = JSON.parse(lastOrderRaw)
            const exists = list.some((o) => (o.maDonHang && o.maDonHang === lastOrder.maDonHang) || (o.maCode && o.maCode === lastOrder.maCode))
            if (!exists) {
              list = [lastOrder, ...list]
            }
          }
        } catch {}
        setOrders(list)
      })
      .catch(() => {
        try {
          const lastOrderRaw = sessionStorage.getItem('torano_last_order')
          if (lastOrderRaw) {
            setOrders([JSON.parse(lastOrderRaw)])
            return
          }
        } catch {}
        setOrders([])
      })
      .finally(() => {
        setLoading(false)
      })
  }, [currentUser])

  const handleLogout = () => {
    logout()
    if (onNavigate) {
      onNavigate('storefront')
    } else {
      window.history.pushState({}, '', '/')
      window.dispatchEvent(new PopStateEvent('popstate'))
    }
  }

  const renderAccountInfo = () => {
    const fullName = currentUser?.hoTen || 'Phan Giang'
    const email = currentUser?.email || 'phangiangqh1507@gmail.com'
    const phone = currentUser?.soDienThoai || '0384385537'

    return (
      <div className="owen-subview-container">
        <h2 className="owen-subview-heading">THÔNG TIN TÀI KHOẢN</h2>
        <div className="owen-subview-card">
          <div className="owen-info-row">
            <span className="owen-info-label">Họ và tên</span>
            <span className="owen-info-val">{fullName}</span>
          </div>
          <div className="owen-info-row">
            <span className="owen-info-label">Địa chỉ email</span>
            <span className="owen-info-val">{email}</span>
          </div>
          <div className="owen-info-row">
            <span className="owen-info-label">Số điện thoại</span>
            <span className="owen-info-val">{phone}</span>
          </div>
          <div className="owen-info-row">
            <span className="owen-info-label">Giới tính</span>
            <span className="owen-info-val">Nam</span>
          </div>
          <div className="owen-info-row">
            <span className="owen-info-label">Trạng thái</span>
            <span className="owen-info-val" style={{ color: '#27AE60', fontWeight: 600 }}>Đang hoạt động</span>
          </div>
        </div>

        <div className="owen-subview-actions">
          <button type="button" className="owen-subview-primary-btn">
            CHỈNH SỬA THÔNG TIN
          </button>
          <button type="button" className="owen-subview-secondary-btn">
            ĐỔI MẬT KHẨU
          </button>
        </div>
      </div>
    )
  }

  const renderCoupons = () => {
    const coupons = [
      {
        code: 'TORANO50K',
        discount: 'Giảm 50.000 đ',
        condition: 'Đơn hàng tối thiểu 300.000 đ',
        expiry: '31/12/2026',
        status: 'Có hiệu lực'
      },
      {
        code: 'TORANO100K',
        discount: 'Giảm 100.000 đ',
        condition: 'Đơn hàng tối thiểu 600.000 đ',
        expiry: '31/12/2026',
        status: 'Có hiệu lực'
      },
      {
        code: 'GIAM10',
        discount: 'Giảm 10%',
        condition: 'Giảm tối đa 70.000 đ cho áo sơ mi & polo',
        expiry: '31/12/2026',
        status: 'Có hiệu lực'
      }
    ]

    return (
      <div className="owen-subview-container">
        <h2 className="owen-subview-heading">MÃ GIẢM GIÁ CỦA TÔI</h2>
        <p className="owen-subview-subtext">Quý khách có thể sử dụng các mã ưu đãi dưới đây tại bước thanh toán đơn hàng.</p>
        <div className="owen-coupon-grid">
          {coupons.map((c) => (
            <div key={c.code} className="owen-coupon-card">
              <div className="owen-coupon-badge">{c.code}</div>
              <div className="owen-coupon-val">{c.discount}</div>
              <div className="owen-coupon-cond">{c.condition}</div>
              <div className="owen-coupon-meta">
                <span>HSD: {c.expiry}</span>
                <span className="owen-coupon-status">{c.status}</span>
              </div>
            </div>
          ))}
        </div>
      </div>
    )
  }

  const renderAddresses = () => {
    const addressesToRender = savedAddresses.length > 0 ? savedAddresses : [
      {
        id: 1,
        hoTenNguoiNhan: currentUser?.hoTen || 'Phan Giang',
        soDienThoai: currentUser?.soDienThoai || '0384385537',
        diaChiDayDu: 'Nghe An, Xã Nhị Khê, Huyện Thường Tín, Thành phố Hà Nội'
      }
    ]

    return (
      <div className="owen-subview-container">
        <div className="owen-subview-header-flex">
          <h2 className="owen-subview-heading">SỔ ĐỊA CHỈ</h2>
          <button type="button" className="owen-subview-add-btn">
            + THÊM ĐỊA CHỈ MỚI
          </button>
        </div>
        <div className="owen-address-list">
          {addressesToRender.map((addr, index) => {
            const name = addr.hoTenNguoiNhan || addr.tenKhachHang || currentUser?.hoTen || 'Phan Giang'
            const phone = addr.soDienThoai || currentUser?.soDienThoai || '0384385537'
            const full = addr.diaChiDayDu || [addr.diaChiCuThe, addr.phuongXa, addr.quanHuyen, addr.tinhThanh].filter(Boolean).join(', ')

            return (
              <div key={addr.id || index} className="owen-address-item-card">
                <div className="owen-address-item-top">
                  <div className="owen-address-item-name">
                    <strong>{name}</strong>
                    <span className="owen-address-sep">|</span>
                    <span>{phone}</span>
                    {index === 0 && (
                      <span className="owen-address-default-badge">MẶC ĐỊNH</span>
                    )}
                  </div>
                  <div className="owen-address-actions">
                    <button type="button" className="owen-address-action-link">Chỉnh sửa</button>
                    {index !== 0 && (
                      <>
                        <span className="owen-address-sep">|</span>
                        <button type="button" className="owen-address-action-link delete">Xóa</button>
                      </>
                    )}
                  </div>
                </div>
                <div className="owen-address-item-text">{full}</div>
              </div>
            )
          })}
        </div>
      </div>
    )
  }

  const renderWishlist = () => {
    return (
      <div className="owen-subview-container">
        <h2 className="owen-subview-heading">DANH SÁCH YÊU THÍCH</h2>
        <div className="owen-empty-subview">
          <div className="owen-empty-subview-icon">♥</div>
          <h3 className="owen-empty-subview-title">DANH SÁCH YÊU THÍCH ĐANG TRỐNG</h3>
          <p className="owen-empty-subview-desc">
            Hãy khám phá các mẫu thời trang nam mới nhất và nhấn nút yêu thích để lưu lại những trang phục bạn ưng ý nhất.
          </p>
          <ClientLink className="owen-subview-primary-btn" href="/san-pham">
            KHÁM PHÁ SẢN PHẨM
          </ClientLink>
        </div>
      </div>
    )
  }

  const renderMembership = () => {
    return (
      <div className="owen-subview-container">
        <h2 className="owen-subview-heading">THÔNG TIN THÀNH VIÊN</h2>
        <div className="owen-membership-card">
          <div className="owen-membership-tier">HỘI VIÊN BẠC (SILVER)</div>
          <div className="owen-membership-points">
            <span className="owen-points-num">350</span>
            <span className="owen-points-label">điểm tích lũy</span>
          </div>
          <div className="owen-membership-progress-wrap">
            <div className="owen-membership-progress-bar" style={{ width: '35%' }} />
          </div>
          <div className="owen-membership-progress-text">
            Còn 650 điểm nữa để thăng hạng <strong>GOLD MEMBER</strong>
          </div>
        </div>

        <div className="owen-subview-card" style={{ marginTop: '20px' }}>
          <h4 style={{ margin: '0 0 12px', fontSize: '15px', fontWeight: 600 }}>QUYỀN LỢI THÀNH VIÊN</h4>
          <ul className="owen-benefits-list">
            <li>Tích lũy 2% giá trị trên mọi đơn hàng thanh toán thành công.</li>
            <li>Tặng voucher giảm giá 15% vào tháng sinh nhật của quý khách.</li>
            <li>Miễn phí giao hàng tiêu chuẩn cho đơn hàng từ 499.000 đ.</li>
            <li>Ưu tiên trải nghiệm bộ sưu tập mới và các đợt Flash Sale độc quyền.</li>
          </ul>
        </div>
      </div>
    )
  }

  const renderOfflineOrders = () => {
    return (
      <div className="owen-empty-subview" style={{ padding: '40px 20px' }}>
        <h3 className="owen-empty-subview-title">CHƯA CÓ ĐƠN HÀNG TẠI CỬA HÀNG</h3>
        <p className="owen-empty-subview-desc">
          Khi mua sắm trực tiếp tại hệ thống showroom Owen & Torano, quý khách vui lòng đọc số điện thoại để hệ thống tự động đồng bộ hóa đơn vào tài khoản.
        </p>
        <button type="button" className="owen-subview-secondary-btn" style={{ marginTop: '12px' }}>
          HỆ THỐNG CỬA HÀNG
        </button>
      </div>
    )
  }

  const renderOrderList = () => {
    if (loading) {
      return (
        <div className="owen-cart-skeleton-wrap">
          <div className="owen-skeleton-line title" />
          <div className="owen-skeleton-box main" />
        </div>
      )
    }

    if (activeTab === 'offline') {
      return renderOfflineOrders()
    }

    if (orders.length === 0) {
      return (
        <div className="owen-cart-error-card" style={{ marginTop: '20px' }}>
          <h2 className="owen-error-title">BẠN CHƯA CÓ ĐƠN HÀNG NÀO</h2>
          <p className="owen-error-desc">Hãy khám phá bộ sưu tập thời trang mới nhất của TORANO để đặt đơn hàng đầu tiên!</p>
          <ClientLink className="owen-error-btn" href="/san-pham">
            KHÁM PHÁ NGAY
          </ClientLink>
        </div>
      )
    }

    return (
      <table className="owen-orders-table">
        <thead>
          <tr>
            <th>Mã đơn hàng</th>
            <th>Ngày mua</th>
            <th style={{ textAlign: 'center' }}>Sản phẩm</th>
            <th style={{ textAlign: 'right' }}>Tổng tiền</th>
            <th style={{ textAlign: 'left' }}>Đơn vị giao hàng</th>
            <th>Trạng thái</th>
            <th style={{ textAlign: 'right' }}>Chi tiết đơn hàng</th>
          </tr>
        </thead>
        <tbody>
          {orders.map((order) => {
            const dateStr = order.ngayTao
              ? new Date(order.ngayTao).toLocaleDateString('vi-VN')
              : '03/11/2026'
            const itemCount = order.items?.length || order.chiTietDonHang?.length || 1
            const orderCode = order.maCode || order.maDonHang || `OW1-${order.id || '086255'}`
            const total = Number(order.thanhTien || order.tongTien || 0)

            return (
              <tr key={order.id || orderCode}>
                <td>
                  <button
                    type="button"
                    className="owen-order-code-link"
                    onClick={() => setSelectedOrder(order)}
                  >
                    {orderCode}
                  </button>
                </td>
                <td>{dateStr}</td>
                <td style={{ textAlign: 'center' }}>{itemCount}</td>
                <td style={{ textAlign: 'right', fontWeight: 600 }}>
                  {total.toLocaleString('vi-VN')} đ
                </td>
                <td>{order.tenPhuongThucVanChuyen || 'Giao hàng - Tiêu chuẩn'}</td>
                <td style={{ color: formatStatusColor(order.trangThai), fontWeight: 600 }}>
                  {formatStatusLabel(order.trangThai)}
                </td>
                <td style={{ textAlign: 'right' }}>
                  <button
                    type="button"
                    className="owen-order-view-detail-btn"
                    onClick={() => setSelectedOrder(order)}
                  >
                    Xem chi tiết
                  </button>
                </td>
              </tr>
            )
          })}
        </tbody>
      </table>
    )
  }

  const renderOrderDetail = () => {
    if (!selectedOrder) return null

    const dateStr = selectedOrder.ngayTao
      ? new Date(selectedOrder.ngayTao).toLocaleDateString('vi-VN')
      : '03/11/2026'
    const items = selectedOrder.items || selectedOrder.chiTietDonHang || []
    const totalQty = items.reduce((sum, i) => sum + (i.soLuong || 1), 0)
    const subtotal = Number(selectedOrder.tongTienHang || selectedOrder.tongTien || 0)
    const finalTotal = Number(selectedOrder.thanhTien || selectedOrder.tongTien || 0)
    const shippingFee = Number(selectedOrder.phiVanChuyen || 15000)
    const orderCode = selectedOrder.maCode || selectedOrder.maDonHang || `OW1-${selectedOrder.id || '086255'}`
    const fullAddress = selectedOrder.diaChiGiaoHang || [selectedOrder.diaChiCuThe, selectedOrder.phuongXa, selectedOrder.quanHuyen, selectedOrder.tinhThanh].filter(Boolean).join(', ')

    return (
      <div>
        <div className="owen-detail-back-bar">
          <button
            type="button"
            className="owen-detail-back-btn"
            onClick={() => setSelectedOrder(null)}
          >
            ← Chi tiết đơn hàng
          </button>
        </div>

        <div className="owen-order-detail-layout">
          <div className="owen-detail-info-col">
            <div className="owen-detail-card">
              <div className="owen-detail-card-row">
                <span>Mã đơn hàng</span>
                <span>{orderCode}</span>
              </div>
              <div className="owen-detail-card-row">
                <span>Ngày đặt hàng</span>
                <span>{dateStr}</span>
              </div>
              <div className="owen-detail-card-row">
                <span>Số lượng</span>
                <span>{totalQty || 1}</span>
              </div>
              <div className="owen-detail-card-row">
                <span>Tổng tiền</span>
                <span>{finalTotal.toLocaleString('vi-VN')} đ</span>
              </div>
              <div className="owen-detail-card-row">
                <span>Trạng thái</span>
                <span style={{ color: formatStatusColor(selectedOrder.trangThai), fontWeight: 600 }}>
                  {formatStatusLabel(selectedOrder.trangThai)}
                </span>
              </div>
            </div>

            <div className="owen-detail-card">
              <h4 className="owen-detail-card-title">Địa chỉ giao hàng</h4>
              <div className="owen-detail-address-text">
                <div style={{ fontWeight: 600, marginBottom: '4px' }}>
                  {selectedOrder.tenKhachHang || selectedOrder.hoTenNguoiNhan || currentUser?.hoTen || 'Phan Giang'} &nbsp;|&nbsp; {selectedOrder.soDienThoai || currentUser?.soDienThoai || '0384385537'}
                </div>
                <div style={{ color: '#656565' }}>
                  {fullAddress || 'Nghe An, Xã Nhị Khê, Huyện Thường Tín, TP.Hà Nội'}
                </div>
              </div>
            </div>

            <div className="owen-detail-card">
              <h4 className="owen-detail-card-title">Phương thức giao hàng</h4>
              <div className="owen-detail-card-row" style={{ padding: 0 }}>
                <span>{selectedOrder.tenPhuongThucVanChuyen || 'Giao hàng - Tiêu chuẩn'}</span>
                <span>{shippingFee.toLocaleString('vi-VN')} đ</span>
              </div>
            </div>

            <div className="owen-detail-card">
              <h4 className="owen-detail-card-title">Phương thức thanh toán</h4>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '14px', fontWeight: 600 }}>
                <span>💳</span>
                <span>{selectedOrder.tenPhuongThucThanhToan || 'Thanh toán khi nhận hàng'}</span>
              </div>
            </div>
          </div>

          <div className="owen-detail-products-col">
            <h3 className="owen-detail-prods-title">Sản phẩm ({items.length || 1})</h3>

            <table className="owen-summary-table">
              <thead>
                <tr>
                  <th>Sản phẩm</th>
                  <th style={{ textAlign: 'center' }}>Số lượng</th>
                  <th style={{ textAlign: 'right' }}>Giá tiền</th>
                  <th style={{ textAlign: 'right' }}>Tổng tiền</th>
                </tr>
              </thead>
              <tbody>
                {items.map((item, idx) => {
                  const lineTotal = (item.donGia || 0) * (item.soLuong || 1)
                  return (
                    <tr key={`detail-prod-${idx}`}>
                      <td>
                        <div className="owen-summary-prod-cell">
                          {item.hinhAnh && (
                            <img
                              src={item.hinhAnh}
                              alt={item.tenSp || item.tenSanPham}
                              className="owen-summary-thumb"
                            />
                          )}
                          <div>
                            <div className="owen-summary-prod-name">
                              {item.tenSp || item.tenSanPham || 'Áo sơ mi - AR258038DR26'}
                            </div>
                            <div className="owen-summary-prod-meta">
                              {item.mauSac && <span>Màu sắc: {item.mauSac}</span>}
                              {item.kichThuoc && <span> | Kích cỡ: {item.kichThuoc}</span>}
                            </div>
                          </div>
                        </div>
                      </td>
                      <td className="owen-summary-qty-cell">{item.soLuong || 1}</td>
                      <td className="owen-summary-price-cell">
                        {Number(item.donGia || subtotal).toLocaleString('vi-VN')} đ
                      </td>
                      <td className="owen-summary-subtotal-cell">
                        {Number(lineTotal || subtotal).toLocaleString('vi-VN')} đ
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>

            <div className="owen-detail-calc-box">
              <div className="owen-detail-calc-row">
                <span>Tổng tiền hàng</span>
                <span>{subtotal.toLocaleString('vi-VN')} đ</span>
              </div>
              <div className="owen-detail-calc-row">
                <span>Phí vận chuyển</span>
                <span>{shippingFee.toLocaleString('vi-VN')} đ</span>
              </div>
              <div className="owen-detail-calc-row total">
                <span>Tổng tiền:</span>
                <span>{finalTotal.toLocaleString('vi-VN')} đ</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    )
  }

  const menuItems = [
    { id: 'thong-tin-tai-khoan', label: 'Thông tin tài khoản' },
    { id: 'ma-giam-gia', label: 'Mã giảm giá của tôi' },
    { id: 'dia-chi', label: 'Địa chỉ' },
    { id: 'don-hang', label: 'Danh sách đơn hàng' },
    { id: 'yeu-thich', label: 'Danh sách yêu thích' },
    { id: 'thanh-vien', label: 'Thông tin thành viên' },
  ]

  const userDisplayName = currentUser?.hoTen || currentUser?.email?.split('@')[0] || 'PHAN GIANG'

  return (
    <div className="owen-account-layout">
      <nav className="owen-account-breadcrumb" aria-label="Đường dẫn">
        <ClientLink href="/">TRANG CHỦ</ClientLink>
        <span>&gt;</span>
        <span style={{ color: '#000000', fontWeight: 600 }}>TÀI KHOẢN</span>
      </nav>

      <div className="owen-account-grid">
        <aside className="owen-account-sidebar">
          <h1 className="owen-account-main-title">TÀI KHOẢN</h1>
          <div className="owen-account-greeting">
            Xin chào, <strong>{userDisplayName}</strong>
          </div>

          <nav className="owen-account-nav">
            
            {menuItems.map((item) => (
              <button
                key={item.id}
                type="button"
                className={`owen-account-nav-item ${activeMenu === item.id ? 'active' : ''}`}
                onClick={() => {
                  setActiveMenu(item.id)
                  setSelectedOrder(null)
                }}
              >
                {item.label}
              </button>
            ))}
            {isAdmin && (
              <button
                type="button"
                className="owen-account-nav-item"
                style={{ fontWeight: 600, color: '#000000', marginBottom: '8px' }}
                onClick={() => {
                  window.history.pushState({}, '', '/admin/san-pham')
                  window.dispatchEvent(new PopStateEvent('popstate'))
                }}
              >
                Trang quản trị hệ thống
              </button>
            )}
            <button
              type="button"
              className="owen-account-nav-logout"
              onClick={handleLogout}
            >
              Đăng xuất
            </button>
          </nav>
        </aside>

        <main className="owen-account-content">
          {activeMenu === 'thong-tin-tai-khoan' && renderAccountInfo()}
          {activeMenu === 'ma-giam-gia' && renderCoupons()}
          {activeMenu === 'dia-chi' && renderAddresses()}
          {activeMenu === 'yeu-thich' && renderWishlist()}
          {activeMenu === 'thanh-vien' && renderMembership()}
          {activeMenu === 'don-hang' && (
            <>
              {!selectedOrder && (
                <div className="owen-orders-tab-bar">
                  <button
                    type="button"
                    className={`owen-orders-tab ${activeTab === 'online' ? 'active' : ''}`}
                    onClick={() => setActiveTab('online')}
                  >
                    Đơn hàng online
                  </button>
                  <button
                    type="button"
                    className={`owen-orders-tab ${activeTab === 'offline' ? 'active' : ''}`}
                    onClick={() => setActiveTab('offline')}
                  >
                    Đơn hàng tại cửa hàng
                  </button>
                </div>
              )}

              {selectedOrder ? renderOrderDetail() : renderOrderList()}
            </>
          )}
        </main>
      </div>
    </div>
  )
}
