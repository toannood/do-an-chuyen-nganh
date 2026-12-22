-- ============================================================================
-- Script: 01_seed_cart_test_data.sql
-- Muc dich: Khoi tao du lieu chuan hoa cho UC05 - Quan ly gio hang (TC01 - TC13)
-- ============================================================================

-- Dam bao tai khoan toan1@gmail.com (co gio hang) va toan@gmail.com (gio hang trong)
-- Luu y: Chay tren CSDL torano_shop sau khi da import torano_seed_full_system.sql

-- Reset gio hang cua toan@gmail.com ve trang thai trong (TC02)
DELETE ctg FROM chi_tiet_gio_hang ctg
JOIN gio_hang gh ON ctg.ma_gio_hang = gh.ma_gio_hang
JOIN khach_hang kh ON gh.ma_khach_hang = kh.ma_khach_hang
JOIN tai_khoan tk ON kh.ma_tai_khoan = tk.ma_tai_khoan
WHERE tk.email = 'toan@gmail.com';

UPDATE gio_hang gh
JOIN khach_hang kh ON gh.ma_khach_hang = kh.ma_khach_hang
JOIN tai_khoan tk ON kh.ma_tai_khoan = tk.ma_tai_khoan
SET gh.tong_tien = 0
WHERE tk.email = 'toan@gmail.com';
