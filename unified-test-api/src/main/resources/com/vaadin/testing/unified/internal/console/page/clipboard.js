// Copying to the clipboard, and the short notification that says what was copied.

/** Copies `text`; without the Clipboard API (not a secure context), through a hidden text area. */
export function copyText(text) {
  const done = navigator.clipboard && window.isSecureContext ? navigator.clipboard.writeText(text) : Promise.reject();
  return done.catch(function () {
    const area = document.createElement('textarea');
    area.value = text;
    area.style.position = 'fixed';
    area.style.opacity = '0';
    document.body.appendChild(area);
    area.select();
    const ok = document.execCommand('copy');
    area.remove();
    if (!ok) throw new Error('copy');
  });
}

export function notify(text, theme) {
  const Notification = customElements.get('vaadin-notification');
  if (Notification) Notification.show(text, { position: 'bottom-end', duration: 3000, theme: theme || '' });
}
