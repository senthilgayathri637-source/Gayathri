(function () {
  var SHARE_URL = "https://reachme-safety.example";

  // Mobile navigation drawer
  var navToggle = document.querySelector("[data-nav-toggle]");
  var mobileDrawer = document.querySelector("[data-mobile-drawer]");
  if (navToggle && mobileDrawer) {
    navToggle.addEventListener("click", function () {
      var isOpen = mobileDrawer.classList.toggle("open");
      navToggle.setAttribute("aria-expanded", String(isOpen));
    });
  }

  // Toast helper
  var toastEl = document.getElementById("reachmeToast");
  var toastTimer = null;
  function showToast(message) {
    if (!toastEl) return;
    toastEl.textContent = message;
    toastEl.classList.add("show");
    if (toastTimer) window.clearTimeout(toastTimer);
    toastTimer = window.setTimeout(function () {
      toastEl.classList.remove("show");
    }, 2600);
  }

  // Copy link button(s)
  var copyButtons = document.querySelectorAll("[data-copy-link]");
  copyButtons.forEach(function (btn) {
    btn.addEventListener("click", function () {
      var urlToCopy = window.location.protocol.startsWith("http")
        ? window.location.origin + window.location.pathname
        : SHARE_URL;
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(urlToCopy).then(
          function () { showToast("ReachMe link copied"); },
          function () { fallbackCopy(urlToCopy); }
        );
      } else {
        fallbackCopy(urlToCopy);
      }
    });
  });

  function fallbackCopy(text) {
    var input = document.createElement("textarea");
    input.value = text;
    input.setAttribute("readonly", "");
    input.style.position = "absolute";
    input.style.left = "-9999px";
    document.body.appendChild(input);
    input.select();
    try {
      document.execCommand("copy");
      showToast("ReachMe link copied");
    } catch (e) {
      showToast("Copy URL: " + SHARE_URL);
    }
    document.body.removeChild(input);
  }

  // APK Install Guide Modal
  var modal = document.getElementById("installModal");
  var openButtons = document.querySelectorAll("[data-open-install]");
  var closeButtons = document.querySelectorAll("[data-close-install]");

  function openModal() {
    if (!modal) return;
    modal.classList.add("open");
    modal.setAttribute("aria-hidden", "false");
    var closeBtn = modal.querySelector("[data-close-install]");
    if (closeBtn) closeBtn.focus();
  }

  function closeModal() {
    if (!modal) return;
    modal.classList.remove("open");
    modal.setAttribute("aria-hidden", "true");
  }

  openButtons.forEach(function (btn) {
    btn.addEventListener("click", openModal);
  });

  closeButtons.forEach(function (btn) {
    btn.addEventListener("click", closeModal);
  });

  if (modal) {
    modal.addEventListener("click", function (e) {
      if (e.target === modal) closeModal();
    });
  }

  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape" && modal && modal.classList.contains("open")) {
      closeModal();
    }
  });

  // Notify when download button is tapped
  var downloadButtons = document.querySelectorAll("[data-download-apk]");
  downloadButtons.forEach(function (btn) {
    btn.addEventListener("click", function () {
      showToast("Starting ReachMe APK download...");
    });
  });

  // Dynamic footer year
  var yearEl = document.getElementById("currentYear");
  if (yearEl) {
    yearEl.textContent = String(new Date().getFullYear());
  }
})();
