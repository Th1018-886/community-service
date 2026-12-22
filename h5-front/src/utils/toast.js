export function toast(message, type = 'info') {
  const el = document.createElement('div')
  el.className = `app-toast ${type}`
  el.textContent = message
  document.body.appendChild(el)
  window.setTimeout(() => {
    el.remove()
  }, 2200)
}
