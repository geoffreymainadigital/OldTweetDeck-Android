(function () {
    if (window.__OTD_ANDROID_UI_INIT__) return;
    window.__OTD_ANDROID_UI_INIT__ = true;

    function getBridge() {
        return window.OtdAndroidBridge || null;
    }

    function isDesktop() {
        var b = getBridge();
        if (b && typeof b.isDesktopMode === "function") {
            try { return !!b.isDesktopMode(); } catch (_) {}
        }
        return !!(document.body && document.body.classList.contains("otd-desktop-mode"));
    }

    function isGlass() {
        var b = getBridge();
        if (b && typeof b.isGlassMode === "function") {
            try { return !!b.isGlassMode(); } catch (_) {}
        }
        return !!(document.body && document.body.classList.contains("otd-glass-mode"));
    }

    function closeDropdown(menu) {
        if (menu && menu.parentNode) {
            menu.parentNode.removeChild(menu);
        }
        document.body && document.body.click();
    }

    function makeItem(label, onClick) {
        var li = document.createElement("li");
        li.className = "is-selectable otd-android-menu-item";
        var a = document.createElement("a");
        a.href = "#";
        a.textContent = label;
        a.addEventListener("click", function (e) {
            e.preventDefault();
            e.stopPropagation();
            onClick();
        });
        li.appendChild(a);
        return li;
    }

    function injectIntoSettingsDropdown(menu) {
        if (!menu || menu.getAttribute("data-otd-android-injected") === "1") return;
        // Identify TweetDeck's settings dropdown (topbar_menu)
        var isSettingsMenu = !!(
            menu.querySelector('[data-action="settings"]') ||
            menu.querySelector('[data-action="keyboardShortcutList"]') ||
            menu.querySelector('[data-action="signOut"]')
        );
        if (!isSettingsMenu) return;

        var ul = menu.querySelector("ul") || menu;
        menu.setAttribute("data-otd-android-injected", "1");

        var divider = document.createElement("li");
        divider.className = "drp-h-divider";
        ul.appendChild(divider);

        ul.appendChild(makeItem("Reload TweetDeck", function () {
            closeDropdown(menu);
            var b = getBridge();
            if (b && typeof b.reloadApp === "function") b.reloadApp();
            else window.location.reload();
        }));

        ul.appendChild(makeItem(isDesktop() ? "Switch to Mobile Layout" : "Switch to Desktop Layout", function () {
            closeDropdown(menu);
            var b = getBridge();
            if (b && typeof b.toggleLayoutMode === "function") b.toggleLayoutMode();
        }));

        ul.appendChild(makeItem(isGlass() ? "Switch to Classic UI" : "Switch to Glass UI", function () {
            closeDropdown(menu);
            var b = getBridge();
            if (b && typeof b.toggleGlassMode === "function") b.toggleGlassMode();
        }));

        ul.appendChild(makeItem("Sign Out / Reset Session", function () {
            closeDropdown(menu);
            var b = getBridge();
            if (b && typeof b.signOut === "function") b.signOut();
        }));
    }

    function scanForSettingsMenu() {
        var menus = document.querySelectorAll(".dropdown-menu");
        for (var i = 0; i < menus.length; i++) {
            injectIntoSettingsDropdown(menus[i]);
        }
    }

    var observer = new MutationObserver(function (mutations) {
        for (var i = 0; i < mutations.length; i++) {
            if (mutations[i].addedNodes && mutations[i].addedNodes.length > 0) {
                scanForSettingsMenu();
                break;
            }
        }
    });

    function startObserver() {
        if (document.body) {
            observer.observe(document.body, { childList: true, subtree: true });
            scanForSettingsMenu();
        } else {
            setTimeout(startObserver, 100);
        }
    }

    startObserver();
})();
