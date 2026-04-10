(function () {
  "use strict";

  const LS_KEYS = {
    collapsed: "metricsprocessor.dashboard.sidebarCollapsed",
    lastItem: "metricsprocessor.dashboard.lastItem"
  };

  /** @type {HTMLElement} */
  const app = document.querySelector("[data-app]");
  const sidebarToggle = document.querySelector("[data-sidebar-toggle]");
  const mobileMenuToggle = document.querySelector("[data-mobile-menu-toggle]");
  const frame = document.querySelector("[data-frame]");
  const currentTitle = document.querySelector("[data-current-title]");
  const currentUrl = document.querySelector("[data-current-url]");
  const openNewTabBtn = document.querySelector("[data-open-new-tab]");
  const reloadBtn = document.querySelector("[data-reload]");
  const overlay = document.querySelector("[data-overlay]");
  const overlayOpen = document.querySelector("[data-overlay-open]");
  const overlayDismiss = document.querySelector("[data-overlay-dismiss]");

  if (!app || !frame) {
    return;
  }

  function setCollapsed(collapsed) {
    app.classList.toggle("is-collapsed", collapsed);
    try {
      localStorage.setItem(LS_KEYS.collapsed, String(collapsed));
    } catch (_) {
      // ignore
    }
  }

  function getCollapsed() {
    try {
      return localStorage.getItem(LS_KEYS.collapsed) === "true";
    } catch (_) {
      return false;
    }
  }

  function setMobileSidebarOpen(open) {
    app.classList.toggle("is-mobileSidebarOpen", open);
  }

  function setOverlayVisible(visible) {
    overlay.style.display = visible ? "flex" : "none";
  }

  function markCurrent(itemId) {
    document.querySelectorAll("[data-item]").forEach((el) => {
      const isCurrent = el.getAttribute("data-item") === itemId;
      if (isCurrent) {
        el.setAttribute("aria-current", "page");
      } else {
        el.removeAttribute("aria-current");
      }
    });
  }

  function saveLastItem(itemId) {
    try {
      localStorage.setItem(LS_KEYS.lastItem, itemId);
    } catch (_) {
      // ignore
    }
  }

  function getLastItem() {
    try {
      return localStorage.getItem(LS_KEYS.lastItem);
    } catch (_) {
      return null;
    }
  }

  function loadResource({ id, title, url }) {
    currentTitle.textContent = title;
    currentUrl.textContent = url;
    openNewTabBtn.dataset.href = url;

    // Ocultamos overlay al intentar cargar
    setOverlayVisible(false);

    // Para recargar bien, reasignamos src aunque sea igual
    frame.src = "about:blank";
    // requestAnimationFrame para asegurar el reset
    requestAnimationFrame(() => {
      frame.src = url;
    });

    markCurrent(id);
    saveLastItem(id);

    // En móvil, cerramos el menú al seleccionar
    setMobileSidebarOpen(false);
  }

  function getItemPayload(el) {
    return {
      id: el.getAttribute("data-item"),
      title: el.getAttribute("data-title"),
      url: el.getAttribute("data-url")
    };
  }

  // Estado inicial
  setCollapsed(getCollapsed());

  // Selección inicial: último item o el primero
  const preferredId = getLastItem();
  const preferredEl = preferredId ? document.querySelector(`[data-item="${preferredId}"]`) : null;
  const firstEl = document.querySelector("[data-item]");
  const initialEl = preferredEl || firstEl;
  if (initialEl) {
    loadResource(getItemPayload(initialEl));
  }

  // Eventos UI
  if (sidebarToggle) {
    sidebarToggle.addEventListener("click", () => {
      setCollapsed(!app.classList.contains("is-collapsed"));
    });
  }

  if (mobileMenuToggle) {
    mobileMenuToggle.addEventListener("click", () => {
      setMobileSidebarOpen(!app.classList.contains("is-mobileSidebarOpen"));
    });
  }

  document.querySelectorAll("[data-item]").forEach((el) => {
    el.addEventListener("click", () => {
      loadResource(getItemPayload(el));
    });
  });

  openNewTabBtn.addEventListener("click", () => {
    const href = openNewTabBtn.dataset.href;
    if (href) {
      window.open(href, "_blank", "noopener,noreferrer");
    }
  });

  reloadBtn.addEventListener("click", () => {
    try {
      frame.contentWindow.location.reload();
    } catch (_) {
      // Si es cross-origin, reasignamos src
      const href = openNewTabBtn.dataset.href;
      if (href) {
        frame.src = href;
      }
    }
  });

  // Manejo de errores de carga.
  // Nota: no podemos detectar con precisión X-Frame-Options/CSP, pero sí podemos ofrecer fallback
  // si el iframe no llega a cargar correctamente o el navegador notifica error.
  frame.addEventListener("error", () => {
    setOverlayVisible(true);
  });

  // Si después de un tiempo no hay evento load, mostramos sugerencia.
  let loadTimer = null;
  frame.addEventListener("load", () => {
    if (loadTimer) {
      clearTimeout(loadTimer);
      loadTimer = null;
    }
    setOverlayVisible(false);
  });

  const startLoadWatch = () => {
    if (loadTimer) clearTimeout(loadTimer);
    loadTimer = setTimeout(() => {
      // Si es un sitio externo con X-Frame-Options, típicamente no cargará.
      setOverlayVisible(true);
    }, 1800);
  };

  // Cada cambio de src inicia el watcher
  const mo = new MutationObserver(() => startLoadWatch());
  mo.observe(frame, { attributes: true, attributeFilter: ["src"] });

  overlayOpen.addEventListener("click", () => {
    const href = openNewTabBtn.dataset.href;
    if (href) {
      window.open(href, "_blank", "noopener,noreferrer");
    }
  });

  overlayDismiss.addEventListener("click", () => {
    setOverlayVisible(false);
  });

  // Atajo teclado: Ctrl+B para colapsar
  window.addEventListener("keydown", (e) => {
    if ((e.ctrlKey || e.metaKey) && (e.key === "b" || e.key === "B")) {
      e.preventDefault();
      setCollapsed(!app.classList.contains("is-collapsed"));
    }
  });
})();
