function VariantMatrixSection({
  maus,
  kichThuocs,
  selectedMauIds,
  selectedKichThuocIds,
  onToggleMau,
  onToggleKichThuoc,
  generatedKeys,
  enabledVariants,
  variantMap,
  onUpdateVariantField,
  bulkSoLuong,
  setBulkSoLuong,
  bulkDonGia,
  setBulkDonGia,
  onApplyBulk,
  getMauName,
  getKichThuocName,
  loading,
}) {
  return (
    <div className="sp-panel">
      <div className="sp-panel-head">
        <h2>CẤU HÌNH BIẾN THỂ (MÀU SẮC × KÍCH THƯỚC)</h2>
        <span className="sp-panel-badge">
          Đã chọn {enabledVariants.length}/{generatedKeys.length} tổ hợp
        </span>
      </div>

      <div className="selector-section">
        <label>BƯỚC 1: CHỌN MÀU SẮC CÓ MẶT Ở MẪU SẢN PHẨM NÀY</label>
        {maus.length === 0 ? (
          <p className="empty-hint">Chưa có màu sắc. Hãy thêm tại Kho Màu sắc phía trên.</p>
        ) : (
          <div className="toggle-group">
            {maus.map((m) => {
              const active = selectedMauIds.includes(m.maMau)
              return (
                <button
                  type="button"
                  key={m.maMau}
                  className={`owen-swatch-pill ${active ? 'active' : ''}`}
                  onClick={() => onToggleMau(m.maMau)}
                >
                  {active ? '✓ ' : ''}
                  {m.tenMau}
                </button>
              )
            })}
          </div>
        )}
      </div>

      <div className="selector-section">
        <label>BƯỚC 2: CHỌN KÍCH THƯỚC (SIZE PILL CHUẨN OWEN)</label>
        {kichThuocs.length === 0 ? (
          <p className="empty-hint">
            Chưa có kích thước. Hãy thêm tại Kho Kích thước phía trên.
          </p>
        ) : (
          <div className="toggle-group">
            {kichThuocs.map((kt) => {
              const active = selectedKichThuocIds.includes(kt.maKichThuoc)
              return (
                <button
                  type="button"
                  key={kt.maKichThuoc}
                  className={`owen-size-pill ${active ? 'active' : ''}`}
                  onClick={() => onToggleKichThuoc(kt.maKichThuoc)}
                >
                  {kt.tenKichThuoc}
                </button>
              )
            })}
          </div>
        )}
      </div>

      <div className="variant-matrix-section">
        <div className="matrix-header">
          <label>
            BƯỚC 3: TÍCH CHỌN BIẾN THỂ THỰC TẾ CÓ BÁN ({enabledVariants.length}/
            {generatedKeys.length} BIẾN THỂ)
          </label>
        </div>

        {generatedKeys.length === 0 ? (
          <div className="matrix-empty">
            Hãy click chọn ít nhất 1 Màu sắc và 1 Kích thước ở trên để sinh ma trận tổ hợp biến thể.
          </div>
        ) : (
          <>
            <div className="bulk-bar">
              <span>ĐIỀN NHANH CHO DÒNG ĐANG TÍCH:</span>
              <input
                type="number"
                min="0"
                placeholder="Số lượng tồn"
                value={bulkSoLuong}
                onChange={(e) => setBulkSoLuong(e.target.value)}
              />
              <input
                type="number"
                min="1000"
                step="1000"
                placeholder="Đơn giá (VNĐ)"
                value={bulkDonGia}
                onChange={(e) => setBulkDonGia(e.target.value)}
              />
              <button type="button" onClick={onApplyBulk}>
                ÁP DỤNG ĐỒNG LOẠT
              </button>
            </div>

            <div className="table-scroll">
              <table className="variant-table">
                <thead>
                  <tr>
                    <th className="center-cell">BÁN?</th>
                    <th>BIẾN THỂ (MÀU - SIZE)</th>
                    <th>SỐ LƯỢNG TỒN</th>
                    <th>ĐƠN GIÁ (VNĐ)</th>
                  </tr>
                </thead>
                <tbody>
                  {generatedKeys.map((key) => {
                    const row = variantMap[key]
                    if (!row) return null
                    return (
                      <tr
                        key={key}
                        className={row.enabled ? 'row-enabled' : 'row-disabled'}
                      >
                        <td className="center-cell">
                          <input
                            type="checkbox"
                            checked={row.enabled}
                            onChange={(e) =>
                              onUpdateVariantField(key, 'enabled', e.target.checked)
                            }
                          />
                        </td>
                        <td>
                          <strong>{getMauName(row.maMau)}</strong> — SIZE{' '}
                          <strong>{getKichThuocName(row.maKichThuoc)}</strong>
                          {!row.enabled && (
                            <span className="skip-badge"> (BỎ QUA)</span>
                          )}
                        </td>
                        <td>
                          <input
                            type="number"
                            min="0"
                            disabled={!row.enabled}
                            value={row.soLuongTon}
                            onChange={(e) =>
                              onUpdateVariantField(key, 'soLuongTon', e.target.value)
                            }
                          />
                        </td>
                        <td>
                          <input
                            type="number"
                            min="1000"
                            step="1000"
                            disabled={!row.enabled}
                            value={row.donGia}
                            onChange={(e) =>
                              onUpdateVariantField(key, 'donGia', e.target.value)
                            }
                          />
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          </>
        )}
      </div>

      <button type="submit" className="btn-submit-sp" disabled={loading}>
        {loading
          ? 'ĐANG LƯU SẢN PHẨM & BIẾN THỂ...'
          : `LƯU SẢN PHẨM & TẠO ${enabledVariants.length} BIẾN THỂ ĐÃ CHỌN`}
      </button>
    </div>
  )
}

export default VariantMatrixSection
