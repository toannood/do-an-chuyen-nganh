const formatTinhTrang = (tinhTrang) => {
  if (tinhTrang === 'DANG_BAN') return 'Đang bán'
  if (tinhTrang === 'NGUNG_KINH_DOANH') return 'Ngừng kinh doanh'
  return tinhTrang || 'Đang bán'
}

function SavedProductList({
  sanPhams,
  chiTietSanPhams,
  onRequestStopSanPham,
  onRequestRestoreSanPham,
  onRequestSoftDeleteVariant,
  onRequestRestoreVariant,
}) {
  return (
    <section className="sp-list-section" aria-label="Danh sách sản phẩm đã lưu">
      <div className="sp-list-head">
        <h2>DANH SÁCH SẢN PHẨM & BIẾN THỂ ĐÃ LƯU</h2>
        <span className="sp-total-count">{sanPhams.length} SẢN PHẨM</span>
      </div>

      {sanPhams.length === 0 ? (
        <div className="matrix-empty">
          Chưa có sản phẩm nào trong cơ sở dữ liệu. Hãy tạo sản phẩm mới hoặc Import từ Excel.
        </div>
      ) : (
        <div className="sp-cards-grid">
          {sanPhams.map((sp) => {
            const variantsOfSp = chiTietSanPhams.filter(
              (ct) => ct.maSanPham === sp.maSanPham
            )
            const isProductActive = sp.tinhTrang !== 'NGUNG_KINH_DOANH'

            return (
              <article key={sp.maSanPham} className="sp-item-card">
                <div className="sp-item-top">
                  <div className="sp-item-thumbs">
                    {sp.hinhAnh && sp.hinhAnh.length > 0 ? (
                      sp.hinhAnh.map((imgUrl, i) => (
                        <img key={i} src={imgUrl} alt={sp.tenSanPham} loading="lazy" />
                      ))
                    ) : (
                      <div className="no-img">NO IMAGE</div>
                    )}
                  </div>

                  <div className="sp-item-info">
                    <div className="sp-item-title-row">
                      <div className="sp-title-with-badge">
                        <h3>
                          #{sp.maSanPham} — {sp.tenSanPham}
                        </h3>
                        <span
                          className={`status-tag ${isProductActive ? 'active' : 'inactive'}`}
                        >
                          {formatTinhTrang(sp.tinhTrang)}
                        </span>
                      </div>

                      <div className="sp-item-action-group">
                        {isProductActive ? (
                          <button
                            type="button"
                            className="btn-stop-sp"
                            onClick={() => onRequestStopSanPham(sp)}
                          >
                            NGỪNG KINH DOANH
                          </button>
                        ) : (
                          <button
                            type="button"
                            className="btn-restore-sp"
                            onClick={() => onRequestRestoreSanPham(sp)}
                          >
                            MỞ BÁN LẠI
                          </button>
                        )}
                      </div>
                    </div>

                    <p className="sp-meta-line">
                      <span>DANH MỤC: <strong>{sp.tenDanhMuc}</strong></span>
                      <span>THƯƠNG HIỆU: <strong>{sp.thuongHieu || 'TORANO'}</strong></span>
                      <span>TRẠNG THÁI: <strong>{formatTinhTrang(sp.tinhTrang)}</strong></span>
                    </p>
                    {sp.moTa && <p className="sp-desc">{sp.moTa}</p>}
                  </div>
                </div>

                <div className="sp-item-variants">
                  <h4>DANH SÁCH BIẾN THỂ ({variantsOfSp.length})</h4>
                  {variantsOfSp.length === 0 ? (
                    <p className="empty-hint">Chưa có biến thể nào.</p>
                  ) : (
                    <div className="table-scroll">
                      <table className="saved-variant-table">
                        <thead>
                          <tr>
                            <th>MÃ BIẾN THỂ</th>
                            <th>MÀU SẮC</th>
                            <th>KÍCH THƯỚC</th>
                            <th>TỒN KHO</th>
                            <th>ĐƠN GIÁ BÁN</th>
                            <th>TÌNH TRẠNG</th>
                            <th>THAO TÁC</th>
                          </tr>
                        </thead>
                        <tbody>
                          {variantsOfSp.map((ct) => (
                            <tr key={ct.id}>
                              <td>#{ct.id}</td>
                              <td><strong>{ct.tenMau}</strong></td>
                              <td><span className="size-tag-inline">{ct.tenKichThuoc}</span></td>
                              <td>{ct.soLuongTon}</td>
                              <td className="price-cell">
                                {Number(ct.donGia).toLocaleString('vi-VN')} ₫
                              </td>
                              <td>
                                <span
                                  className={`status-tag ${
                                    ct.tinhTrang === 'DANG_BAN' ? 'active' : 'inactive'
                                  }`}
                                >
                                  {formatTinhTrang(ct.tinhTrang)}
                                </span>
                              </td>
                              <td>
                                {ct.tinhTrang === 'DANG_BAN' ? (
                                  <button
                                    type="button"
                                    className="btn-stop-variant"
                                    onClick={() =>
                                      onRequestSoftDeleteVariant(ct, sp.tenSanPham)
                                    }
                                  >
                                    NGỪNG KINH DOANH
                                  </button>
                                ) : (
                                  <button
                                    type="button"
                                    className="btn-restore-variant"
                                    onClick={() =>
                                      onRequestRestoreVariant(ct, sp.tenSanPham)
                                    }
                                  >
                                    MỞ BÁN LẠI
                                  </button>
                                )}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
              </article>
            )
          })}
        </div>
      )}
    </section>
  )
}

export default SavedProductList
