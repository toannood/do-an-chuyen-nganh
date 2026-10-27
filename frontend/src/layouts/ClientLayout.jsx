import Footer from '../components/Footer'
import Header from '../components/Header'

function ClientLayout({ children }) {
  return (
    <div>
      <Header />
      <main>{children}</main>
      <Footer />
    </div>
  )
}

export default ClientLayout
