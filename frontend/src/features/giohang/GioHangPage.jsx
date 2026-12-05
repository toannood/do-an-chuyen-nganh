import { useCallback, useEffect, useState } from 'react'
import { gioHangApi } from './gioHangApi'
import CartItem from './components/CartItem'
import OrderSummary from './components/OrderSummary'
import CartEmpty from './components/CartEmpty'
import ConfirmModal from '../../components/ConfirmModal'
import { useToast } from '../../context/ToastContext'
import { useAuth } from '../../context/AuthContext'
import './GioHangPage.css'

function GioHangPage({ onNavigate }) {
  const { showToast } = useToast()
  const { isAuthenticated, user } = useAuth()
  const maTaiKhoan = user?.maTaiKhoan || user?.id || null
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [confirmConfig, setConfirmConfig] = useState({
    isOpen: false,
    variant: 'danger',
    title: '',
    message: '',
    onConfirm: () => {},
  })

  const loadCartData = useCallback(async (withSpinner = false) => {
    if (withSpinner) setLoading(true)
    setError('')
    try {
      if (!isAuthenticated || !maTaiKhoan) {
        setItems([])
        return
      }
      const res = await gioHangApi.getCart()
      setItems(res.data || [])
    } catch (err) {
      setError(err.message || 'Không thể tải giỏ hàng')
    } finally {
      setLoading(false)
    }
  }, [isAuthenticated, maTaiKhoan])

  useEffect(() => {
    loadCartData()
  }, [loadCartData])

  const totalItemCount = items.reduce((acc, curr) => acc + (curr.soLuong || 0), 0)
  const subtotal = items.reduce((acc, curr) => acc + (curr.donGia || 0) * (curr.soLuong || 1), 0)

  const handleUpdateQuantity = async (id, newQuantity) => {
    const target = items.find((i) => i.id === id)
    const maxStock = target?.tonKho != null ? target.tonKho : null
    if (maxStock != null && newQuantity > maxStock) {
      showToast(`Sản phẩm chỉ còn tối đa ${maxStock} sản phẩm trong kho`)
      newQuantity = maxStock
    }

    if (!isAuthenticated || !maTaiKhoan) {
      showToast('Vui lòng đăng nhập để sử dụng giỏ hàng', 'warning')
      return
    }
    try {
      const res = await gioHangApi.updateQuantity(id, newQuantity, items)
      setItems(res.data)
    } catch (err) {
      showToast(err.message || 'Không thể cập nhật số lượng')
    }
  }

  const handleRequestRemoveItem = (id) => {
    if (!isAuthenticated || !maTaiKhoan) {
      showToast('Vui lòng đăng nhập để sử dụng giỏ hàng', 'warning')
      return
    }
    const target = items.find((i) => i.id === id)
    setConfirmConfig({
      isOpen: true,
      variant: 'danger',
      title: 'XÓA SẢN PHẨM KHỎI GIỎ HÀNG',
      message: `Quý khách có chắc chắn muốn xóa "${target?.tenSp || 'sản phẩm này'}" ra khỏi giỏ hàng không?`,
      onConfirm: async () => {
        if (!isAuthenticated || !maTaiKhoan) return
        try {
          const res = await gioHangApi.removeItem(id, items)
          setItems(res.data)
          setConfirmConfig((prev) => ({ ...prev, isOpen: false }))
          showToast('Đã xóa sản phẩm khỏi giỏ hàng')
        } catch {
          showToast('Không thể xóa sản phẩm')
        }
      },
    })
  }

  const handleContinueShopping = () => {
    window.history.pushState({}, '', '/san-pham')
    window.dispatchEvent(new PopStateEvent('popstate'))
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const handleProceedCheckout = () => {
    if (!isAuthenticated) {
      showToast('Bạn cần đăng nhập để có thể mua hàng', 'warning')
      return
    }

    if (items.length === 0) {
      showToast('Giỏ hàng đang trống')
      return
    }

    sessionStorage.setItem('torano_checkout_order', JSON.stringify({
      fromCart: true,
      items: items
    }))

    window.history.pushState({}, '', '/thanh-toan')
    window.dispatchEvent(new PopStateEvent('popstate'))
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  if (!isAuthenticated || !maTaiKhoan) {
    return (
      <div className="owen-cart-page">
        <div className="owen-cart-container">
          <h1>VUI LÒNG ĐĂNG NHẬP</h1>
          <p>Bạn cần đăng nhập để xem và quản lý giỏ hàng của mình.</p>
          <a href="/dang-nhap">Đăng nhập</a>
        </div>
      </div>
    )
  }

  if (loading) {
    return (
      <div className="owen-cart-page">
        <div className="owen-breadcrumb-bar">
          <div className="owen-breadcrumb-inner">
            <button type="button" className="owen-bc-link" onClick={handleContinueShopping}>
              TRANG CHỦ
            </button>
            <span className="owen-bc-sep">/</span>
            <span className="owen-bc-active">GIỎ HÀNG</span>
          </div>
        </div>
        <div className="owen-cart-container">
          <div className="owen-cart-skeleton-wrap">
            <div className="owen-skeleton-line title" />
            <div className="owen-skeleton-grid">
              <div className="owen-skeleton-box main" />
              <div className="owen-skeleton-box side" />
            </div>
          </div>
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <div className="owen-cart-page">
        <div className="owen-breadcrumb-bar">
          <div className="owen-breadcrumb-inner">
            <button type="button" className="owen-bc-link" onClick={handleContinueShopping}>
              TRANG CHỦ
            </button>
            <span className="owen-bc-sep">/</span>
            <span className="owen-bc-active">GIỎ HÀNG</span>
          </div>
        </div>
        <div className="owen-cart-container">
          <div className="owen-cart-error-card">
            <h2 className="owen-error-title">KHÔNG THỂ TẢI DỮ LIỆU GIỎ HÀNG</h2>
            <p className="owen-error-desc">{error}</p>
            <button type="button" className="owen-error-btn" onClick={() => loadCartData(true)}>
              THỬ LẠI
            </button>
          </div>
        </div>
      </div>
    )
  }

  if (items.length === 0) {
    return (
      <div className="owen-cart-page">
        <div className="owen-breadcrumb-bar">
          <div className="owen-breadcrumb-inner">
            <button type="button" className="owen-bc-link" onClick={handleContinueShopping}>
              TRANG CHỦ
            </button>
            <span className="owen-bc-sep">/</span>
            <span className="owen-bc-active">GIỎ HÀNG</span>
          </div>
        </div>
        <div className="owen-cart-container">
          <CartEmpty onContinueShopping={handleContinueShopping} />
        </div>
      </div>
    )
  }

  return (
    <div className="owen-cart-page">
      <div className="owen-breadcrumb-bar">
        <div className="owen-breadcrumb-inner">
          <button type="button" className="owen-bc-link" onClick={handleContinueShopping}>
            TRANG CHỦ
          </button>
          <span className="owen-bc-sep">/</span>
          <span className="owen-bc-active">GIỎ HÀNG</span>
        </div>
      </div>

      <div className="owen-cart-container">
        <div className="owen-cart-header-row">
          <h1 className="owen-cart-page-title">
            GIỎ HÀNG CỦA BẠN <span className="owen-cart-title-count">({totalItemCount} sản phẩm)</span>
          </h1>
        </div>

        <div className="owen-cart-main-layout">
          <section className="owen-cart-list-column">
            <div className="owen-cart-table-head">
              <div className="owen-thead-product-title">Sản phẩm</div>
              <div className="owen-thead-col col-price">Đơn giá</div>
              <div className="owen-thead-col col-qty">Số lượng</div>
              <div className="owen-thead-col col-subtotal">Thành tiền</div>
              <div className="owen-thead-col col-actions" />
            </div>

            <div className="owen-cart-items-body">
              {items.map((item) => (
                <CartItem
                  key={item.id}
                  item={item}
                  onUpdateQuantity={handleUpdateQuantity}
                  onRemove={handleRequestRemoveItem}
                />
              ))}
            </div>

            <div className="owen-cart-bottom-actions">
              <button
                type="button"
                className="owen-btn-back-shop"
                onClick={handleContinueShopping}
              >
                ← Tiếp tục mua sắm
              </button>
            </div>
          </section>

          <section className="owen-cart-summary-column">
            <OrderSummary
              subtotal={subtotal}
              totalCount={totalItemCount}
              onCheckout={handleProceedCheckout}
            />
          </section>
        </div>
      </div>

      <ConfirmModal
        isOpen={confirmConfig.isOpen}
        variant={confirmConfig.variant}
        title={confirmConfig.title}
        message={confirmConfig.message}
        onConfirm={confirmConfig.onConfirm}
        onCancel={() => setConfirmConfig((prev) => ({ ...prev, isOpen: false }))}
      />
    </div>
  )
}

export default GioHangPage
