/**
 * 接口冒烟测试：验证登录、用户增删改查、服务申请增删改查、
 * 以及“居民提交 -> 管理员收到消息 -> 管理员改状态 -> 居民收到消息”的多端联动。
 *
 * 运行：node scripts/smoke-test.js
 * 可指定后端地址：API_BASE=http://127.0.0.1:8080 node scripts/smoke-test.js
 */
const base = process.env.API_BASE || 'http://localhost:8080'

async function call(method, path, body) {
  const res = await fetch(base + path, {
    method,
    headers: body ? { 'Content-Type': 'application/json; charset=utf-8' } : undefined,
    body: body ? JSON.stringify(body) : undefined
  })
  const text = await res.text()
  if (!res.ok) {
    throw new Error(`${method} ${path} -> HTTP ${res.status} ${text}`)
  }
  return text ? JSON.parse(text) : null
}

function assert(condition, message) {
  if (!condition) throw new Error('断言失败：' + message)
  console.log('  PASS  ' + message)
}

async function main() {
  console.log('后端地址：' + base)
  const admin = await call('POST', '/user/login', { username: 'admin', password: '123456' })
  const resident = await call('POST', '/user/login', { username: 'zhangsan', password: '123456' })
  assert(admin && admin.role === 'ADMIN', '管理员登录成功')
  assert(resident && resident.role === 'USER', '居民登录成功')

  const title = '冒烟测试-' + Date.now()
  const saved = await call('POST', '/service/add', {
    userId: resident.id,
    title,
    content: '验证提交后管理员收到通知',
    address: '测试地址'
  })
  assert(saved === true, '居民新增服务申请成功')

  const mine = await call('GET', `/service/list?userId=${resident.id}`)
  const created = mine.find((item) => item.title === title)
  assert(Boolean(created), '居民列表能查到刚新增的申请')
  assert(created.status === '待处理', '新增申请默认状态为待处理')

  const adminMessages = await call('GET', `/message/list?receiveUserId=${admin.id}`)
  assert(
    adminMessages.some((m) => m.content.includes(title)),
    '管理员收到新申请消息（多端联动 1）'
  )

  const updated = await call('PUT', '/service/update', {
    ...created,
    status: '处理中'
  })
  assert(updated === true, '管理员修改申请状态成功')

  const residentMessages = await call('GET', `/message/list?receiveUserId=${resident.id}`)
  assert(
    residentMessages.some((m) => m.content.includes(title) && m.content.includes('处理中')),
    '居民收到状态变化消息（多端联动 2）'
  )

  const username = 'smoke_' + Date.now()
  const userAdded = await call('POST', '/user/add', {
    username,
    password: '123456',
    phone: '13600000000',
    role: 'USER',
    idCard: '420221199901010099'
  })
  assert(userAdded === true, '用户新增成功')

  const users = await call('GET', '/user/list')
  const temp = users.find((u) => u.username === username)
  assert(Boolean(temp), '用户列表能查到新增用户')

  const userUpdated = await call('PUT', '/user/update', {
    ...temp,
    phone: '13611112222'
  })
  assert(userUpdated === true, '用户修改成功')

  const userDeleted = await call('DELETE', `/user/delete/${temp.id}`)
  assert(userDeleted === true, '用户删除成功')

  const serviceDeleted = await call('DELETE', `/service/${created.id}`)
  assert(serviceDeleted === true, '服务申请删除成功')

  console.log('\n全部冒烟测试通过。')
}

main().catch((err) => {
  console.error('\n测试失败：' + err.message)
  process.exit(1)
})
