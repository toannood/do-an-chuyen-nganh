import { useState } from 'react'
import { useToast } from '../context/ToastContext'
import { gioHangApi } from '../features/giohang/gioHangApi'

const formatPrice = (value) => value == null || value === '' ? '' : `${Number(value).toLocaleString('vi-VN')}₫`

function ProductCard({ product = {}, compact = false }) {
  const [selectedSize, setSelectedSize] = useState('')
  const { showToast } = useToast()
  const sizes = product.sizes || []

  const unavailable = (label = 'Chức năng chưa sẵn sàng') => showToast(label)

  const handleSize = (size) => {
    setSelectedSize(size)
    if (product.name) {
      gioHangApi.addSuggestedItem({
        maSp: product.id ? `TOR-${product.id}` : 'TOR-PROD',
        tenSp: product.name,
        hinhAnh: product.img || 'https://images.unsplash.com/photo-1581655353564-df123a1eb820?w=600&auto=format&fit=crop&q=80',
        donGia: product.price || 350000,
        giaGoc: product.oldPrice || null,
        mauSac: 'Tiêu chuẩn',
        kichThuoc: size,
      })
      showToast(`Đã thêm ${product.name} (Size ${size}) vào giỏ hàng`)
    } else {
      unavailable(`Thêm nhanh size ${size}: Chức năng chưa sẵn sàng`)
    }
  }

  return (
    <article className={`card${product.name ? '' : ' skeleton'}`}>
      <div className="media-wrap">
        <a className="media ph" href="#product" onClick={(event) => { event.preventDefault(); unavailable('Xem sản phẩm: Chức năng chưa sẵn sàng') }}>
          {product.img && <img src={product.img} alt={product.name || 'Sản phẩm TORANO'}/>}
          <div className="badges"><span className="b-tag">{product.tag || ''}</span><span className="b-off">{product.discount ? `−${product.discount}%` : ''}</span></div>
        </a>
        <div className="quick-size-panel"><div className="quick-size-title">THÊM NHANH · CHỌN SIZE</div><div className="sizes-pop">{sizes.length > 0 ? sizes.map((size) => <button className={selectedSize === size ? 'sel' : ''} key={size} type="button" onClick={() => handleSize(size)}>{size}</button>) : Array.from({ length: 5 }, (_, index) => <span className="size-placeholder" key={index} aria-hidden="true"/>)}</div></div>
      </div>
      <div className="info">
        <div className="colors">{(product.colors || []).map((color, index) => <i key={`${color.hex}-${index}`} className={`dot${index ? '' : ' on'}`} style={{ background: color.hex }}/>)}</div>
        <h3 className="name">{product.name || (compact ? '' : ' ')}</h3>
        <div className={`price${product.oldPrice ? ' sale' : ''}`}><b>{formatPrice(product.price)}</b><s>{formatPrice(product.oldPrice)}</s></div>
        <div className="note">{product.note || ''}</div>
      </div>
    </article>
  )
}

export default ProductCard
