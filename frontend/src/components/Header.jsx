import { useEffect, useState } from 'react'
import Icon from './Icon'
import ClientLink from './ClientLink'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { gioHangApi } from '../features/giohang/gioHangApi'
import { api } from '../services/api'

const navigation = [
  { label: 'DANH MỤC SALE', sale: true },
  { label: 'ÁO NAM', categories: [{ label: 'Áo Polo', id: 1 }, { label: 'Áo Thun', id: 3 }, { label: 'Áo Sơ Mi', id: 2 }, { label: 'Áo Khoác', id: 8 }] },
  { label: 'QUẦN NAM', categories: [{ label: 'Quần Âu', id: 4 }, { label: 'Quần Kaki', id: 5 }, { label: 'Quần Jeans', id: 6 }, { label: 'Quần Short', id: 7 }] },
  { label: 'PHỤ KIỆN', categories: [{ label: 'Thắt lưng', id: 9 }] },
  { label: 'TIN TỨC' },
]

function Header() {
  const { isAuthenticated, isAdmin } = useAuth()
  const { showToast } = useToast()
  const [menuOpen, setMenuOpen] = useState(false)
  const [search, setSearch] = useState('')
  const [cartCount, setCartCount] = useState(() => gioHangApi.getCartCount())
  const [categoryImages, setCategoryImages] = useState({})

  useEffect(() => {
    let active = true

    api.get('/san-pham').then(({ data }) => {
      if (!active) return

      const images = {}
      for (const product of data || []) {
        const categoryId = Number(product.maDanhMuc)
        if (images[categoryId]) continue

        let productImages = product.hinhAnh
        if (typeof productImages === 'string') {
          try { productImages = JSON.parse(productImages) } catch { productImages = [productImages] }
        }
        const image = Array.isArray(productImages) ? productImages[0] : productImages
        if (image) images[categoryId] = image
      }
      setCategoryImages(images)
    }).catch(() => {
      // Menu vẫn hiển thị bình thường nếu API chưa sẵn sàng.
    })

    return () => { active = false }
  }, [])

  useEffect(() => {
    gioHangApi.fetchCartCount().then((count) => {
      if (typeof count === 'number') {
        setCartCount(count)
      }
    })
  }, [isAuthenticated])

  useEffect(() => {
    const handleCartUpdate = (e) => {
      if (e.detail && typeof e.detail.count === 'number') {
        setCartCount(e.detail.count)
      } else {
        setCartCount(gioHangApi.getCartCount())
      }
    }
    window.addEventListener('torano:cart-updated', handleCartUpdate)
    return () => window.removeEventListener('torano:cart-updated', handleCartUpdate)
  }, [])

  const unavailable = (label) => showToast(`${label}: Chức năng chưa sẵn sàng`)
  const accountLabel = 'Tài khoản'

  const openAccount = () => {
    window.history.pushState({}, '', isAuthenticated ? '/tai-khoan' : '/dang-nhap')
    window.dispatchEvent(new PopStateEvent('popstate'))
  }

  const openCart = () => {
    window.history.pushState({}, '', '/gio-hang')
    window.dispatchEvent(new PopStateEvent('popstate'))
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const openAdmin = () => {
    window.history.pushState({}, '', '/admin/san-pham')
    window.dispatchEvent(new PopStateEvent('popstate'))
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  return (
    <>
      <div className="announce"><div className="marquee">{Array.from({ length: 4 }, (_, i) => <span key={i}>🚚 Freeship mọi đơn hàng　 •　 🔥 Voucher lớn - Sale giá độc quyền　 •　 🔥 Đổi trả hàng trong 7 ngày　 •　</span>)}</div></div>
      <header className="header">
        <div className="top"><div className="inner">
          <button className="burger" onClick={() => setMenuOpen(true)} aria-label="Mở danh mục"><Icon name="menu" /></button>
          <a className="logo" href="/" onClick={(event) => { event.preventDefault(); if (window.location.pathname !== '/') { window.history.pushState({}, '', '/'); window.dispatchEvent(new PopStateEvent('popstate')) } window.scrollTo({ top: 0, behavior: 'smooth' }) }}>TORANO</a>
          <form className="search" onSubmit={(event) => { event.preventDefault(); window.history.pushState({}, '', `/san-pham?q=${encodeURIComponent(search.trim())}`); window.dispatchEvent(new PopStateEvent('popstate')); window.scrollTo({ top: 0, behavior: 'smooth' }) }}><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Bạn đang tìm gì..." aria-label="Tìm kiếm sản phẩm" /><button type="submit" aria-label="Tìm kiếm"><Icon name="search" /></button></form>
          <div className="actions">
            {isAdmin && (
              <button
                type="button"
                className="hide-m"
                onClick={openAdmin}
                title="Truy cập Trang Quản Trị"
              >
                <Icon name="admin" />
                Quản trị
              </button>
            )}
            <button className="hide-m" onClick={() => unavailable('Cửa hàng')}><Icon name="store" />Cửa hàng</button>
            <button className="hide-m" onClick={openAccount}><Icon name="user" />{accountLabel}</button>
            <button onClick={openCart}><span className="cart-n"><Icon name="bag" /><b>{cartCount}</b></span>Giỏ hàng</button>
          </div>
        </div></div>
        <nav className="nav-row" aria-label="Danh mục chính"><ul className="nav"><li><ClientLink href="/san-pham">TẤT CẢ SẢN PHẨM</ClientLink></li>
          {navigation.map((item) => <li key={item.label} className={`${item.sale ? 'sale ' : ''}${item.categories ? 'has-mega' : ''}`} onClick={() => !item.categories && unavailable(item.label)}>{item.label}{item.sale && <span className="tag">−50%</span>}{item.categories && <><Icon name="chevron" /><div className="mega"><ul>{item.categories.map((category) => <li key={category.id} onClick={(event) => { event.stopPropagation(); unavailable(category.label) }}><div className="ph">{categoryImages[category.id] && <img src={categoryImages[category.id]} alt={category.label} loading="lazy" />}</div><span>{category.label}</span></li>)}</ul></div></>}</li>)}
        </ul></nav>
      </header>
      {menuOpen && <><button className="overlay on" aria-label="Đóng danh mục" onClick={() => setMenuOpen(false)} /><aside className="panel left on"><div className="panel-head">DANH MỤC <button onClick={() => setMenuOpen(false)} aria-label="Đóng"><Icon name="close" /></button></div><ul className="dm">
        {isAdmin && (
          <li>
            <a
              href="/admin/san-pham"
              onClick={(e) => {
                e.preventDefault()
                setMenuOpen(false)
                openAdmin()
              }}
              style={{
                padding: 16,
                fontWeight: 700,
                color: '#323232',
                display: 'block'
              }}
            >
              Trang Quản trị (Admin)
            </a>
          </li>
        )}
        <li><a href="/san-pham" onClick={() => setMenuOpen(false)} style={{ padding: 16 }}>Tất cả sản phẩm</a></li>{navigation.map((item) => <li key={item.label}><button onClick={() => unavailable(item.label)}>{item.label}</button>{item.categories?.map((category) => <button className="dm-sub" key={category.id} onClick={() => unavailable(category.label)}>{categoryImages[category.id] && <img src={categoryImages[category.id]} alt="" loading="lazy" />}— {category.label}</button>)}</li>)}</ul></aside></>}
    </>
  )
}

export default Header
