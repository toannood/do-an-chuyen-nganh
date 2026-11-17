-- One-time, additive migration for an existing giamgia table created by the older seed.
-- The latest full-system seed already defines these columns and voucher rows.
ALTER TABLE `giamgia`
  ADD COLUMN `ma_code` VARCHAR(50) NULL,
  ADD COLUMN `so_luong` INT NULL,
  ADD COLUMN `don_hang_toi_thieu` DECIMAL(38,2) DEFAULT 0.00;

CREATE UNIQUE INDEX `UK_giamgia_macode` ON `giamgia` (`ma_code`);

INSERT IGNORE INTO `giamgia`
  (`ma_giam_gia`, `ma_code`, `gia_tri_giam`, `loai_hinh_giam_gia`, `so_luong`, `don_hang_toi_thieu`, `ngay_bat_dau`, `ngay_ket_thuc`)
VALUES
  (1, 'GIAM10', 10.00, 'PHAN_TRAM', 50, 1000000.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59'),
  (2, 'TORANO50K', 50000.00, 'GIA_TRI', 100, 400000.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59'),
  (3, 'TORANO30K', 30000.00, 'GIA_TRI', 100, 300000.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59'),
  (4, 'TORANO100K', 100000.00, 'GIA_TRI', 30, 800000.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59'),
  (5, 'TORANO20K', 20000.00, 'GIA_TRI', 100, 300000.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59'),
  (6, 'TORANO30PT', 30.00, 'PHAN_TRAM', 20, 500000.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59'),
  (7, 'TORANOGIAMGIA50', 50.00, 'PHAN_TRAM', 1, 600000.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59'),
  (8, 'TORANO2027', 20000.00, 'GIA_TRI', 100, 200000.00, '2027-01-01 00:00:00', '2027-12-31 23:59:59'),
  (9, 'TORANOHETHAN', 20000.00, 'GIA_TRI', 100, 200000.00, '2026-01-01 00:00:00', '2026-10-31 23:59:59');
