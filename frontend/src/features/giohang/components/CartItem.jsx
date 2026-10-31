function formatCurrency(amount) {
  if (amount == null) return '0₫'
  return `${Number(amount).toLocaleString('vi-VN')}₫`
}

function CartItem({
  item,
  onToggleSelect,
  onUpdateQuantity,
  onRemove,
}) {
  const isOutOfStock = (item.tonKho || 0) <= 0
  const lineTotal = (item.donGia || 0) * (item.soLuong || 1)
  const discountPercent = item.giaGoc && item.giaGoc > item.donGia
    ? Math.round(((item.giaGoc - item.donGia) / item.giaGoc) * 100)
    : 0

  const handleDecrease = () => {
    if (item.soLuong > 1) {
      onUpdateQuantity(item.id, item.soLuong - 1)
    } else {
      onRemove(item.id)
    }
  }

  const handleIncrease = () => {
    if (item.soLuong < (item.tonKho || 99)) {
      onUpdateQuantity(item.id, item.soLuong + 1)
    }
  }

  const handleQuantityInput = (event) => {
    const val = parseInt(event.target.value, 10)
    if (!isNaN(val) && val >= 1) {
      onUpdateQuantity(item.id, Math.min(val, item.tonKho || 99))
    }
  }

  return (
    <article className="owen-cart-item">
      <div className="owen-cart-item-col-check">
        <label className="owen-checkbox-wrap" aria-label={`Chọn sản phẩm ${item.tenSp}`}>
          <input
            type="checkbox"
            className="owen-checkbox-input"
            checked={!!item.selected}
            disabled={isOutOfStock}
            onChange={() => onToggleSelect(item.id)}
          />
          <span className="owen-checkbox-custom" />
        </label>
      </div>

      <div className="owen-cart-item-col-image">
        <div className="owen-cart-thumb-box">
          <img
            src={item.hinhAnh}
            alt={item.tenSp}
            className="owen-cart-thumb-img"
            loading="lazy"
          />
          {discountPercent > 0 && (
            <span className="owen-cart-badge-discount">-{discountPercent}%</span>
          )}
        </div>
      </div>

      <div className="owen-cart-item-col-details">
        <span className="owen-cart-item-sku">{item.maSp}</span>
        <h3 className="owen-cart-item-title">{item.tenSp}</h3>

        <div className="owen-cart-item-variants">
          {item.mauSac && (
            <span className="owen-cart-variant-pill">
              {item.mauSacHex && (
                <span
                  className="owen-cart-color-dot"
                  style={{ backgroundColor: item.mauSacHex }}
                />
              )}
              {item.mauSac}
            </span>
          )}
          {item.kichThuoc && (
            <span className="owen-cart-variant-pill">Size: {item.kichThuoc}</span>
          )}
        </div>

        <div className="owen-cart-item-mobile-actions">
          <div className="owen-cart-item-prices">
            <span className="owen-cart-price-current">{formatCurrency(item.donGia)}</span>
            {item.giaGoc && item.giaGoc > item.donGia && (
              <span className="owen-cart-price-original">{formatCurrency(item.giaGoc)}</span>
            )}
          </div>

          <div className="owen-cart-item-qty-box">
            <button
              type="button"
              className="owen-qty-btn"
              onClick={handleDecrease}
              aria-label="Giảm số lượng"
            >
              −
            </button>
            <input
              type="number"
              className="owen-qty-input"
              value={item.soLuong}
              min="1"
              max={item.tonKho || 99}
              onChange={handleQuantityInput}
              aria-label="Số lượng"
            />
            <button
              type="button"
              className="owen-qty-btn"
              onClick={handleIncrease}
              disabled={item.soLuong >= (item.tonKho || 99)}
              aria-label="Tăng số lượng"
            >
              +
            </button>
          </div>
        </div>
      </div>

      <div className="owen-cart-item-col-price">
        <div className="owen-cart-price-stack">
          <span className="owen-cart-price-current">{formatCurrency(item.donGia)}</span>
          {item.giaGoc && item.giaGoc > item.donGia && (
            <span className="owen-cart-price-original">{formatCurrency(item.giaGoc)}</span>
          )}
        </div>
      </div>

      <div className="owen-cart-item-col-qty">
        <div className="owen-cart-item-qty-box">
          <button
            type="button"
            className="owen-qty-btn"
            onClick={handleDecrease}
            aria-label="Giảm số lượng"
          >
            −
          </button>
          <input
            type="number"
            className="owen-qty-input"
            value={item.soLuong}
            min="1"
            max={item.tonKho || 99}
            onChange={handleQuantityInput}
            aria-label="Số lượng"
          />
          <button
            type="button"
            className="owen-qty-btn"
            onClick={handleIncrease}
            disabled={item.soLuong >= (item.tonKho || 99)}
            aria-label="Tăng số lượng"
          >
            +
          </button>
        </div>
      </div>

      <div className="owen-cart-item-col-subtotal">
        <span className="owen-cart-subtotal-val">{formatCurrency(lineTotal)}</span>
      </div>

      <div className="owen-cart-item-col-remove">
        <button
          type="button"
          className="owen-cart-remove-btn"
          onClick={() => onRemove(item.id)}
          aria-label={`Xóa sản phẩm ${item.tenSp}`}
          title="Xóa sản phẩm"
        >
          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
            <polyline points="3 6 5 6 21 6" />
            <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
            <line x1="10" y1="11" x2="10" y2="17" />
            <line x1="14" y1="11" x2="14" y2="17" />
          </svg>
        </button>
      </div>
    </article>
  )
}

export default CartItem

