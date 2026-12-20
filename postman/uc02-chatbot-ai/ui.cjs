const assert = require('node:assert/strict')
const { chromium } = require('playwright-core')

async function run(browser) {
  const page = await browser.newPage()
  page.setDefaultTimeout(30000)
  const el = selector => page.locator(selector)
  const input = el('.chat-f input')
  const send = el('.chat-f button')
  const reset = el('.chat-reset-btn')
  const suggestions = el('.chat-suggestions button')
  const links = el('.chat-product-link')
  const endpoint = '**/api/chatbot/message'
  if (process.env.UC02_API_ORIGIN) {
    await page.route(endpoint, route => route.continue({
      url: new URL('/api/chatbot/message', process.env.UC02_API_ORIGIN).href,
    }))
  }
  const open = () => el('.chat-fab').click()
  async function start() {
    await page.goto('http://localhost:5173/', { waitUntil: 'domcontentloaded' })
    await open()
    await input.waitFor()
  }
  async function ask(text) {
    const count = await el('.chat-message-wrap').count()
    await input.fill(text)
    const response = page.waitForResponse(endpoint)
    await send.click()
    const result = await response
    assert.equal(result.status(), 200)
    assert.ok(result.request().postDataJSON().history.length <= 8)
    await el('.chat-message-wrap').nth(count + 1).waitFor()
    return el('.chat-message-wrap').last()
  }
  async function initial() {
    assert.equal(await suggestions.count(), 5)
    assert.equal(await reset.count(), 0)
    assert.equal(await el('.chat-message-wrap').count(), 1)
    assert.match(await el('.chat-b').innerText(), /Torano xin chào/)
  }
  async function contact() {
    const link = el('.chat-contact-link')
    assert.ok(await link.isVisible())
    assert.match(await link.innerText(), /Liên hệ CSKH Torano/)
    assert.equal(await link.getAttribute('href'), 'mailto:cskh@torano.vn')
  }

  await start()
  await initial()
  assert.equal(await el('.chat-title').innerText(), 'Trợ lý thời trang TORANO')
  assert.match(await el('.chat-status').innerText(), /Luôn sẵn sàng hỗ trợ bạn/)
  assert.equal(await input.getAttribute('placeholder'), 'Nhập tin nhắn...')
  assert.ok(await send.isEnabled())
  assert.ok(await el('.chat-h [aria-label="Đóng chatbot"]').isVisible())
  console.log('TC24 OK')

  // Hold only the first request until the pending state has been checked.
  const pending = Promise.withResolvers()
  await page.route(endpoint, route => pending.resolve(route), { times: 1 })
  await suggestions.filter({ hasText: '👕 Tư vấn áo polo đang bán' }).click()
  const route = await pending.promise
  assert.equal(route.request().postDataJSON().message, 'Tư vấn áo polo đang bán')
  assert.equal(await suggestions.count(), 0)
  assert.ok(await reset.isVisible())
  assert.match(await el('.chat-typing').innerText(), /Chatbot đang trả lời/)
  await route.fallback()
  await links.first().waitFor()
  assert.match(await el('.chat-b').innerText(), /polo.*Còn hàng/)
  console.log('TC25 OK')

  await reset.click()
  await ask('Torano đang bán những mẫu áo polo nào?')
  const list = await el('.chat-message-wrap').last().innerText()
  assert.match(list, /HSTP904.*359.200đ.*Còn hàng/)
  assert.match(list, /HSTP391.*359.200đ.*Còn hàng/)
  assert.equal(await links.first().getAttribute('href'), '/san-pham/1')
  await links.first().click()
  await page.waitForURL('**/san-pham/1')
  await el('main').getByText(/HSTP904/).first().waitFor()
  console.log('TC26 OK')

  await start()
  const product = await ask('Giá hiện tại của mẫu Áo polo trơn bo kẻ HSTP904 là bao nhiêu?')
  assert.match(await product.innerText(), /359\.200đ/)
  const colors = await (await ask('Mẫu này còn màu khác không?')).innerText()
  for (const color of ['Xám nhạt', 'Đen', 'DarkNavy', 'Trắng']) assert.ok(colors.includes(color), colors)
  const sizes = await (await ask('Size nào còn hàng?')).innerText()
  assert.match(sizes, /S .*M .*L .*XL .*XXL/)
  const detail = await ask('Gửi link xem mẫu này giúp tôi.')
  assert.equal(await detail.locator('.chat-product-link').getAttribute('href'), '/san-pham/1')
  console.log('TC31 OK')
  const lowest = await ask('Trong các mẫu áo đang bán, mẫu nào có giá thấp nhất?')
  const lowestText = await lowest.innerText()
  if (/HSTS902/.test(lowestText) && /237\.150đ/.test(lowestText)) {
    console.log('TC30 OK')
  } else {
    console.error('TC30 không khớp dữ liệu mẫu HSTS902 giá 237.150đ', lowestText)
    process.exitCode = 1
  }

  await reset.click()
  await ask('Gợi ý phối đồ đi làm lịch sự, trẻ trung tông trung tính')
  assert.match(await el('.chat-b').innerText(), /HSTP904.*HABF801/)
  assert.deepEqual(await links.evaluateAll(nodes => nodes.map(n => n.pathname)),
    ['/san-pham/1', '/san-pham/11', '/san-pham/2', '/san-pham/12'])
  console.log('TC33 OK')

  await reset.click()
  await ask('Đơn của tôi đang ở đâu?')
  await el('.chat-login-link').click()
  await page.waitForURL('**/dang-nhap')
  console.log('TC40 OK')

  await start()
  for (const question of ['Torano có bảo hành sản phẩm không?', 'Bao lâu thì tôi nhận được hàng?']) {
    await ask(question)
    await contact()
    await reset.click()
  }
  console.log('TC44 OK')
  for (const text of ['Xin chào', 'Cảm ơn shop', 'Tạm biệt']) {
    await ask(text)
    assert.equal(await el('.chat-contact-link').count(), 0)
    await reset.click()
  }
  await ask('Thời tiết hôm nay ở Hà Nội thế nào?')
  await contact()
  console.log('TC45 OK')

  await reset.click()
  const toast = el('.owen-toast-text')
  const before = await el('.chat-message-wrap').count()
  let requests = 0
  const countRequest = req => {
    if (req.url().endsWith('/api/chatbot/message') && req.method() === 'POST') requests++
  }
  page.on('request', countRequest)
  for (const value of ['', '   ', 'a'.repeat(501), 'a'.repeat(500) + ' ']) {
    for (const enter of [true, false]) {
      await input.fill(value)
      assert.equal(await toast.count(), 0)
      if (enter) await input.press('Enter')
      else await send.click()
      await toast.waitFor()
      assert.equal(await toast.innerText(), 'Vui lòng nhập nội dung câu hỏi hợp lệ')
      assert.equal(await input.inputValue(), value)
      assert.equal(await el('.chat-message-wrap').count(), before)
      await el('.owen-toast-close').click()
    }
  }
  assert.equal(requests, 0)
  await ask('a'.repeat(500))
  assert.equal(requests, 1)
  page.off('request', countRequest)
  console.log('TC46 OK')

  await ask('Xin chào')
  await reset.click()
  await initial()
  await ask('Cảm ơn shop')
  const history = await el('.chat-b').innerText()
  await el('.chat-h [aria-label="Đóng chatbot"]').click()
  await el('.chat.on').waitFor({ state: 'detached' })
  await open()
  assert.equal(await el('.chat-b').innerText(), history)
  await page.reload({ waitUntil: 'domcontentloaded' })
  await open()
  await initial()
  console.log('TC47 OK')

  const message = 'Chatbot đang bận, vui lòng thử lại sau'
  await page.route(endpoint, route => route.fulfill({
    json: { code: 200, data: { message, role: 'STYLING', contactUrl: 'mailto:cskh@torano.vn' } },
  }), { times: 1 })
  const busy = await ask('Gợi ý phối đồ đi làm lịch sự, trẻ trung tông trung tính')
  assert.ok((await busy.innerText()).includes(message))
  await contact()
  assert.equal(await links.count(), 0)
  await reset.click()

  await page.route(endpoint, route => route.fulfill({
    status: 500, json: { code: 9999, message: 'Database error' },
  }), { times: 1 })
  await input.fill('Tư vấn áo polo đang bán')
  await input.press('Enter')
  await el('.chat-contact-link').waitFor()
  assert.match(await el('.chat-b').innerText(), /gián đoạn/)
  await contact()
  await reset.click()
  console.log('TC48 OK (mô phỏng AI bận và lỗi máy chủ)')

  await page.route(endpoint, route => route.abort('connectionrefused'))
  await input.fill('Xin chào')
  await send.click()
  await el('.chat-contact-link').waitFor()
  await contact()
  assert.match(await el('.chat-b').innerText(), /gián đoạn/)
  assert.equal(await el('.chat-typing').count(), 0)
  assert.ok(await input.isEnabled())
  console.log('TC48 OK (mất kết nối backend)')
}

chromium.launch({ channel: 'chrome' }).then(async browser => {
  try {
    await run(browser)
  } finally {
    await browser.close()
  }
}).catch(error => {
  console.error(error)
  process.exitCode = 1
})
