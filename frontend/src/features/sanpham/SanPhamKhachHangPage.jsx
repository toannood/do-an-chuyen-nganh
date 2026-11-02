import { useState } from 'react'
import ClientLink from '../../components/ClientLink'
import useSanPham from './useSanPham'
import ProductImage from './components/ProductImage'
import ProductRequestState from './components/ProductRequestState'
import './SanPhamKhachHangPage.css'

export default function SanPhamKhachHangPage({ search = '' }) {
  const { data, loading, error, retry } = useSanPham()
  const [query, setQuery] = useState(new URLSearchParams(search).get('q') || '')
  const [category, setCategory] = useState('')
  const products = Array.isArray(data) ? data.filter((product) => product.tinhTrang === 'DANG_BAN') : []
  const categories = [...new Map(products.filter((product) => product.maDanhMuc != null).map((product) => [String(product.maDanhMuc), product.tenDanhMuc || 'Chưa đặt tên'])).entries()]
  const normalized = query.trim().toLocaleLowerCase('vi')
  const filtered = products.filter((product) => (!category || String(product.maDanhMuc) === category) && `${product.tenSanPham || ''} ${product.thuongHieu || ''}`.toLocaleLowerCase('vi').includes(normalized))

  return <div className="store-products">
    <nav className="store-breadcrumb" aria-label="Đường dẫn"><ClientLink href="/">Trang chủ</ClientLink><span>/</span><span>Sản phẩm</span></nav>
    <div className="store-heading"><div><h1>Sản phẩm TORANO</h1><p>Khám phá phong cách dành cho bạn.</p></div>{!loading && !error && <span role="status">{filtered.length} sản phẩm</span>}</div>
    <div className="store-filters">
      <label>Tìm sản phẩm<input type="search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Tên sản phẩm, thương hiệu…" /></label>
      <label>Danh mục<select value={category} onChange={(event) => setCategory(event.target.value)}><option value="">Tất cả danh mục</option>{categories.map(([id, name]) => <option key={id} value={id}>{name}</option>)}</select></label>
    </div>
    <ProductRequestState loading={loading} error={error} retry={retry} />
    {!loading && !error && (filtered.length ? <div className="store-product-grid">{filtered.map((product) => <article className="store-product-card" key={product.maSanPham}>
      <ClientLink href={`/san-pham/${product.maSanPham}`}>
        <ProductImage src={product.hinhAnh?.[0]} name={product.tenSanPham} loading="lazy" />
        <p>{product.tenDanhMuc || 'Sản phẩm'}</p><h2>{product.tenSanPham}</h2><span>Xem chi tiết →</span>
      </ClientLink>
    </article>)}</div> : <div className="store-state"><h2>{products.length ? 'Không tìm thấy sản phẩm' : 'Chưa có sản phẩm đang bán'}</h2><p>{products.length ? 'Thử tên sản phẩm khác hoặc thay đổi danh mục.' : 'Bạn vui lòng quay lại sau.'}</p>{products.length > 0 && <button className="store-button" onClick={() => { setQuery(''); setCategory('') }}>Xóa bộ lọc</button>}</div>)}
  </div>
}

