import { useMemo, useState } from 'react'
import { ORDER_FILTER_STATUSES, ORDER_STATUSES, getOrderTotal } from '../donHangMockData'
import { OrderIcon } from './IconSprite'

const MONEY = new Intl.NumberFormat('vi-VN', {
  style: 'currency',
  currency: 'VND',
  maximumFractionDigits: 0,
})
const DATE = new Intl.DateTimeFormat('vi-VN')

function initials(name) {
  return String(name || 'KH')
    .trim()
    .split(/\s+/)
    .slice(-2)
    .map((part) => part[0])
    .join('')
    .toUpperCase()
}

function OrderTable({
  orders,
  emptyMessage = 'Không có đơn hàng phù hợp',
  totalOrders,
  keyword,
  onKeywordChange,
  selectedStatuses,
  onOpenStatusFilter,
  onOpenDateFilter,
  dateRange,
  selectedProvinces,
  provinceCount,
  onOpenAddressFilter,
  paymentFilter,
  onOpenPaymentFilter,
  sort,
  onSort,
  onOpenOrder,
  onApprove,
  onDelete,
  hasActiveFilter,
  onResetFilters,
  onRefresh,
}) {
  const [pageSize, setPageSize] = useState(10)
  const [page, setPage] = useState(1)
  const pageCount = Math.max(1, Math.ceil(orders.length / pageSize))
  const currentPage = Math.min(page, pageCount)
  const visibleStart = orders.length ? (currentPage - 1) * pageSize + 1 : 0
  const visibleEnd = Math.min(currentPage * pageSize, orders.length)
  const pageOrders = useMemo(
    () => orders.slice((currentPage - 1) * pageSize, currentPage * pageSize),
    [currentPage, orders, pageSize]
  )

  return (
    <section className="admin-order-list-section">
      <div className="admin-order-table-card">
        <div className="admin-order-list-toolbar">
          <label className="admin-order-search">
            <OrderIcon name="search" />
            <input
              type="search"
              value={keyword}
              onChange={(event) => {
                onKeywordChange(event.target.value)
                setPage(1)
              }}
              placeholder="Tìm theo mã đơn (#ID) hoặc tên khách hàng..."
              aria-label="Tìm theo mã đơn hoặc tên khách hàng"
            />
          </label>

          <div className="admin-order-toolbar-right">
            <span className="admin-order-count">
              Hiển thị <strong>{orders.length}</strong> đơn hàng
            </span>
            {hasActiveFilter && onResetFilters && (
              <button
                type="button"
                className="admin-order-btn-reset"
                onClick={() => {
                  onResetFilters()
                  setPage(1)
                }}
              >
                XÓA LỌC
              </button>
            )}
            {onRefresh && (
              <button
                type="button"
                className="admin-order-btn-refresh-sm"
                onClick={onRefresh}
              >
                LÀM MỚI
              </button>
            )}
          </div>
        </div>

        <div className="admin-order-table-scroll">
          <table className="admin-order-table">
            <colgroup>
              <col className="admin-order-col-id" />
              <col className="admin-order-col-date" />
              <col className="admin-order-col-customer" />
              <col className="admin-order-col-address" />
              <col className="admin-order-col-payment" />
              <col className="admin-order-col-total" />
              <col className="admin-order-col-status" />
              <col className="admin-order-col-actions" />
            </colgroup>
            <thead>
              <tr>
                <th>MÃ ĐƠN</th>
                <th>
                  <button
                    type="button"
                    className={`admin-order-th-action${
                      dateRange?.start || dateRange?.end ? ' is-filtered' : ''
                    }`}
                    onClick={onOpenDateFilter}
                    aria-haspopup="dialog"
                  >
                    NGÀY LẬP <OrderIcon name="calendar" />
                  </button>
                </th>
                <th>KHÁCH HÀNG</th>
                <th>
                  <button
                    type="button"
                    className={`admin-order-th-action${
                      selectedProvinces.length < provinceCount ? ' is-filtered' : ''
                    }`}
                    onClick={onOpenAddressFilter}
                    aria-haspopup="dialog"
                  >
                    ĐỊA CHỈ GIAO <OrderIcon name="filter" />
                  </button>
                </th>
                <th>
                  <button
                    type="button"
                    className={`admin-order-th-action${
                      paymentFilter.length < 2 ? ' is-filtered' : ''
                    }`}
                    onClick={onOpenPaymentFilter}
                    aria-haspopup="dialog"
                  >
                    THANH TOÁN <OrderIcon name="filter" />
                  </button>
                </th>
                <th className="is-right">
                  <button
                    type="button"
                    className="admin-order-th-action"
                    onClick={() => onSort('total')}
                  >
                    THÀNH TIỀN{' '}
                    <OrderIcon
                      name={
                        sort?.key === 'total'
                          ? sort.direction > 0
                            ? 'sort-asc'
                            : 'sort-desc'
                          : 'sort'
                      }
                    />
                  </button>
                </th>
                <th>
                  <button
                    type="button"
                    className={`admin-order-th-action${
                      selectedStatuses.length < ORDER_FILTER_STATUSES.length ? ' is-filtered' : ''
                    }`}
                    onClick={onOpenStatusFilter}
                    aria-haspopup="dialog"
                  >
                    TRẠNG THÁI <OrderIcon name="filter" />
                  </button>
                </th>
                <th className="is-right">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              {pageOrders.length ? (
                pageOrders.map((order) => (
                  <tr key={order.id}>
                    <td>
                      <button
                        className="admin-order-id"
                        type="button"
                        onClick={() => onOpenOrder(order.id)}
                      >
                        #{order.id}
                      </button>
                    </td>
                    <td>{DATE.format(new Date(`${order.date}T00:00:00`))}</td>
                    <td>
                      <div className="admin-order-customer">
                        <span className="admin-order-customer-avatar">{initials(order.name)}</span>
                        <span>
                          <strong>{order.name}</strong>
                          <small>{order.phone}</small>
                        </span>
                      </div>
                    </td>
                    <td>
                      <div
                        className="admin-order-addr-tooltip-wrap"
                        data-tooltip={order.addr || 'Chưa cập nhật địa chỉ'}
                      >
                        <span className="admin-order-address">{order.addr}</span>
                      </div>
                    </td>
                    <td>
                      <span
                        className={`admin-order-payment ${
                          order.paid ? 'is-paid' : 'is-unpaid'
                        }`}
                      >
                        {order.paid ? 'Đã thanh toán' : 'Chưa thanh toán'}
                      </span>
                    </td>
                    <td className="is-right admin-order-money">
                      {MONEY.format(getOrderTotal(order))}
                    </td>
                    <td>
                      <span
                        className={`admin-order-status-pill ${
                          order.status === 'Đã hủy'
                            ? 'status-huy'
                            : `status-${ORDER_STATUSES.indexOf(order.status) + 1}`
                        }`}
                      >
                        {order.status}
                      </span>
                    </td>
                    <td>
                      <div className="admin-order-row-actions">
                        <button
                          type="button"
                          className="admin-order-view-action"
                          onClick={() => onOpenOrder(order.id)}
                          title="Xem chi tiết đơn hàng"
                        >
                          XEM
                        </button>
                        {order.status === ORDER_STATUSES[0] && (
                          <>
                            <button
                              type="button"
                              className="admin-order-approve"
                              onClick={() => onApprove(order.id)}
                              aria-label={`Duyệt đơn ${order.id}`}
                              title="Duyệt đơn"
                            >
                              DUYỆT
                            </button>
                            <button
                              type="button"
                              className="admin-order-delete"
                              onClick={() => onDelete(order.id)}
                              aria-label={`Xóa đơn ${order.id}`}
                              title="Xóa đơn"
                            >
                              XÓA
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td className="admin-order-empty" colSpan="8">
                    {emptyMessage}
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
        <footer className="admin-order-pagination">
          <div className="admin-order-pagination-summary">
            <span>
              Hiển thị <strong>{visibleStart} - {visibleEnd}</strong> trên tổng số{' '}
              <strong>{totalOrders}</strong> đơn hàng
            </span>
          </div>
          <div className="admin-order-page-right">
            <select
              className="admin-order-page-select"
              value={pageSize}
              onChange={(event) => {
                setPageSize(Number(event.target.value))
                setPage(1)
              }}
            >
              <option value={10}>10 / trang</option>
              <option value={25}>25 / trang</option>
              <option value={50}>50 / trang</option>
            </select>
            <nav className="admin-order-page-controls" aria-label="Phân trang đơn hàng">
              <button
                type="button"
                disabled={currentPage === 1}
                onClick={() => setPage((value) => Math.max(1, value - 1))}
              >
                ‹ TRƯỚC
              </button>
              <span className="admin-order-page-num">
                Trang {currentPage} / {pageCount}
              </span>
              <button
                type="button"
                disabled={currentPage === pageCount}
                onClick={() => setPage((value) => Math.min(pageCount, value + 1))}
              >
                SAU ›
              </button>
            </nav>
          </div>
        </footer>
      </div>
    </section>
  )
}

export default OrderTable
