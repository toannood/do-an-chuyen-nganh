import AdminSidebar from '../components/AdminSidebar'

function AdminLayout({ children }) {
  return (
    <div>
      <AdminSidebar />
      <main>{children}</main>
    </div>
  )
}

export default AdminLayout
