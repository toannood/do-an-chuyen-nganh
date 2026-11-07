#!/usr/bin/env python3
"""Thêm sản phẩm demo qua backend đang chạy; không tạo trùng theo tên.

Chạy từ thư mục gốc: python3 backend/scripts/seed_demo_products.py
Có thể truyền API base khác làm tham số đầu tiên.
"""
import json
import sys
from urllib.request import Request, urlopen

BASE = (sys.argv[1] if len(sys.argv) > 1 else 'http://localhost:8080/api').rstrip('/')


def api(path, body=None):
    request = Request(
        BASE + path,
        data=json.dumps(body, ensure_ascii=False).encode('utf-8') if body is not None else None,
        headers={'Content-Type': 'application/json'},
        method='POST' if body is not None else 'GET',
    )
    with urlopen(request, timeout=20) as response:
        result = json.load(response)
    if result.get('code') not in (200, 1000):
        raise RuntimeError(result.get('message', str(result)))
    return result.get('data')


SAMPLES = [
    ('Áo thun Cotton Essential', 'Áo thun', '1581655353564-df123a1eb820',
     'Thiết kế cổ tròn dễ phối, phom dáng thoải mái cho những ngày năng động. Gợi ý kết hợp cùng quần kaki hoặc jeans.'),
    ('Áo thun Everyday Regular Fit', 'Áo thun', '1581655353564-df123a1eb820',
     'Phong cách tối giản cho trang phục hằng ngày. Dễ phối riêng hoặc mặc cùng sơ mi khoác ngoài.'),
    ('Áo sơ mi Office Classic', 'Áo sơ mi', '1602810318383-e386cc2a3ccf',
     'Sơ mi dài tay theo phong cách thanh lịch, phù hợp khi đi làm và gặp gỡ bạn bè. Kết hợp cùng quần âu cho bộ trang phục gọn gàng.'),
    ('Áo sơ mi Weekend Casual', 'Áo sơ mi', '1602810318383-e386cc2a3ccf',
     'Lựa chọn thoải mái cho những dịp cuối tuần. Có thể mặc riêng hoặc phối nhiều lớp cùng áo thun.'),
    ('Quần âu Modern Fit', 'Quần nam', '1473966968600-fa801b869a1a',
     'Thiết kế đơn giản cho phong cách công sở hiện đại. Dễ kết hợp với sơ mi và các phụ kiện tối giản.'),
    ('Quần nam Smart Casual', 'Quần nam', '1473966968600-fa801b869a1a',
     'Gợi ý trang phục linh hoạt từ đi làm đến dạo phố. Phối cùng áo thun hoặc sơ mi để thay đổi phong cách.'),
]


def main():
    categories = {item['tenDanhMuc']: item['maDanhMuc'] for item in api('/danh-muc')}
    products = {item['tenSanPham']: item for item in api('/san-pham')}
    for name, category, photo, description in SAMPLES:
        if name in products:
            print(f'Đã có: {name} (ID {products[name]["maSanPham"]})')
            continue
        if category not in categories:
            created = api('/danh-muc', {'tenDanhMuc': category})
            categories[category] = created['maDanhMuc']
        image = f'https://images.unsplash.com/photo-{photo}'
        product = api('/san-pham', {
            'tenSanPham': name,
            'thuongHieu': 'TORANO',
            'tinhTrang': 'DANG_BAN',
            'maDanhMuc': categories[category],
            'moTa': description + '\n\nDữ liệu mẫu để thử giao diện. Ảnh minh họa từ Unsplash, không phải ảnh sản phẩm TORANO thực tế.',
            'hinhAnh': [image + '?w=900&auto=format&fit=crop&q=80'],
        })
        products[name] = product
        print(f'Đã thêm: {name} (ID {product["maSanPham"]})')


if __name__ == '__main__':
    main()
