import { useEffect, useState } from 'react'
import ClientLink from '../../components/ClientLink'
import { donHangApi } from './donHangApi'
import './DatHangThanhCongPage.css'

export default function DatHangThanhCongPage() {
  const [order, setOrder] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const params = new URLSearchParams(window.location.search)
    const id = params.get('maDonHang')
    const rawOrder = sessionStorage.getItem('torano_last_order')
    if (rawOrder) {
      try {
        const storedOrder = JSON.parse(rawOrder)
        const storedId = storedOrder.maDonHang || storedOrder.id
        if (id && String(storedId) === String(id)) {
          setOrder(storedOrder)
          setLoading(false)
          return
        }
      } catch {}
    }

    if (id) {
      donHangApi.getOrderById(id)
        .then((res) => {
          setOrder(res?.data)
        })
        .catch(() => {})
        .finally(() => {
          setLoading(false)
        })
    } else {
      setLoading(false)
    }
  }, [])

  if (loading) {
    return (
      <div className="owen-success-page">
        <div className="owen-cart-skeleton-wrap">
          <div className="owen-skeleton-line title" />
          <div className="owen-skeleton-grid">
            <div className="owen-skeleton-box main" />
          </div>
        </div>
      </div>
    )
  }

  if (!order) {
    return (
      <div className="owen-success-page">
        <div className="owen-cart-error-card">
          <h2 className="owen-error-title">KHÔNG TÌM THẤY THÔNG TIN ĐƠN HÀNG</h2>
          <p className="owen-error-desc">Có thể đơn hàng đã hoàn tất hoặc phiên làm việc đã kết thúc.</p>
          <ClientLink className="owen-error-btn" href="/san-pham">
            TIẾP TỤC MUA SẮM
          </ClientLink>
        </div>
      </div>
    )
  }

  const items = order.items || order.chiTietDonHang || []
  const orderCode = order.maCode || order.maDonHang || `OW1-${order.id || '086255'}`
  const shippingName = order.tenPhuongThucVanChuyen || 'Giao hàng - Tiêu chuẩn (+15.000 đ)'
  const paymentName = order.tenPhuongThucThanhToan || 'Thanh toán khi nhận hàng'
  const recipientName = order.tenKhachHang || order.hoTenNguoiNhan || 'Khách hàng'
  const recipientPhone = order.soDienThoai || ''
  const fullAddress = order.diaChiGiaoHang || [order.diaChiCuThe, order.phuongXa, order.quanHuyen, order.tinhThanh].filter(Boolean).join(', ')

  const subtotal = Number(order.tongTienHang || order.tongTien || 0)
  const finalTotal = Number(order.thanhTien || order.tongTien || 0)
  const rawDiscount = Number(order.tienGiamGia || 0)
  const shippingFee = Number(
    order.phiVanChuyen != null
      ? order.phiVanChuyen
      : Math.max(0, finalTotal - subtotal + rawDiscount)
  )
  const diffDiscount = Math.max(0, subtotal + shippingFee - finalTotal)
  const discountAmount = Math.min(rawDiscount > 0 ? rawDiscount : diffDiscount, subtotal)
  const voucherCode = order.maGiamGiaCode || ''

  return (
    <div className="owen-success-page">
      <div className="owen-success-header">
        <div className="owen-success-icon-wrap">✓</div>
        <h1 className="owen-success-title">CẢM ƠN BẠN ĐÃ MUA HÀNG!</h1>
        <div className="owen-success-order-code">
          Mã số đơn hàng của bạn là: <strong>{orderCode}</strong>
        </div>
        <p className="owen-success-email-notice">
          Vui lòng kiểm tra email để xem thông tin đơn hàng chi tiết.
        </p>
      </div>

      <div className="owen-success-card">
        <h2 className="owen-success-card-title">CHI TIẾT ĐƠN HÀNG:</h2>
        <div className="owen-success-info-list">
          <div className="owen-success-info-row">
            <span className="owen-success-info-label">Địa chỉ giao hàng</span>
            <span className="owen-success-info-val">
              {recipientName} | {recipientPhone} | {fullAddress}
            </span>
          </div>

          <div className="owen-success-info-row">
            <span className="owen-success-info-label">Vận chuyển</span>
            <span className="owen-success-info-val">{shippingName}</span>
          </div>

          <div className="owen-success-info-row">
            <span className="owen-success-info-label">Phương thức thanh toán</span>
            <span className="owen-success-info-val">{paymentName}</span>
          </div>

          <div className="owen-success-info-row">
            <span className="owen-success-info-label">Trạng thái thanh toán</span>
            <span className="owen-success-info-val bold" style={{ color: order.trangThaiThanhToan === 'DA_THANH_TOAN' ? '#108043' : '#D97706' }}>
              {order.trangThaiThanhToan === 'DA_THANH_TOAN' ? 'Đã thanh toán' : 'Chưa thanh toán'}
            </span>
          </div>

          <div className="owen-success-info-row">
            <span className="owen-success-info-label">Trạng thái đơn hàng</span>
            <span className="owen-success-info-val bold" style={{ color: '#D97706' }}>
              {order.trangThai === 'DANG_XU_LY' ? 'Chờ vận chuyển' : order.trangThai === 'DANG_GIAO' ? 'Đang giao' : order.trangThai === 'HOAN_THANH' ? 'Hoàn thành' : 'Chưa duyệt'}
            </span>
          </div>

          <div className="owen-success-info-row">
            <span className="owen-success-info-label">Tổng tiền hàng</span>
            <span className="owen-success-info-val bold">
              {subtotal.toLocaleString('vi-VN')} đ
            </span>
          </div>

          <div className="owen-success-info-row">
            <span className="owen-success-info-label">Phí vận chuyển</span>
            <span className="owen-success-info-val bold">
              {shippingFee.toLocaleString('vi-VN')} đ
            </span>
          </div>

          {discountAmount > 0 && (
            <div className="owen-success-info-row">
              <span className="owen-success-info-label">Giảm giá {voucherCode ? `(${voucherCode})` : ''}</span>
              <span className="owen-success-info-val bold" style={{ color: '#DB2C38' }}>
                -{discountAmount.toLocaleString('vi-VN')} đ
              </span>
            </div>
          )}

          <div className="owen-success-info-row">
            <span className="owen-success-info-label">Tổng thanh toán</span>
            <span className="owen-success-info-val highlight">
              {finalTotal.toLocaleString('vi-VN')} đ
            </span>
          </div>
        </div>

        {items.length > 0 && (
          <div className="owen-success-products-wrap">
            <h3 className="owen-success-prods-title">Sản phẩm ({items.length})</h3>
            <table className="owen-success-table">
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
                    <tr key={`item-${idx}`}>
                      <td>
                        <div className="owen-success-prod-col">
                          {item.hinhAnh && (
                            <img
                              src={item.hinhAnh}
                              alt={item.tenSp || item.tenSanPham}
                              className="owen-success-thumb"
                            />
                          )}
                          <div>
                            <div className="owen-success-prod-name">
                              {item.tenSp || item.tenSanPham}
                            </div>
                            <div className="owen-success-prod-sub">
                              {item.mauSac && <span>Màu sắc: {item.mauSac}</span>}
                              {item.kichThuoc && <span> | Kích cỡ: {item.kichThuoc}</span>}
                            </div>
                          </div>
                        </div>
                      </td>
                      <td style={{ textAlign: 'center', fontWeight: 600 }}>{item.soLuong || 1}</td>
                      <td style={{ textAlign: 'right' }}>
                        {Number(item.donGia || 0).toLocaleString('vi-VN')} đ
                      </td>
                      <td style={{ textAlign: 'right', fontWeight: 700 }}>
                        {lineTotal.toLocaleString('vi-VN')} đ
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="owen-success-actions-bar">
        <ClientLink href="/" className="owen-btn-continue-shopping">
          TIẾP TỤC MUA SẮM
        </ClientLink>
        <ClientLink href="/tai-khoan" className="owen-btn-view-history">
          QUẢN LÝ ĐƠN HÀNG
        </ClientLink>
      </div>
    </div>
  )
}
