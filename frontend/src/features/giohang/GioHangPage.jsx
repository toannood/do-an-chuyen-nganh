import { useCallback, useEffect, useState } from 'react'
import { gioHangApi } from './gioHangApi'
import CartItem from './components/CartItem'
import OrderSummary from './components/OrderSummary'
import CartEmpty from './components/CartEmpty'
import CheckoutModal from './components/CheckoutModal'
import ConfirmModal from '../../components/ConfirmModal'
import { useToast } from '../../context/ToastContext'
import './GioHangPage.css'

function GioHangPage({ onNavigate }) {
  const { showToast } = useToast()
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [isCheckoutOpen, setIsCheckoutOpen] = useState(false)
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
      const res = await gioHangApi.getCart(items)
      setItems(res.data || [])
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
    try {
      const res = await gioHangApi.toggleSelectItem(id, items)
      setItems(res.data)
    } catch {
      showToast('Không thể cập nhật lựa chọn')
    }
  }

  const handleSelectAll = async () => {
    try {
      const nextSelectState = !allSelected
      const res = await gioHangApi.toggleSelectAll(nextSelectState, items)
      setItems(res.data)
    } catch {
      showToast('Không thể cập nhật lựa chọn')
    }
  }

  const handleUpdateQuantity = async (id, newQuantity) => {
    try {
      const res = await gioHangApi.updateQuantity(id, newQuantity, items)
      setItems(res.data)
    } catch (err) {
      showToast(err.message || 'Không thể cập nhật số lượng')
    }
  }

  const handleRequestRemoveSelected = () => {
    setConfirmConfig({
      isOpen: true,
      variant: 'danger',
      title: 'XÓA CÁC MỤC ĐÃ CHỌN',
      message: `Quý khách có chắc chắn muốn xóa ${selectedItems.length} sản phẩm đang được chọn ra khỏi giỏ hàng?`,
      onConfirm: async () => {
        try {
          const selectedIds = selectedItems.map((i) => i.id)
          const res = await gioHangApi.removeSelected(selectedIds, items)
          setItems(res.data)
          setConfirmConfig((prev) => ({ ...prev, isOpen: false }))
          showToast('Đã xóa các sản phẩm đã chọn')
        } catch {
          showToast('Không thể xóa sản phẩm')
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
    if (onNavigate) {
      onNavigate('storefront')
    } else {
      window.history.pushState({}, '', '/')
      window.dispatchEvent(new PopStateEvent('popstate'))
      window.scrollTo({ top: 0, behavior: 'smooth' })
    }
  }

  const handleOrderSuccess = () => {
    loadCartData(false)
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

  // TODO: Xóa hàm handleRestoreMock và prop onRestoreMock khi lên production
  const handleRestoreMock = () => {
    const freshItems = gioHangApi.resetMockCart()
    setItems(freshItems)
    showToast('Đã nạp lại dữ liệu giỏ hàng mẫu để test!')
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
          <CartEmpty
            onContinueShopping={handleContinueShopping}
            onRestoreMock={handleRestoreMock}
          />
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
              onCheckout={() => setIsCheckoutOpen(true)}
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

      <CheckoutModal
        isOpen={isCheckoutOpen}
        selectedItems={selectedItems}
        subtotal={subtotal}
        discountAmount={0}
        shippingFee={0}
        finalTotal={subtotal}
        orderNote=""
        onClose={() => setIsCheckoutOpen(false)}
        onSuccess={handleOrderSuccess}
      />
    </div>
  )
}

export default GioHangPage
