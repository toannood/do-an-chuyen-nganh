import Footer from '../components/Footer'
import Header from '../components/Header'
import Icon from '../components/Icon'
import ShopInteractions from '../components/ShopInteractions'
import { useToast } from '../context/ToastContext'

function MobileBottomNav() {
  const { showToast } = useToast()

  const openCart = () => {
    window.history.pushState({}, '', '/gio-hang')
    window.dispatchEvent(new PopStateEvent('popstate'))
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const goHome = () => {
    if (window.location.pathname !== '/') {
      window.history.pushState({}, '', '/')
      window.dispatchEvent(new PopStateEvent('popstate'))
    }
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  return (
    <nav className="mobile-bottom-nav" aria-label="Điều hướng nhanh">
      <button onClick={goHome}><Icon name="home"/><span>Trang chủ</span></button>
      <button onClick={() => showToast('Danh mục: Chức năng chưa sẵn sàng')}><Icon name="grid"/><span>Danh mục</span></button>
      <button onClick={() => showToast('Tìm kiếm: Chức năng chưa sẵn sàng')}><Icon name="search"/><span>Tìm kiếm</span></button>
      <button onClick={openCart}><Icon name="bag"/><span>Giỏ hàng</span></button>
    </nav>
  )
}

function ClientLayout({ children }) {
  return (
    <div>
      <Header />
      <main>{children}</main>
      <Footer />
      <ShopInteractions />
      <MobileBottomNav />
    </div>
  )
}

export default ClientLayout
