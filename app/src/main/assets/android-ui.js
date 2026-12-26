(function () {
    if (window.__OTD_ANDROID_UI_INIT__) return;
    window.__OTD_ANDROID_UI_INIT__ = true;

    function getBridge() {
        return window.OtdAndroidBridge || null;
    }

    function closeDropdown(menu) {
        if (menu && menu.parentNode) {
            menu.parentNode.removeChild(menu);
        }
        document.body && document.body.click();
    }

    function makeItem(actionName, label, onClick) {
        var li = document.createElement("li");
        li.className = "is-selectable otd-android-menu-item";
        var a = document.createElement("a");
        a.href = "#";
        a.setAttribute("data-action", actionName);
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
        var signOutLink = menu.querySelector('[data-action="signOut"]');
        var isSettingsMenu = !!(
            signOutLink ||
            menu.querySelector('[data-action="globalSettings"]') ||
            menu.querySelector('[data-action="keyboardShortcutList"]')
        );
        if (!isSettingsMenu) return;

        var ul = menu.querySelector("ul") || menu;
        menu.setAttribute("data-otd-android-injected", "1");
        menu.classList.add("otd-unified-settings-menu");

        // Remove duplicate TweetDeck "Log out" item & its preceding divider so Sign Out appears once cleanly
        var signOutLi = signOutLink ? signOutLink.closest("li") : null;
        if (signOutLi && signOutLi.parentNode === ul) {
            var prev = signOutLi.previousElementSibling;
            if (prev && prev.classList.contains("drp-h-divider")) {
                ul.removeChild(prev);
            }
            ul.removeChild(signOutLi);
        }

        var divider = document.createElement("li");
        divider.className = "drp-h-divider";
        ul.appendChild(divider);

        ul.appendChild(makeItem("otd-reload", "Reload TweetDeck", function () {
            closeDropdown(menu);
            var b = getBridge();
            if (b && typeof b.reloadApp === "function") b.reloadApp();
            else window.location.reload();
        }));

        var signOutDivider = document.createElement("li");
        signOutDivider.className = "drp-h-divider";
        ul.appendChild(signOutDivider);

        ul.appendChild(makeItem("otd-sign-out", "Sign Out / Reset Session", function () {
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
