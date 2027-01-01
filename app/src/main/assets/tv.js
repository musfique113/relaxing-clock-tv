(function () {
  if (window.tvClockPrepared) return;
  window.tvClockPrepared = true;
  const css = document.createElement('style');
  css.textContent = `
    html,body{height:100%!important;overflow:hidden!important;cursor:none!important}
    #clock{position:fixed!important;inset:0!important;width:100vw!important;height:100vh!important;transform:none!important;filter:none!important}
    #clock>:not(#big-clock){display:none!important}
    #big-clock{position:fixed!important;top:0!important;left:0!important;height:100vh!important;opacity:1!important;filter:none!important}
    .clock-style-base{width:100vw!important;height:100vh!important;display:flex!important;justify-content:center!important;align-items:center!important}
    /* The website leaves space below these faces for its style picker.
       TV options live in a native dialog, so centre the actual clock face. */
    .clock-style-base>.to-screensaver{transform:none!important}
    .clock-style-base>.flex.flex-col[style*="scale"]{transform:translateY(.18em) scale(.7)!important;line-height:1!important}
    #galaxy-container{margin-bottom:0!important}
    .clock-style-base>.pb-36{padding-bottom:0!important}
    #app>main>:not(.h-screen),footer,iframe,audio,video{display:none!important}
    .datebox{display:block!important;opacity:1!important;visibility:visible!important;top:100%!important;margin-top:20px!important}
    div.fixed.pointer-events-none.bg-tertiary{display:none!important}
    button{pointer-events:none!important}
  `;
  document.head.appendChild(css);
  if (window.tvPitchBlack) {
    const black = document.createElement('style');
    black.textContent = `html,body,#app,main,#clock{background:#000!important}#flob3{display:none!important}`;
    document.head.appendChild(black);
  }
  document.querySelectorAll('audio,video,iframe').forEach(e => e.remove());
  document.addEventListener('contextmenu',e => e.preventDefault());
})();
