import { useState } from 'react'
import ClientLink from '../../components/ClientLink'
import useSanPham from './useSanPham'
import ProductImage from './components/ProductImage'
import ProductRequestState from './components/ProductRequestState'
import './SanPhamKhachHangPage.css'

export default function ChiTietSanPhamPage({ id }) {
  const { data: product, loading, error, retry } = useSanPham(id)
  const [imageIndex, setImageIndex] = useState(0)
  const images = Array.isArray(product?.hinhAnh) ? product.hinhAnh.filter(Boolean) : []
  const available = product?.tinhTrang === 'DANG_BAN'

  return <div className="store-products">
    <nav className="store-breadcrumb" aria-label="Đường dẫn"><ClientLink href="/">Trang chủ</ClientLink><span>/</span><ClientLink href="/san-pham">Sản phẩm</ClientLink><span>/</span><span>Chi tiết</span></nav>
    <ProductRequestState loading={loading} error={error} retry={retry} />
    {!loading && !error && (!product || !available ? <div className="store-state"><h1>Sản phẩm không còn được bán</h1><p>Mời bạn khám phá các sản phẩm khác của TORANO.</p><ClientLink className="store-button" href="/san-pham">Xem sản phẩm khác</ClientLink></div> : <div className="store-product-detail">
      <div className="store-gallery">
        <ProductImage key={images[imageIndex] || 'empty'} src={images[imageIndex]} name={product.tenSanPham} className="store-main-image" />
        {images.length > 1 && <div className="store-thumbnails" aria-label="Ảnh sản phẩm">{images.map((src, index) => <button type="button" key={`${src}-${index}`} aria-label={`Xem ảnh ${index + 1}`} aria-pressed={imageIndex === index} onClick={() => setImageIndex(index)}><ProductImage src={src} name={`Ảnh ${index + 1} của ${product.tenSanPham}`} /></button>)}</div>}
      </div>
      <div className="store-product-copy"><p>{product.tenDanhMuc || 'TORANO'}</p><h1>{product.tenSanPham}</h1><p className="store-availability">Đang kinh doanh</p>
        <dl><div><dt>Mã sản phẩm</dt><dd>{product.maSanPham}</dd></div><div><dt>Thương hiệu</dt><dd>{product.thuongHieu || 'Chưa cập nhật'}</dd></div><div><dt>Danh mục</dt><dd>{product.tenDanhMuc || 'Chưa cập nhật'}</dd></div></dl>
        <section className="store-description"><h2>Mô tả sản phẩm</h2><p>{product.moTa || 'Mô tả đang được cập nhật.'}</p></section>
        <ClientLink className="store-button" href="/san-pham">Tiếp tục xem sản phẩm</ClientLink>
      </div>
    </div>)}
  </div>
}
