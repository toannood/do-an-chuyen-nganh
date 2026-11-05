import { useCallback, useEffect, useState } from 'react'
import { gioHangApi } from './gioHangApi'
import CartItem from './components/CartItem'
import OrderSummary from './components/OrderSummary'
import CartEmpty from './components/CartEmpty'
import ConfirmModal from '../../components/ConfirmModal'
import { useToast } from '../../context/ToastContext'
import './GioHangPage.css'

function getAuthUser() {
  try {
    const raw = localStorage.getItem('torano_user') || localStorage.getItem('torano-auth')
    if (!raw) return null
    const parsed = JSON.parse(raw)
    return parsed.user || parsed
  } catch {
    return null
  }
}

function GioHangPage({ onNavigate }) {
  const { showToast } = useToast()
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
      const user = getAuthUser()
      const maTaiKhoan = user?.maTaiKhoan || user?.id || null

      if (maTaiKhoan) {
        const res = await gioHangApi.getCart(items)
        setItems(res.data || [])
      } else {
        const localCartRaw = localStorage.getItem('torano_guest_cart')
        const localCart = localCartRaw ? JSON.parse(localCartRaw) : []
        setItems(localCart)
      }
    } catch (err) {
      setError(err.message || 'Không thể tải giỏ hàng')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadCartData()
  }, [loadCartData])

  const selectedItems = items.filter((item) => item.selected)
  const selectedCount = selectedItems.reduce((acc, curr) => acc + (curr.soLuong || 0), 0)
  const totalItemCount = items.reduce((acc, curr) => acc + (curr.soLuong || 0), 0)
  const allSelected = items.length > 0 && items.every((item) => item.selected)
  const subtotal = selectedItems.reduce((acc, curr) => acc + (curr.donGia || 0) * (curr.soLuong || 1), 0)

  const handleToggleSelect = async (id) => {
    const updated = items.map((item) =>
      item.id === id ? { ...item, selected: !item.selected } : item
    )
    setItems(updated)
    const user = getAuthUser()
    if (!user) {
      localStorage.setItem('torano_guest_cart', JSON.stringify(updated))
    }
  }

  const handleSelectAll = async () => {
    const nextSelectState = !allSelected
    const updated = items.map((item) => ({ ...item, selected: nextSelectState }))
    setItems(updated)
    const user = getAuthUser()
    if (!user) {
      localStorage.setItem('torano_guest_cart', JSON.stringify(updated))
    }
  }

  const handleUpdateQuantity = async (id, newQuantity) => {
    const user = getAuthUser()
    const maTaiKhoan = user?.maTaiKhoan || user?.id || null

    if (maTaiKhoan) {
      try {
        const res = await gioHangApi.updateQuantity(id, newQuantity, items)
        setItems(res.data)
      } catch (err) {
        showToast(err.message || 'Không thể cập nhật số lượng')
      }
    } else {
      const updated = items.map((item) =>
        item.id === id ? { ...item, soLuong: newQuantity } : item
      )
      setItems(updated)
      localStorage.setItem('torano_guest_cart', JSON.stringify(updated))
      window.dispatchEvent(new CustomEvent('torano:cart-updated', {
        detail: { count: updated.reduce((acc, curr) => acc + curr.soLuong, 0), items: updated }
      }))
    }
  }

  const handleRequestRemoveSelected = () => {
    setConfirmConfig({
      isOpen: true,
      variant: 'danger',
      title: 'XÓA CÁC MỤC ĐÃ CHỌN',
      message: `Quý khách có chắc chắn muốn xóa ${selectedItems.length} sản phẩm đang được chọn ra khỏi giỏ hàng?`,
      onConfirm: async () => {
        const user = getAuthUser()
        const maTaiKhoan = user?.maTaiKhoan || user?.id || null

        if (maTaiKhoan) {
          try {
            const selectedIds = selectedItems.map((i) => i.id)
            const res = await gioHangApi.removeSelected(selectedIds, items)
            setItems(res.data)
            setConfirmConfig((prev) => ({ ...prev, isOpen: false }))
            showToast('Đã xóa các sản phẩm đã chọn')
          } catch {
            showToast('Không thể xóa sản phẩm')
          }
        } else {
          const remaining = items.filter((item) => !item.selected)
          setItems(remaining)
          localStorage.setItem('torano_guest_cart', JSON.stringify(remaining))
          setConfirmConfig((prev) => ({ ...prev, isOpen: false }))
          showToast('Đã xóa các sản phẩm đã chọn')
          window.dispatchEvent(new CustomEvent('torano:cart-updated', {
            detail: { count: remaining.reduce((acc, curr) => acc + curr.soLuong, 0), items: remaining }
          }))
        }
      },
    })
  }

  const handleRequestRemoveItem = (id) => {
    const target = items.find((i) => i.id === id)
    setConfirmConfig({
      isOpen: true,
      variant: 'danger',
      title: 'XÓA SẢN PHẨM KHỎI GIỎ HÀNG',
      message: `Quý khách có chắc chắn muốn xóa "${target?.tenSp || 'sản phẩm này'}" ra khỏi giỏ hàng không?`,
      onConfirm: async () => {
        const user = getAuthUser()
        const maTaiKhoan = user?.maTaiKhoan || user?.id || null

        if (maTaiKhoan) {
          try {
            const res = await gioHangApi.removeItem(id, items)
            setItems(res.data)
            setConfirmConfig((prev) => ({ ...prev, isOpen: false }))
            showToast('Đã xóa sản phẩm khỏi giỏ hàng')
          } catch {
            showToast('Không thể xóa sản phẩm')
          }
        } else {
          const remaining = items.filter((item) => item.id !== id)
          setItems(remaining)
          localStorage.setItem('torano_guest_cart', JSON.stringify(remaining))
          setConfirmConfig((prev) => ({ ...prev, isOpen: false }))
          showToast('Đã xóa sản phẩm khỏi giỏ hàng')
          window.dispatchEvent(new CustomEvent('torano:cart-updated', {
            detail: { count: remaining.reduce((acc, curr) => acc + curr.soLuong, 0), items: remaining }
          }))
        }
      },
    })
  }

  const handleContinueShopping = () => {
    if (onNavigate) {
      onNavigate('storefront')
    } else {
      window.history.pushState({}, '', '/')
      window.dispatchEvent(new PopStateEvent('popstate'))
      window.scrollTo({ top: 0, behavior: 'smooth' })
    }
  }

  const handleProceedCheckout = () => {
    if (selectedItems.length === 0) {
      showToast('Vui lòng chọn ít nhất một sản phẩm để thanh toán')
      return
    }

    sessionStorage.setItem('torano_checkout_order', JSON.stringify({
      fromCart: true,
      items: selectedItems
    }))

    window.history.pushState({}, '', '/thanh-toan')
    window.dispatchEvent(new PopStateEvent('popstate'))
    window.scrollTo({ top: 0, behavior: 'smooth' })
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
              <div className="owen-thead-check">
                <label className="owen-checkbox-wrap" aria-label="Chọn tất cả sản phẩm">
                  <input
                    type="checkbox"
                    className="owen-checkbox-input"
                    checked={allSelected}
                    onChange={handleSelectAll}
                  />
                  <span className="owen-checkbox-custom" />
                </label>
                <span className="owen-thead-select-text">
                  Chọn tất cả ({items.length})
                </span>
              </div>

              <div className="owen-thead-col col-product">Sản phẩm</div>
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
                  onToggleSelect={handleToggleSelect}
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
              {selectedItems.length > 0 && (
                <button
                  type="button"
                  className="owen-btn-remove-selected-text"
                  onClick={handleRequestRemoveSelected}
                >
                  Xóa các sản phẩm đã chọn ({selectedItems.length})
                </button>
              )}
            </div>
          </section>

          <section className="owen-cart-summary-column">
            <OrderSummary
              subtotal={subtotal}
              selectedCount={selectedCount}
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
