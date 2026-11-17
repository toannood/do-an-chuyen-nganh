import { useEffect, useState, useMemo } from 'react'
import ClientLink from '../../components/ClientLink'
import { api } from '../../services/api'
import ProductImage from '../sanpham/components/ProductImage'
import {
  DANH_MUC_GROUPS,
  findGroupByCategoryId,
  findSubCategoryById,
} from './danhmucData'
import './DanhMucPage.css'

function formatPrice(val) {
  if (!val && val !== 0) return null
  return `${Number(val).toLocaleString('vi-VN')}₫`
}

function resolveColorHex(rawName) {
  if (!rawName) return '#9e9e9e'
  const name = rawName.toLowerCase()

  if (name.includes('đen') || name.includes('black')) return '#1f1f1f'
  if (name.includes('trắng kem') || name.includes('kem')) return '#f3ede2'
  if (name.includes('trắng') || name.includes('white')) return '#ffffff'
  if (name.includes('dark') || name.includes('navy')) return '#1a2744'
  if (name.includes('xanh da trời') || name.includes('dusty blue')) return '#6897bb'
  if (name.includes('xanh đá') || name.includes('xanh biển') || name.includes('blue')) return '#4a6b82'
  if (name.includes('rêu')) return '#485542'
  if (name.includes('hồng')) return '#c27d7d'
  if (name.includes('nâu đậm')) return '#4a2f1b'
  if (name.includes('nâu nhạt') || name.includes('sand') || name.includes('be')) return '#b59d7d'
  if (name.includes('nâu') || name.includes('brown')) return '#7b5337'
  if (name.includes('xám đậm') || name.includes('ghi đậm')) return '#555555'
  if (name.includes('xám nhạt') || name.includes('cát nhạt')) return '#d6d6d6'
  if (name.includes('xám') || name.includes('grey') || name.includes('gray') || name.includes('ghi')) return '#8c8c8c'
  if (name.includes('đỏ') || name.includes('red') || name.includes('đô')) return '#a32020'
  if (name.includes('vàng') || name.includes('yellow')) return '#d4af37'
  if (name.includes('cam') || name.includes('orange')) return '#d35400'
  if (name.includes('phối')) return '#333333'

  return '#777777'
}

const SIZE_SORT_ORDER = [
  'XS', 'S', 'M', 'L', 'XL', 'XXL', '3XL',
  '28', '29', '30', '31', '32', '33', '34', '35', '36',
]

export default function DanhMucPage({ search = '' }) {
  const params = useMemo(() => new URLSearchParams(search), [search])

  const initialNhom = params.get('nhom') || ''
  const initialDanhMuc = params.get('danhMuc') || ''
  const isSaleOnly = params.get('sale') === 'true'

  const defaultGroupKey = useMemo(() => {
    if (initialNhom && DANH_MUC_GROUPS[initialNhom]) return initialNhom
    if (initialDanhMuc) {
      const g = findGroupByCategoryId(initialDanhMuc)
      if (g) return g.key
    }
    return ''
  }, [initialNhom, initialDanhMuc])

  const [activeGroupKey, setActiveGroupKey] = useState(defaultGroupKey)
  const [selectedSubCatId, setSelectedSubCatId] = useState(initialDanhMuc)
  const [selectedSize, setSelectedSize] = useState('')
  const [sortOption, setSortOption] = useState('default')

  const [products, setProducts] = useState([])
  const [variantPrices, setVariantPrices] = useState({})
  const [productColors, setProductColors] = useState({})
  const [productSizes, setProductSizes] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const nextParams = new URLSearchParams(window.location.search)
    const nhom = nextParams.get('nhom') || ''
    const dm = nextParams.get('danhMuc') || ''

    if (nhom && DANH_MUC_GROUPS[nhom]) {
      setActiveGroupKey(nhom)
    } else if (dm) {
      const found = findGroupByCategoryId(dm)
      if (found) setActiveGroupKey(found.key)
    } else {
      setActiveGroupKey('')
    }
    setSelectedSubCatId(dm)
    setSelectedSize('')
  }, [search])

  const fetchProductsData = () => {
    setLoading(true)
    setError('')

    Promise.all([
      api.get('/san-pham'),
      api.get('/chi-tiet-san-pham').catch(() => ({ data: [] })),
    ])
      .then(([spRes, ctRes]) => {
        const rawProducts = Array.isArray(spRes.data)
          ? spRes.data.filter((p) => p.tinhTrang === 'DANG_BAN')
          : []
        setProducts(rawProducts)

        const vars = ctRes?.data || []
        const priceMap = {}
        const colorMap = {}
        const sizeMap = {}

        vars.forEach((v) => {
          if (!v.maSanPham) return

          const current = priceMap[v.maSanPham]
          const donGia = v.donGia ? Number(v.donGia) : null
          const giaGoc = v.giaGoc ? Number(v.giaGoc) : null
          const phanTramGiam = v.phanTramGiam ? Number(v.phanTramGiam) : 0
          const coKhuyenMai = Boolean(v.coKhuyenMai) || phanTramGiam > 0 || (giaGoc > donGia)
          const tenKhuyenMai = v.tenKhuyenMai || ''

          if (donGia != null) {
            if (!current || donGia < current.donGia) {
              priceMap[v.maSanPham] = {
                donGia,
                giaGoc,
                phanTramGiam,
                coKhuyenMai,
                tenKhuyenMai,
              }
            }
          }

          if (v.tenMau) {
            if (!colorMap[v.maSanPham]) colorMap[v.maSanPham] = []
            if (!colorMap[v.maSanPham].some((c) => c.name === v.tenMau)) {
              colorMap[v.maSanPham].push({
                name: v.tenMau,
                hex: resolveColorHex(v.tenMau),
              })
            }
          }

          if (v.tenKichThuoc) {
            if (!sizeMap[v.maSanPham]) sizeMap[v.maSanPham] = new Set()
            sizeMap[v.maSanPham].add(v.tenKichThuoc.trim())
          }
        })

        setVariantPrices(priceMap)
        setProductColors(colorMap)
        setProductSizes(sizeMap)
        setLoading(false)
      })
      .catch((err) => {
        setError(err.message || 'Không thể kết nối đến máy chủ.')
        setLoading(false)
      })
  }

  useEffect(() => {
    fetchProductsData()
  }, [])

  const currentGroup = activeGroupKey ? DANH_MUC_GROUPS[activeGroupKey] : null
  const currentSubCat = selectedSubCatId ? findSubCategoryById(selectedSubCatId) : null

  const categorySizes = useMemo(() => {
    const sizeSet = new Set()
    products.forEach((p) => {
      let matchCat = true
      if (selectedSubCatId) {
        matchCat = String(p.maDanhMuc) === String(selectedSubCatId)
      } else if (currentGroup) {
        matchCat = currentGroup.categoryIds.includes(String(p.maDanhMuc))
      }

      if (matchCat && productSizes[p.maSanPham]) {
        productSizes[p.maSanPham].forEach((s) => sizeSet.add(s))
      }
    })

    const sorted = Array.from(sizeSet).sort((a, b) => {
      const idxA = SIZE_SORT_ORDER.indexOf(a)
      const idxB = SIZE_SORT_ORDER.indexOf(b)
      if (idxA !== -1 && idxB !== -1) return idxA - idxB
      if (idxA !== -1) return -1
      if (idxB !== -1) return 1
      return a.localeCompare(b, undefined, { numeric: true })
    })

    return sorted
  }, [products, productSizes, selectedSubCatId, currentGroup])

  const filteredProducts = useMemo(() => {
    let list = products.filter((product) => {
      const pInfo = variantPrices[product.maSanPham]

      if (isSaleOnly) {
        const isPromo = Boolean(
          pInfo?.coKhuyenMai ||
          pInfo?.phanTramGiam > 0 ||
          (pInfo?.giaGoc && pInfo.giaGoc > pInfo.donGia)
        )
        if (!isPromo) return false
      }

      if (selectedSubCatId) {
        if (String(product.maDanhMuc) !== String(selectedSubCatId)) return false
      } else if (currentGroup) {
        if (!currentGroup.categoryIds.includes(String(product.maDanhMuc))) return false
      }

      if (selectedSize) {
        const pSizes = productSizes[product.maSanPham]
        if (!pSizes || !pSizes.has(selectedSize)) return false
      }

      return true
    })

    if (sortOption === 'price-asc') {
      list.sort(
        (a, b) =>
          (variantPrices[a.maSanPham]?.donGia || 0) -
          (variantPrices[b.maSanPham]?.donGia || 0)
      )
    } else if (sortOption === 'price-desc') {
      list.sort(
        (a, b) =>
          (variantPrices[b.maSanPham]?.donGia || 0) -
          (variantPrices[a.maSanPham]?.donGia || 0)
      )
    } else if (sortOption === 'discount') {
      list.sort(
        (a, b) =>
          (variantPrices[b.maSanPham]?.phanTramGiam || 0) -
          (variantPrices[a.maSanPham]?.phanTramGiam || 0)
      )
    } else if (sortOption === 'newest') {
      list.sort((a, b) => b.maSanPham - a.maSanPham)
    }

    return list
  }, [products, isSaleOnly, selectedSubCatId, currentGroup, selectedSize, sortOption, variantPrices, productSizes])

  let pageHeading = 'DANH MỤC SẢN PHẨM'

  if (isSaleOnly) {
    pageHeading = 'DANH MỤC SALE'
  } else if (currentSubCat) {
    pageHeading = currentSubCat.fullName || currentSubCat.name.toUpperCase()
  } else if (currentGroup) {
    pageHeading = currentGroup.title
  }

  return (
    <div className="owen-catalog-page">
      <nav className="owen-breadcrumb" aria-label="Đường dẫn">
        <ClientLink href="/">Trang chủ</ClientLink>
        <span className="owen-sep">/</span>

        {isSaleOnly ? (
          <span className="owen-breadcrumb-curr">Danh mục Sale</span>
        ) : currentSubCat ? (
          <>
            <ClientLink href={`/danh-muc?nhom=${currentSubCat.groupKey}`}>
              {currentSubCat.groupName}
            </ClientLink>
            <span className="owen-sep">/</span>
            <span className="owen-breadcrumb-curr">{currentSubCat.name}</span>
          </>
        ) : currentGroup ? (
          <span className="owen-breadcrumb-curr">{currentGroup.name}</span>
        ) : (
          <span className="owen-breadcrumb-curr">Danh mục</span>
        )}
      </nav>

      <div className="owen-catalog-header">
        <h1 className="owen-catalog-title">{pageHeading}</h1>

        <div className="owen-toolbar">
          {categorySizes.length > 0 && (
            <div className="owen-size-bar">
              <span className="owen-size-bar-label">Kích cỡ:</span>
              <div className="owen-size-list">
                <button
                  type="button"
                  className={`owen-size-btn ${!selectedSize ? 'active' : ''}`}
                  onClick={() => setSelectedSize('')}
                >
                  Tất cả
                </button>
                {categorySizes.map((size) => (
                  <button
                    key={size}
                    type="button"
                    className={`owen-size-btn ${selectedSize === size ? 'active' : ''}`}
                    onClick={() => setSelectedSize(selectedSize === size ? '' : size)}
                  >
                    {size}
                  </button>
                ))}
              </div>
            </div>
          )}

          <div className="owen-toolbar-right">
            <span className="owen-product-count">
              {filteredProducts.length} sản phẩm
            </span>

            <div className="owen-sort-wrap">
              <label htmlFor="owen-sort-select" className="owen-sort-label">Sắp xếp:</label>
              <select
                id="owen-sort-select"
                className="owen-sort-select"
                value={sortOption}
                onChange={(e) => setSortOption(e.target.value)}
              >
                <option value="default">Mới nhất</option>
                {isSaleOnly && <option value="discount">Giảm giá nhiều nhất</option>}
                <option value="price-asc">Giá tăng dần</option>
                <option value="price-desc">Giá giảm dần</option>
              </select>
            </div>
          </div>
        </div>
      </div>

      {loading && (
        <div className="owen-catalog-state">
          <p>Đang tải danh sách sản phẩm…</p>
        </div>
      )}

      {error && !loading && (
        <div className="owen-catalog-state owen-catalog-error">
          <h2>Không thể kết nối đến máy chủ</h2>
          <p>{error}</p>
          <button type="button" className="owen-btn-action" onClick={fetchProductsData}>
            Thử lại
          </button>
        </div>
      )}

      {!loading && !error && (
        filteredProducts.length > 0 ? (
          <div className="owen-product-grid">
            {filteredProducts.map((product) => {
              const pPrice = variantPrices[product.maSanPham]
              const currentPrice = pPrice?.donGia
              const originalPrice = pPrice?.giaGoc
              const discount = pPrice?.phanTramGiam
              const colors = productColors[product.maSanPham] || []

              return (
                <article className="owen-product-card" key={product.maSanPham}>
                  <ClientLink href={`/san-pham/${product.maSanPham}`} className="owen-card-link">
                    <div className="owen-card-media">
                      <ProductImage
                        src={product.hinhAnh?.[0]}
                        name={product.tenSanPham}
                        loading="lazy"
                      />
                      {discount > 0 && (
                        <span className="owen-badge-sale">-{discount}%</span>
                      )}
                    </div>

                    <div className="owen-card-info">
                      {colors.length > 0 && (
                        <div className="owen-card-colors">
                          {colors.slice(0, 4).map((c, idx) => (
                            <span
                              key={idx}
                              className="owen-color-dot"
                              style={{ backgroundColor: c.hex }}
                              title={c.name}
                            />
                          ))}
                          {colors.length > 4 && (
                            <span className="owen-color-more">
                              +{colors.length - 4}
                            </span>
                          )}
                        </div>
                      )}

                      <h2 className="owen-card-name" title={product.tenSanPham}>
                        {product.tenSanPham}
                      </h2>

                      <div className="owen-card-pricing">
                        {currentPrice ? (
                          <>
                            <span className="owen-card-price">
                              {formatPrice(currentPrice)}
                            </span>
                            {originalPrice && originalPrice > currentPrice && (
                              <span className="owen-card-old-price">
                                {formatPrice(originalPrice)}
                              </span>
                            )}
                          </>
                        ) : (
                          <span className="owen-card-price">Xem giá chi tiết</span>
                        )}
                      </div>

                      {pPrice?.tenKhuyenMai && (
                        <p className="owen-card-promo-label">
                          {pPrice.tenKhuyenMai}
                        </p>
                      )}
                    </div>
                  </ClientLink>
                </article>
              )
            })}
          </div>
        ) : (
          <div className="owen-catalog-state">
            <h2>Chưa có sản phẩm phù hợp</h2>
            <p>Vui lòng thử chọn kích cỡ khác hoặc quay lại sau.</p>
            {selectedSize && (
              <button
                type="button"
                className="owen-btn-action"
                onClick={() => setSelectedSize('')}
              >
                Xem tất cả kích cỡ
              </button>
            )}
          </div>
        )
      )}
    </div>
  )
}
