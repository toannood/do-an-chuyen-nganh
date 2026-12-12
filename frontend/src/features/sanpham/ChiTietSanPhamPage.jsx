import { useEffect, useRef, useState } from 'react'
import ClientLink from '../../components/ClientLink'
import { sanPhamApi } from './sanPhamApi'
import { gioHangApi } from '../giohang/gioHangApi'
import { useToast } from '../../context/ToastContext'
import { useAuth } from '../../context/AuthContext'
import ProductCard from '../../components/ProductCard'
import { getWishlist, toggleWishlistProduct } from './wishlistStorage'
import './ChiTietSanPhamPage.css'

function resolveColorHex(rawName) {
  const name = String(rawName || '').trim().toLocaleLowerCase('vi')
  if (!name) return '#9E9E9E'

  if (name.includes('kem') || name.includes('cream')) return '#F3EDE2'
  if (name.includes('trắng') || name.includes('white')) return '#FFFFFF'
  if (name.includes('đen') || name.includes('black')) return '#1A1A1A'
  if (name.includes('navy') || name.includes('xanh đen')) return '#1B2A4A'
  if (name.includes('xanh rêu') || name.includes('rêu')) return '#4B5320'
  if (name.includes('xanh dương') || name.includes('xanh biển') || name.includes('blue')) return '#2A52BE'
  if (name.includes('xám chì') || name.includes('xám đậm')) return '#4A4A4A'
  if (name.includes('xám') || name.includes('ghi') || name.includes('gray') || name.includes('grey')) return '#808080'
  if (name.includes('be') || name.includes('nâu nhạt') || name.includes('sand')) return '#E8DFD0'
  if (name.includes('nâu') || name.includes('brown')) return '#6B4423'
  if (name.includes('hồng') || name.includes('pink')) return '#F4C2C2'
  if (name.includes('vàng') || name.includes('yellow')) return '#E5B80B'

  return '#9E9E9E'
}

function toProductCardData(product, variants = []) {
  const availableVariants = variants.filter((variant) =>
    variant.tinhTrang === 'DANG_BAN' && Number(variant.soLuongTon) > 0
  )
  const cheapestVariant = [...availableVariants].sort((a, b) => Number(a.donGia) - Number(b.donGia))[0]
  const colors = [...new Map(availableVariants
    .filter((variant) => variant.tenMau)
    .map((variant) => [variant.maMau, { id: variant.maMau, name: variant.tenMau }])).values()]

  return {
    id: product.maSanPham,
    name: product.tenSanPham,
    img: product.hinhAnh?.[0] || '',
    price: cheapestVariant ? Number(cheapestVariant.donGia) : null,
    oldPrice: cheapestVariant?.giaGoc != null && Number(cheapestVariant.giaGoc) > Number(cheapestVariant.donGia)
      ? Number(cheapestVariant.giaGoc)
      : null,
    discount: Number(cheapestVariant?.phanTramGiam) || 0,
    sizes: [...new Set(availableVariants.map((variant) => variant.tenKichThuoc).filter(Boolean))],
    sizeIds: Object.fromEntries(availableVariants.map((variant) => [variant.tenKichThuoc, variant.maKichThuoc])),
    variants: availableVariants,
    colors: colors.map((color) => ({ ...color, hex: resolveColorHex(color.name) })),
  }
}

const DESCRIPTION_HEADINGS = [
  'THÔNG TIN SẢN PHẨM:',
  'SMART FABRIC:',
  'FORM SMART:',
  'SMART FIT:',
  'SMART CHOICE:',
  'Smart Fabric:',
  'Form Smart:',
  'Smart Fit:',
  'Smart Choice:',
  'Chất liệu:',
  'Màu sắc:',
  'Phom dáng:',
  'Size:',
  'Xuất xứ:',
  'Tính năng nổi bật:',
  'Mix:',
  'Hướng dẫn sử dụng:',
  'Lưu ý nhỏ:',
  'CHÍNH SÁCH ĐỔI:',
]

function formatDescription(rawDescription) {
  let text = String(rawDescription || '').replace(/\r\n?/g, '\n').trim()
  if (!text) return { description: [], care: [], policy: [] }

  const headingPattern = DESCRIPTION_HEADINGS
    .map((heading) => heading.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'))
    .join('|')
  text = text
    .replace(/\s*📍\s*/g, '\n')
    .replace(/\s*📌\s*/g, '\n')
    .replace(new RegExp(`\\s*(${headingPattern})`, 'gi'), '\n$1')
    .replace(/([+•])\s*/g, '\n$1 ')
    .replace(/\n[ \t]+/g, '\n')
    .replace(/\n{3,}/g, '\n\n')
    .trim()

  const result = { description: [], care: [], policy: [] }
  let section = 'description'

  text.split(/\n+/).map((line) => line.trim()).filter(Boolean).forEach((line, index) => {
    const heading = DESCRIPTION_HEADINGS.find((item) =>
      line.toLocaleLowerCase('vi').startsWith(item.toLocaleLowerCase('vi'))
    )
    const isBullet = /^[+•-]\s*/.test(line)
    const content = line.replace(/^[+•-]\s*/, '').trim()
    const headingText = heading ? line.slice(0, heading.length).replace(/:$/, '') : null

    if (headingText?.toLocaleLowerCase('vi') === 'hướng dẫn sử dụng' || headingText?.toLocaleLowerCase('vi') === 'lưu ý nhỏ') {
      section = 'care'
      result.care.push({ id: `${index}-${line.slice(0, 20)}`, heading: headingText, content: line.slice(heading.length).trim(), isBullet: false })
      return
    }
    if (headingText?.toLocaleLowerCase('vi') === 'chính sách đổi') {
      section = 'policy'
      const content = line.slice(heading.length).trim()
      if (content) {
        result.policy.push({ id: `${index}-${line.slice(0, 20)}`, heading: null, content, isBullet: false })
      }
      return
    }

    result[section].push({
      id: `${index}-${line.slice(0, 20)}`,
      heading: headingText,
      content: heading ? line.slice(heading.length).trim() : content,
      isBullet,
    })
  })

  return result
}

export default function ChiTietSanPhamPage({ id }) {
  const { showToast } = useToast()
  const { user, isAuthenticated } = useAuth()
  const [product, setProduct] = useState(null)
  const [variants, setVariants] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [selectedImageIndex, setSelectedImageIndex] = useState(0)
  const [selectedColorId, setSelectedColorId] = useState(null)
  const [selectedSizeId, setSelectedSizeId] = useState(null)
  const [quantityInput, setQuantityInput] = useState('1')
  const parsedQuantity = Number.parseInt(quantityInput, 10)
  const quantity = Number.isFinite(parsedQuantity) && parsedQuantity >= 1 ? parsedQuantity : 1
  const [isWishlist, setIsWishlist] = useState(false)
  const [showSizeGuide, setShowSizeGuide] = useState(false)
  const [openAccordion, setOpenAccordion] = useState('mota')
  const [recommendedProducts, setRecommendedProducts] = useState([])
  const [recentlyViewedProducts, setRecentlyViewedProducts] = useState([])
  const [recentProductsOffset, setRecentProductsOffset] = useState(0)
  const [recentProductsAtEnd, setRecentProductsAtEnd] = useState(false)
  const recentProductsViewportRef = useRef(null)

  const moveRecentProducts = (direction) => {
    const viewport = recentProductsViewportRef.current
    const card = viewport?.querySelector('.owen-pdp-product-card')
    if (!viewport || !card) return
    const gap = Number.parseFloat(window.getComputedStyle(viewport.firstElementChild).gap) || 0
    viewport.scrollBy({ left: direction * (card.getBoundingClientRect().width + gap), behavior: 'smooth' })
  }

  useEffect(() => {
    setRecentProductsOffset(0)
    const viewport = recentProductsViewportRef.current
    if (!viewport) return undefined
    viewport.scrollLeft = 0
    const frame = window.requestAnimationFrame(() => {
      setRecentProductsAtEnd(viewport.scrollWidth <= viewport.clientWidth + 2)
    })
    return () => window.cancelAnimationFrame(frame)
  }, [recentlyViewedProducts])

  useEffect(() => {
    const syncWishlist = () => {
      const wishlist = getWishlist(user)
      setIsWishlist(wishlist.some((item) => String(item.maSanPham ?? item.id) === String(id)))
    }
    syncWishlist()
    window.addEventListener('torano:wishlist-updated', syncWishlist)
    window.addEventListener('storage', syncWishlist)
    return () => {
      window.removeEventListener('torano:wishlist-updated', syncWishlist)
      window.removeEventListener('storage', syncWishlist)
    }
  }, [id, user])

  useEffect(() => {
    const imageCount = Array.isArray(product?.hinhAnh)
      ? product.hinhAnh.filter(Boolean).length
      : 0
    if (loading || imageCount < 2) return undefined

    const timer = window.setInterval(() => {
      setSelectedImageIndex((current) => (current + 1) % imageCount)
    }, 4000)

    return () => window.clearInterval(timer)
  }, [loading, product])

  useEffect(() => {
    if (loading || !product || String(product.maSanPham) !== String(id)) return undefined

    let cancelled = false
    const storageKey = 'torano-recently-viewed'
    let previousIds = []
    try {
      const savedIds = JSON.parse(localStorage.getItem(storageKey) || '[]')
      if (Array.isArray(savedIds)) previousIds = savedIds.map(String)
    } catch {}

    const currentId = String(product.maSanPham)
    const recentIds = [currentId, ...previousIds.filter((savedId) => savedId !== currentId)].slice(0, 12)
    try {
      localStorage.setItem(storageKey, JSON.stringify(recentIds))
    } catch {}

    Promise.all([sanPhamApi.getAll(), sanPhamApi.getAllChiTiet()]).then(([productsResponse, variantsResponse]) => {
      if (cancelled) return
      const allProducts = (productsResponse?.data || []).filter((item) => item.tinhTrang === 'DANG_BAN')
      const variantsByProduct = new Map()
      for (const variant of variantsResponse?.data || []) {
        const key = String(variant.maSanPham)
        const productVariants = variantsByProduct.get(key) || []
        productVariants.push(variant)
        variantsByProduct.set(key, productVariants)
      }
      const cardDataById = new Map(allProducts.map((item) => [
        String(item.maSanPham),
        toProductCardData(item, variantsByProduct.get(String(item.maSanPham)) || []),
      ]))
      setRecommendedProducts(allProducts
        .filter((item) => String(item.maSanPham) !== currentId && String(item.maDanhMuc) === String(product.maDanhMuc))
        .slice(0, 8)
        .map((item) => cardDataById.get(String(item.maSanPham))))
      setRecentlyViewedProducts(recentIds
        .slice(1)
        .map((recentId) => cardDataById.get(recentId))
        .filter(Boolean)
        .slice(0, 8))
    }).catch(() => {
      if (!cancelled) {
        setRecommendedProducts([])
        setRecentlyViewedProducts([])
      }
    })

    return () => { cancelled = true }
  }, [id, loading, product?.maSanPham, product?.maDanhMuc])

  const fetchProductAndVariants = async () => {
    setLoading(true)
    setError('')
    try {
      const [productRes, variantsRes] = await Promise.all([
        sanPhamApi.getById(id),
        sanPhamApi.getVariantsByProductId(id)
      ])
      const prodData = productRes?.data
      const varsData = variantsRes?.data || []
      const activeVariants = varsData.filter((variant) => variant.tinhTrang === 'DANG_BAN')
      setProduct(prodData)
      setVariants(activeVariants)

      if (activeVariants.length > 0) {
        const params = new URLSearchParams(window.location.search)
        const requestedColorId = params.get('maMau')
        const requestedSizeId = params.get('maKichThuoc')
        const requestedColorName = params.get('tenMau')
        const requestedSizeName = params.get('tenKichThuoc')
        const hasRequestedSize = Boolean(requestedSizeId || requestedSizeName)
        const colorMatches = (variant) =>
          (requestedColorId && String(variant.maMau) === requestedColorId) ||
          (requestedColorName && variant.tenMau === requestedColorName)
        const sizeMatches = (variant) =>
          (requestedSizeId && String(variant.maKichThuoc) === requestedSizeId) ||
          (requestedSizeName && variant.tenKichThuoc === requestedSizeName)
        const isAvailable = (variant) => Number(variant.soLuongTon) > 0
        const exactVariant = activeVariants.find((variant) => colorMatches(variant) && sizeMatches(variant))
        const colorInStockVariant = activeVariants.find((variant) => colorMatches(variant) && isAvailable(variant))
        const colorVariant = activeVariants.find(colorMatches)
        const firstInStockVariant = activeVariants.find(isAvailable)
        const initialVariant = exactVariant || colorInStockVariant || colorVariant || firstInStockVariant || activeVariants[0]
        const variantsOfInitialColor = activeVariants.filter((variant) => variant.maMau === initialVariant.maMau)
        const matchingSize = hasRequestedSize
          ? variantsOfInitialColor.find(sizeMatches)
          : variantsOfInitialColor.find(isAvailable)
        setSelectedColorId(initialVariant.maMau)
        setSelectedSizeId(matchingSize?.maKichThuoc || initialVariant.maKichThuoc)
      }
    } catch (err) {
      setError(err.message || 'Không thể tải thông tin sản phẩm')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchProductAndVariants()
    const handleStockUpdate = () => {
      fetchProductAndVariants()
    }
    window.addEventListener('torano:stock-updated', handleStockUpdate)
    window.addEventListener('popstate', handleStockUpdate)
    window.addEventListener('focus', handleStockUpdate)
    return () => {
      window.removeEventListener('torano:stock-updated', handleStockUpdate)
      window.removeEventListener('popstate', handleStockUpdate)
      window.removeEventListener('focus', handleStockUpdate)
    }
  }, [id])

  if (loading) {
    return (
      <div className="owen-pdp-page">
        <div className="owen-pdp-breadcrumb">
          <ClientLink href="/">TRANG CHỦ</ClientLink>
          <span>&gt;</span>
          <span>Chi tiết sản phẩm</span>
        </div>
        <div className="owen-cart-skeleton-wrap">
          <div className="owen-skeleton-line title" />
          <div className="owen-skeleton-grid">
            <div className="owen-skeleton-box main" />
            <div className="owen-skeleton-box side" />
          </div>
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <div className="owen-pdp-page">
        <div className="owen-pdp-breadcrumb">
          <ClientLink href="/">TRANG CHỦ</ClientLink>
          <span>&gt;</span>
          <span>Chi tiết sản phẩm</span>
        </div>
        <div className="owen-cart-error-card">
          <h2 className="owen-error-title">LỖI TẢI THÔNG TIN SẢN PHẨM</h2>
          <p className="owen-error-desc">{error}</p>
          <button type="button" className="owen-error-btn" onClick={fetchProductAndVariants}>
            THỬ LẠI
          </button>
        </div>
      </div>
    )
  }

  if (!product || product.tinhTrang !== 'DANG_BAN') {
    return (
      <div className="owen-pdp-page">
        <div className="owen-pdp-breadcrumb">
          <ClientLink href="/">TRANG CHỦ</ClientLink>
          <span>&gt;</span>
          <span>Chi tiết sản phẩm</span>
        </div>
        <div className="owen-cart-error-card">
          <h2 className="owen-error-title">SẢN PHẨM KHÔNG CÒN ĐƯỢC BÁN</h2>
          <p className="owen-error-desc">Mời bạn khám phá các bộ sưu tập khác tại TORANO.</p>
          <ClientLink className="owen-error-btn" href="/san-pham">
            XEM SẢN PHẨM KHÁC
          </ClientLink>
        </div>
      </div>
    )
  }

  const rawImages = Array.isArray(product.hinhAnh) ? product.hinhAnh.filter(Boolean) : []
  const images = rawImages.length > 0 ? rawImages : ['https://via.placeholder.com/600x800?text=Torano']

  const uniqueColors = Array.from(
    new Map(
      variants.filter((v) => v.tinhTrang === 'DANG_BAN').map((v) => [v.maMau, { id: v.maMau, name: v.tenMau }])
    ).values()
  )

  const activeColor = uniqueColors.find((c) => c.id === selectedColorId) || uniqueColors[0]
  const descriptionSections = formatDescription(product.moTa)
  const descriptionItems = descriptionSections.description
  const renderDescriptionItems = (items) => (
    items.map((item) => (
      <div className={`owen-description-line${item.isBullet ? ' is-bullet' : ''}`} key={item.id}>
        {item.heading && <strong className="owen-description-heading">{item.heading}</strong>}
        {item.isBullet && <span className="owen-description-bullet" aria-hidden="true">•</span>}
        {item.content && <span>{item.content}</span>}
      </div>
    ))
  )

  const sizesForColor = variants.filter((v) => v.maMau === activeColor?.id)
  const uniqueSizes = Array.from(
    new Map(
      sizesForColor.map((v) => [v.maKichThuoc, { id: v.maKichThuoc, name: v.tenKichThuoc, stock: v.soLuongTon }])
    ).values()
  )

  const selectedVariant = variants.find(
    (v) => v.maMau === activeColor?.id && v.maKichThuoc === selectedSizeId
  ) || sizesForColor[0] || variants[0]

  const hasPromotion = Boolean(selectedVariant?.coKhuyenMai && selectedVariant?.phanTramGiam > 0)
  const currentPrice = Number(selectedVariant?.donGia ?? 0)
  const originalPrice = Number(selectedVariant?.giaGoc ?? (hasPromotion ? Math.round(currentPrice / (1 - selectedVariant.phanTramGiam / 100)) : currentPrice))
  const discountPercent = selectedVariant?.phanTramGiam ? Math.round(Number(selectedVariant.phanTramGiam)) : 0
  const availableStock = selectedVariant?.soLuongTon ?? 0
  const isOutOfStock = availableStock <= 0

  const handleSelectColor = (colorId) => {
    setSelectedColorId(colorId)
    setQuantityInput('1')
    const availableInNewColor = variants.filter((v) => v.maMau === colorId)
    if (availableInNewColor.length > 0) {
      const matchSameSizeInStock = availableInNewColor.find(
        (v) => v.maKichThuoc === selectedSizeId && Number(v.soLuongTon) > 0
      )
      const firstInStock = availableInNewColor.find((v) => Number(v.soLuongTon) > 0)
      const matchSameSize = availableInNewColor.find((v) => v.maKichThuoc === selectedSizeId)
      const targetVariant = matchSameSizeInStock || firstInStock || matchSameSize || availableInNewColor[0]
      setSelectedSizeId(targetVariant.maKichThuoc)
    }
  }

  const handleSelectSize = (sizeId) => {
    setSelectedSizeId(sizeId)
    setQuantityInput('1')
  }

  const handleQuantityChange = (delta) => {
    const base = Number.isFinite(parsedQuantity) && parsedQuantity >= 1 ? parsedQuantity : 1
    const maxAllowed = availableStock > 0 ? availableStock : 1
    const next = Math.min(maxAllowed, Math.max(1, base + delta))
    setQuantityInput(String(next))
  }

  const handleQuantityInputChange = (event) => {
    const digits = event.target.value.replace(/\D/g, '')
    if (digits === '') {
      setQuantityInput('')
      return
    }
    const parsed = Number.parseInt(digits, 10)
    setQuantityInput(String(parsed))
  }

  const handleQuantityBlur = () => {
    if (!Number.isFinite(parsedQuantity) || parsedQuantity < 1) {
      setQuantityInput('1')
      return
    }
    setQuantityInput(String(parsedQuantity))
  }

  const handleAddToCart = async () => {
    if (!isAuthenticated || !(user?.maTaiKhoan || user?.id)) {
      showToast('Vui lòng đăng nhập để thêm sản phẩm vào giỏ hàng', 'warning')
      return
    }
    if (!selectedVariant) {
      showToast('Vui lòng chọn màu sắc và kích cỡ')
      return
    }
    if (isOutOfStock) {
      showToast('Sản phẩm với biến thể này hiện đã hết hàng')
      return
    }
    if (!Number.isFinite(parsedQuantity) || parsedQuantity < 1) {
      showToast('Vui lòng nhập số lượng tối thiểu là 1', 'warning')
      setQuantityInput('1')
      return
    }
    if (parsedQuantity > availableStock) {
      showToast('Không đủ số lượng tồn kho', 'warning')
      return
    }

    try {
      const maTaiKhoan = isAuthenticated ? (user?.maTaiKhoan || user?.id || null) : null

      const res = await gioHangApi.themSanPham(maTaiKhoan, {
        chiTietSanPhamId: selectedVariant.id,
        soLuong: parsedQuantity
      })
      const updatedCart = res?.data || {}
      const totalCount = updatedCart.tongSoLuong ?? (updatedCart.items ? updatedCart.items.reduce((acc, curr) => acc + (curr.soLuong || 0), 0) : parsedQuantity)
      window.dispatchEvent(new CustomEvent('torano:cart-updated', {
        detail: { count: totalCount, items: updatedCart.items || [] }
      }))

      showToast('Đã thêm sản phẩm vào giỏ hàng thành công!')
    } catch (err) {
      showToast(err.message || 'Không thể thêm vào giỏ hàng')
    }
  }

  const handleBuyNow = () => {
    if (!isAuthenticated) {
      showToast('Bạn cần đăng nhập để có thể mua hàng', 'warning')
      return
    }
    if (!selectedVariant) {
      showToast('Vui lòng chọn màu sắc và kích cỡ')
      return
    }
    if (isOutOfStock) {
      showToast('Sản phẩm với biến thể này hiện đã hết hàng')
      return
    }
    if (!Number.isFinite(parsedQuantity) || parsedQuantity < 1) {
      showToast('Vui lòng nhập số lượng tối thiểu là 1', 'warning')
      setQuantityInput('1')
      return
    }
    if (parsedQuantity > availableStock) {
      showToast('Không đủ số lượng tồn kho', 'warning')
      return
    }

    const directItem = {
      id: `direct-${Date.now()}`,
      chiTietSanPhamId: selectedVariant.id,
      maSp: `SP-${product.maSanPham}`,
      tenSp: product.tenSanPham,
      hinhAnh: images[selectedImageIndex] || images[0],
      mauSac: activeColor?.name || '',
      mauSacHex: resolveColorHex(activeColor?.name),
      kichThuoc: selectedVariant.tenKichThuoc,
      donGia: currentPrice,
      soLuong: parsedQuantity,
      tonKho: availableStock,
      selected: true
    }

    sessionStorage.setItem('torano_checkout_order', JSON.stringify({
      fromCart: false,
      items: [directItem]
    }))

    window.history.pushState({}, '', '/thanh-toan')
    window.dispatchEvent(new PopStateEvent('popstate'))
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  return (
    <div className="owen-pdp-page">
      <nav className="owen-pdp-breadcrumb" aria-label="Đường dẫn">
        <ClientLink href="/">TRANG CHỦ</ClientLink>
        <span>&gt;</span>
        <ClientLink href="/san-pham">{product.tenDanhMuc || 'SẢN PHẨM'}</ClientLink>
        <span>&gt;</span>
        <span className="owen-pdp-breadcrumb-active">{product.tenSanPham}</span>
      </nav>

      <div className="owen-pdp-layout">
        <div className="owen-gallery">
          {images.length > 1 && (
            <div className="owen-gallery-thumbs" aria-label="Danh sách ảnh">
              {images.map((src, index) => (
                <button
                  type="button"
                  key={`thumb-${index}`}
                  className={`owen-thumb-btn ${selectedImageIndex === index ? 'active' : ''}`}
                  onClick={() => setSelectedImageIndex(index)}
                  aria-label={`Xem ảnh ${index + 1}`}
                >
                  <img src={src} alt={`Thumbnail ${index + 1}`} className="owen-thumb-img" />
                </button>
              ))}
            </div>
          )}

          <div className="owen-gallery-main">
            <img
              src={images[selectedImageIndex] || images[0]}
              alt={product.tenSanPham}
              className="owen-main-img"
            />
          </div>
        </div>

        <div className="owen-pdp-info">
          <div className="owen-pdp-header-row">
            <h1 className="owen-pdp-title">
              {product.tenSanPham}
            </h1>
            <button
              type="button"
              className={`owen-wishlist-toggle ${isWishlist ? 'active' : ''}`}
              onClick={() => {
                const { added } = toggleWishlistProduct(user, product)
                setIsWishlist(added)
                showToast(added ? 'Đã thêm vào danh sách yêu thích' : 'Đã xóa khỏi yêu thích')
              }}
              aria-label="Yêu thích sản phẩm"
            >
              {isWishlist ? '♥' : '♡'}
            </button>
          </div>

          <div className="owen-pdp-sku">
            MÃ SP: SP00{product.maSanPham}
          </div>

          <div className="owen-pdp-prices">
            <span className="owen-pdp-price-current">
              {selectedVariant ? `${currentPrice.toLocaleString('vi-VN')} đ` : 'Chưa có giá'}
            </span>
            {hasPromotion && (
              <>
                <span className="owen-pdp-price-old">
                  {originalPrice.toLocaleString('vi-VN')} đ
                </span>
                <span className="owen-pdp-price-badge">
                  -{discountPercent}%
                </span>
              </>
            )}
          </div>

          <div className="owen-pdp-divider" />

          {uniqueColors.length > 0 && (
            <div className="owen-attr-block">
              <div className="owen-attr-title-row">
                <div className="owen-attr-label">
                  Màu sắc: <span>{activeColor?.name}</span>
                </div>
              </div>
              <div className="owen-swatch-list">
                {uniqueColors.map((color) => {
                  const hex = resolveColorHex(color.name)
                  const isActive = activeColor?.id === color.id
                  return (
                    <button
                      type="button"
                      key={`color-${color.id}`}
                      className={`owen-color-swatch-btn ${isActive ? 'active' : ''}`}
                      style={{ backgroundColor: hex }}
                      onClick={() => handleSelectColor(color.id)}
                      title={color.name}
                      aria-label={`Chọn màu ${color.name}`}
                    />
                  )
                })}
              </div>
            </div>
          )}

          {uniqueSizes.length > 0 && (
            <div className="owen-attr-block">
              <div className="owen-attr-title-row">
                <div className="owen-attr-label">
                  Kích cỡ:
                </div>
                <button
                  type="button"
                  className="owen-size-guide-link"
                  onClick={() => setShowSizeGuide(true)}
                >
                  Hướng dẫn chọn size
                </button>
              </div>
              <div className="owen-size-pill-list">
                {uniqueSizes.map((size) => {
                  const isSelected = selectedSizeId === size.id
                  const outOfStock = size.stock <= 0
                  return (
                    <button
                      type="button"
                      key={`size-${size.id}`}
                      className={`owen-size-pill-btn ${isSelected ? 'active' : ''} ${outOfStock ? 'out-of-stock' : ''}`.trim()}
                      aria-disabled={outOfStock}
                      onClick={() => handleSelectSize(size.id)}
                      title={outOfStock ? 'Hết hàng' : `Còn ${size.stock} sản phẩm`}
                    >
                      {size.name}
                    </button>
                  )
                })}
              </div>
              <div className="owen-stock-status">
                {isOutOfStock ? (
                  <span className="owen-stock-out">Hết hàng</span>
                ) : (
                  <span>Còn lại {availableStock} sản phẩm trong kho</span>
                )}
              </div>
            </div>
          )}

          <div className="owen-pdp-action-cluster">
            <div className="owen-qty-control">
              <button
                type="button"
                className="owen-qty-button"
                onClick={() => handleQuantityChange(-1)}
                disabled={quantity <= 1 || isOutOfStock}
                aria-label="Giảm số lượng"
              >
                -
              </button>
              <input
                type="text"
                inputMode="numeric"
                value={quantityInput}
                onChange={handleQuantityInputChange}
                onBlur={handleQuantityBlur}
                disabled={isOutOfStock}
                className="owen-qty-display"
                aria-label="Số lượng sản phẩm"
              />
              <button
                type="button"
                className="owen-qty-button"
                onClick={() => handleQuantityChange(1)}
                disabled={isOutOfStock || quantity >= availableStock}
                aria-label="Tăng số lượng"
              >
                +
              </button>
            </div>

            <button
              type="button"
              className="owen-btn-add-cart-primary"
              onClick={handleAddToCart}
              disabled={isOutOfStock}
            >
              Thêm vào giỏ hàng
            </button>
          </div>

          <button
            type="button"
            className="owen-btn-buy-now-prominent"
            onClick={handleBuyNow}
            disabled={isOutOfStock}
          >
            Mua ngay
          </button>

          <div className="owen-accordion-group">
            <div className="owen-accordion-card">
              <button
                type="button"
                className="owen-accordion-toggle"
                onClick={() => setOpenAccordion(openAccordion === 'mota' ? '' : 'mota')}
              >
                <span>MÔ TẢ SẢN PHẨM</span>
                <span className="owen-accordion-icon">{openAccordion === 'mota' ? '−' : '+'}</span>
              </button>
              {openAccordion === 'mota' && (
                <div className="owen-accordion-content">
                  {descriptionItems.length > 0 ? (
                    <div className="owen-product-description">
                      {renderDescriptionItems(descriptionItems)}
                    </div>
                  ) : (
                    <p className="owen-product-description-empty">Sản phẩm chưa có mô tả.</p>
                  )}
                </div>
              )}
            </div>

            {descriptionSections.care.length > 0 && <div className="owen-accordion-card">
              <button
                type="button"
                className="owen-accordion-toggle"
                onClick={() => setOpenAccordion(openAccordion === 'hd' ? '' : 'hd')}
              >
                <span>HƯỚNG DẪN SỬ DỤNG SẢN PHẨM</span>
                <span className="owen-accordion-icon">{openAccordion === 'hd' ? '−' : '+'}</span>
              </button>
              {openAccordion === 'hd' && (
                <div className="owen-accordion-content owen-product-description">
                  {renderDescriptionItems(descriptionSections.care)}
                </div>
              )}
            </div>}

            {descriptionSections.policy.length > 0 && <div className="owen-accordion-card">
              <button
                type="button"
                className="owen-accordion-toggle"
                onClick={() => setOpenAccordion(openAccordion === 'cs' ? '' : 'cs')}
              >
                <span>CHÍNH SÁCH ĐỔI HÀNG</span>
                <span className="owen-accordion-icon">{openAccordion === 'cs' ? '−' : '+'}</span>
              </button>
              {openAccordion === 'cs' && (
                <div className="owen-accordion-content owen-product-description">
                  {renderDescriptionItems(descriptionSections.policy)}
                </div>
              )}
            </div>}
          </div>
        </div>
      </div>

      {recommendedProducts.length > 0 && (
        <section className="owen-pdp-product-shelf" aria-labelledby="owen-related-products-title">
          <h2 id="owen-related-products-title">GỢI Ý SẢN PHẨM CÙNG DANH MỤC</h2>
          <div className="grid c4 owen-pdp-product-grid">
            {recommendedProducts.map((item) => (
              <div className="owen-pdp-product-card" key={item.id}>
                <ProductCard product={item} />
              </div>
            ))}
          </div>
        </section>
      )}

      {recentlyViewedProducts.length > 0 && (
        <section className="owen-pdp-product-shelf owen-recent-products-shelf" aria-labelledby="owen-recent-products-title">
          <div className="owen-pdp-shelf-heading-row">
            <h2 id="owen-recent-products-title">SẢN PHẨM BẠN ĐÃ XEM</h2>
            {recentlyViewedProducts.length > 1 && (
              <div className="owen-pdp-shelf-controls" aria-label="Điều hướng sản phẩm đã xem">
                <button type="button" aria-label="Sản phẩm đã xem trước" onClick={() => moveRecentProducts(-1)} disabled={recentProductsOffset === 0}>
                  <svg viewBox="0 0 24 24" aria-hidden="true"><path d="m14.5 5-7 7 7 7" /></svg>
                </button>
                <button type="button" aria-label="Sản phẩm đã xem tiếp theo" onClick={() => moveRecentProducts(1)} disabled={recentProductsAtEnd}>
                  <svg viewBox="0 0 24 24" aria-hidden="true"><path d="m9.5 5 7 7-7 7" /></svg>
                </button>
              </div>
            )}
          </div>
          <div
            className="owen-recent-products-viewport"
            ref={recentProductsViewportRef}
            onScroll={(event) => {
              const viewport = event.currentTarget
              const track = viewport.firstElementChild
              const card = track?.firstElementChild
              const gap = Number.parseFloat(window.getComputedStyle(track).gap) || 0
              setRecentProductsOffset(card ? Math.round(viewport.scrollLeft / (card.getBoundingClientRect().width + gap)) : 0)
              setRecentProductsAtEnd(viewport.scrollLeft + viewport.clientWidth >= viewport.scrollWidth - 2)
            }}
          >
            <div className="owen-recent-products-track">
              {recentlyViewedProducts.map((item) => (
                <div className="owen-pdp-product-card" key={item.id}>
                  <ProductCard product={item} />
                </div>
              ))}
            </div>
          </div>
        </section>
      )}

      {showSizeGuide && (
        <div className="owen-size-modal-backdrop" onClick={() => setShowSizeGuide(false)}>
          <div className="owen-size-modal" onClick={(e) => e.stopPropagation()}>
            <div className="owen-size-modal-head">
              <h3 className="owen-size-modal-title">
                BẢNG QUY ĐỔI KÍCH CỠ
              </h3>
              <button
                type="button"
                className="owen-size-modal-close"
                onClick={() => setShowSizeGuide(false)}
              >
                ✕
              </button>
            </div>
            <div className="owen-size-table-wrap">
              <table className="owen-size-table">
                <thead>
                  <tr>
                    <th>Size</th>
                    <th>Chiều cao (cm)</th>
                    <th>Cân nặng (kg)</th>
                    <th>Vòng ngực (cm)</th>
                  </tr>
                </thead>
                <tbody>
                  <tr>
                    <td>S / 38</td>
                    <td>155 - 165</td>
                    <td>50 - 58</td>
                    <td>86 - 90</td>
                  </tr>
                  <tr>
                    <td>M / 39</td>
                    <td>160 - 170</td>
                    <td>58 - 65</td>
                    <td>90 - 94</td>
                  </tr>
                  <tr>
                    <td>L / 40</td>
                    <td>168 - 175</td>
                    <td>65 - 72</td>
                    <td>94 - 98</td>
                  </tr>
                  <tr>
                    <td>XL / 41</td>
                    <td>173 - 180</td>
                    <td>72 - 80</td>
                    <td>98 - 104</td>
                  </tr>
                  <tr>
                    <td>XXL / 42</td>
                    <td>178 - 188</td>
                    <td>80 - 90</td>
                    <td>104 - 110</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
