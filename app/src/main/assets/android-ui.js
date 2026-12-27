(function () {
    if (window.__OTD_ANDROID_UI_INIT__) return;
    window.__OTD_ANDROID_UI_INIT__ = true;

    function getBridge() {
        return window.OtdAndroidBridge || null;
    }

    function getAppInfo() {
        var fallback = {
            versionName: "4.4.1-mobile.1",
            versionCode: 3,
            buildType: window.__OTD_DEBUG__ ? "Debug" : "Release",
            applicationId: "com.oltd.android"
        };
        var b = getBridge();
        if (b && typeof b.getAppInfoJson === "function") {
            try {
                var parsed = JSON.parse(b.getAppInfoJson() || "{}");
                if (parsed && parsed.versionName) return parsed;
            } catch (_) {}
        }
        return fallback;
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

    /* ----------------------------------------------------------------------
     * 1. Settings Dropdown Menu (clean everyday menu, Release Page moved to About)
     * ---------------------------------------------------------------------- */
    function injectIntoSettingsDropdown(menu) {
        if (!menu || menu.getAttribute("data-otd-android-injected") === "1") return;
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

        // Remove upstream Release Page link (moved into About OldTweetDeck) & desktop-only Keyboard shortcuts
        var toRemove = [
            menu.querySelector(".release-notes-item"),
            menu.querySelector('[data-action="keyboardShortcutList"]')
        ];
        for (var i = 0; i < toRemove.length; i++) {
            var li = toRemove[i] ? toRemove[i].closest("li") : null;
            if (li && li.parentNode === ul) ul.removeChild(li);
        }

        // Remove duplicate TweetDeck "Log out" item & its preceding divider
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

    /* ----------------------------------------------------------------------
     * 2. Full-Screen Settings + About OldTweetDeck Tab
     * ---------------------------------------------------------------------- */
    function buildAboutPanelHtml() {
        var info = getAppInfo();
        return '' +
            '<div class="otd-about-panel">' +
                '<div class="otd-about-hero">' +
                    '<div class="otd-about-logo" aria-hidden="true">' +
                        '<svg viewBox="0 0 24 24" width="32" height="32" fill="currentColor">' +
                            '<path d="M22.46 6c-.77.35-1.6.58-2.46.69.88-.53 1.56-1.37 1.88-2.38-.83.5-1.75.85-2.72 1.05C18.37 4.5 17.26 4 16 4c-2.35 0-4.27 1.92-4.27 4.29 0 .34.04.67.11.98C8.28 9.09 5.11 7.38 3 4.79c-.37.63-.58 1.37-.58 2.15 0 1.49.75 2.81 1.91 3.56-.71 0-1.37-.2-1.95-.5v.03c0 2.08 1.48 3.82 3.44 4.21a4.22 4.22 0 0 1-1.93.07 4.28 4.28 0 0 0 4 2.98 8.521 8.521 0 0 1-5.33 1.84c-.34 0-.68-.02-1.02-.06C3.44 20.29 5.7 21 8.12 21 16 21 20.33 14.46 20.33 8.79c0-.19 0-.37-.01-.56.84-.6 1.56-1.36 2.14-2.23z"/>' +
                        '</svg>' +
                    '</div>' +
                    '<div class="otd-about-hero-text">' +
                        '<h3>OldTweetDeck Android</h3>' +
                        '<p>Version ' + info.versionName + '</p>' +
                    '</div>' +
                '</div>' +

                '<div class="otd-about-section-label">Developer</div>' +
                '<a class="otd-about-dev-card" href="https://github.com/geoffreymainadigital" target="_blank" rel="noopener noreferrer">' +
                    '<img class="otd-about-dev-avatar" src="https://github.com/geoffreymainadigital.png?size=96" alt="GMD" onerror="this.style.display=\'none\'">' +
                    '<div class="otd-about-dev-info">' +
                        '<div class="otd-about-dev-name">GMD</div>' +
                        '<div class="otd-about-dev-meta">@geoffreymainadigital · Developer and maintainer</div>' +
                    '</div>' +
                    '<span class="otd-about-chevron" aria-hidden="true">›</span>' +
                '</a>' +

                '<div class="otd-about-section-label">Project &amp; Credits</div>' +
                '<div class="otd-about-group">' +
                    '<div class="otd-about-row-item otd-about-row-static">' +
                        '<div>' +
                            '<div class="otd-about-row-title">Source Code</div>' +
                            '<div class="otd-about-row-sub">Private repository (not yet public)</div>' +
                        '</div>' +
                    '</div>' +
                    '<a class="otd-about-row-item" href="https://github.com/dimdenGD/OldTweetDeck" target="_blank" rel="noopener noreferrer">' +
                        '<div>' +
                            '<div class="otd-about-row-title">Original Project</div>' +
                            '<div class="otd-about-row-sub">OldTweetDeck by dimdenGD</div>' +
                        '</div>' +
                        '<span class="otd-about-chevron" aria-hidden="true">›</span>' +
                    '</a>' +
                '</div>' +

                '<div class="otd-about-section-label">Legal &amp; Privacy</div>' +
                '<div class="otd-about-group">' +
                    '<div class="otd-about-row-item otd-about-row-static">' +
                        '<div>' +
                            '<div class="otd-about-row-title">License</div>' +
                            '<div class="otd-about-row-sub">MIT License</div>' +
                        '</div>' +
                    '</div>' +
                    '<details class="otd-about-licences">' +
                        '<summary class="otd-about-row-item">' +
                            '<div>' +
                                '<div class="otd-about-row-title">Open-Source Licences</div>' +
                                '<div class="otd-about-row-sub">Third-party libraries and notices</div>' +
                            '</div>' +
                            '<span class="otd-about-chevron" aria-hidden="true">›</span>' +
                        '</summary>' +
                        '<ul class="otd-about-list">' +
                            '<li><strong>OldTweetDeck</strong> (dimdenGD) — MIT License</li>' +
                            '<li><strong>AndroidX Core, AppCompat &amp; Browser</strong> — Apache License 2.0</li>' +
                            '<li><strong>Material Components for Android</strong> — Apache License 2.0</li>' +
                            '<li><strong>Kotlin Standard Library</strong> — Apache License 2.0</li>' +
                        '</ul>' +
                    '</details>' +
                    '<div class="otd-about-row-item otd-about-row-static">' +
                        '<div class="otd-about-row-sub">Session cookies and column preferences stay locally on this device. No analytics or telemetry. Unofficial client, not affiliated with X Corp.</div>' +
                    '</div>' +
                '</div>' +

                '<div class="otd-about-coffee-wrap">' +
                    '<a class="otd-coffee-btn" href="https://ko-fi.com/gmdke" target="_blank" rel="noopener noreferrer">Buy Me a Coffee</a>' +
                '</div>' +
            '</div>';
    }

    function cleanGeneralSettings(modal) {
        if (!modal) return;
        var pane = modal.querySelector(".mdl-column-lrg") || modal.querySelector(".mdl-col-settings");
        if (!pane) return;

        var isGeneralTab = !!pane.querySelector('input[name="theme"]');

        // Ensure General-only action row never appears on Link Shortening or Mute tabs
        var existingRow = pane.querySelector(".otd-general-actions-row");
        if (!isGeneralTab) {
            if (existingRow) existingRow.remove();
            return;
        }

        // 1. Clean up OldTweetDeck-suffixed checkbox labels (shared across Light & Dark themes)
        var walker = document.createTreeWalker(pane, NodeFilter.SHOW_TEXT, null, false);
        var textNode;
        while ((textNode = walker.nextNode())) {
            var val = textNode.nodeValue || "";
            if (val.indexOf("Enable tweet auto expand") !== -1) {
                textNode.nodeValue = val.replace(/Enable tweet auto expand\s*\(OldTweetDeck\)/i, "Automatically expand tweets");
            } else if (val.indexOf("Show all replies in home column") !== -1) {
                textNode.nodeValue = val.replace(/Show all replies in home column\s*\(OldTweetDeck\)/i, "Show all replies in Home column");
            }
        }

        // 2. Hide inherited web-client attribution & web version footer
        var candidates = pane.querySelectorAll("p, div, span");
        for (var c = 0; c < candidates.length; c++) {
            var el = candidates[c];
            if (el.querySelector("input, form, fieldset, label")) continue;
            var t = (el.textContent || "").trim();
            if (t.indexOf("Using OldTweetDeck by dimden") !== -1 || t.indexOf("oldtweetdeck (web)") !== -1) {
                el.style.display = "none";
            }
        }

        // 3. Remove visible Import state / Export state controls (no Configuration Backup section)
        var buttons = pane.querySelectorAll("button, a.btn, input[type='button']");
        for (var b = 0; b < buttons.length; b++) {
            var bt = (buttons[b].textContent || buttons[b].value || "").trim().toLowerCase();
            if (bt === "import state" || bt === "export state") {
                buttons[b].style.display = "none";
            }
        }

        // 4. Add balanced Reload TweetDeck + Buy Me a Coffee action row (once, General tab only)
        if (!existingRow) {
            var row = document.createElement("div");
            row.className = "otd-general-actions-row";

            var reloadBtn = document.createElement("button");
            reloadBtn.type = "button";
            reloadBtn.className = "otd-action-btn otd-reload-btn";
            reloadBtn.textContent = "Reload TweetDeck";
            reloadBtn.addEventListener("click", function (e) {
                e.preventDefault();
                var br = getBridge();
                if (br && typeof br.reloadApp === "function") br.reloadApp();
                else window.location.reload();
            });

            var coffeeBtn = document.createElement("a");
            coffeeBtn.className = "otd-action-btn otd-coffee-btn";
            coffeeBtn.href = "https://ko-fi.com/gmdke";
            coffeeBtn.target = "_blank";
            coffeeBtn.rel = "noopener noreferrer";
            coffeeBtn.textContent = "Buy Me a Coffee";

            row.appendChild(reloadBtn);
            row.appendChild(coffeeBtn);
            pane.appendChild(row);
        }
    }

    function enhanceSettingsModal(modal) {
        if (!modal) return;
        cleanGeneralSettings(modal);
        if (modal.querySelector(".otd-settings-about-tab")) return;
        var tabList = modal.querySelector(".mdl-column-sml .lst-group");
        var contentPane = modal.querySelector(".mdl-column-lrg") || modal.querySelector(".mdl-col-settings");
        var header = modal.querySelector(".mdl-header");
        if (!tabList || !contentPane || !header) return;

        modal.classList.add("otd-fullscreen-settings");

        // Add clear Back button to header
        if (!header.querySelector(".otd-settings-back-btn")) {
            var backBtn = document.createElement("button");
            backBtn.type = "button";
            backBtn.className = "otd-settings-back-btn";
            backBtn.setAttribute("aria-label", "Back");
            backBtn.textContent = "← Back";
            backBtn.addEventListener("click", function (e) {
                e.preventDefault();
                e.stopPropagation();
                var closeLink = modal.querySelector(".mdl-dismiss") || modal.querySelector('[data-action="dismiss"]');
                if (closeLink) closeLink.click();
            });
            header.insertBefore(backBtn, header.firstChild);
        }

        // Create dedicated About panel container (sibling to native content inside .mdl-content)
        var mdlContent = modal.querySelector(".mdl-content");
        var aboutContainer = document.createElement("div");
        aboutContainer.className = "otd-about-container is-hidden";
        aboutContainer.innerHTML = buildAboutPanelHtml();
        if (mdlContent) {
            mdlContent.appendChild(aboutContainer);
        }

        // Add 4th tab: About
        var aboutLi = document.createElement("li");
        aboutLi.className = "otd-settings-about-tab";
        var aboutLink = document.createElement("a");
        aboutLink.href = "#";
        aboutLink.className = "list-link";
        aboutLink.textContent = "About";
        aboutLi.appendChild(aboutLink);
        tabList.appendChild(aboutLi);

        function showNativeTab() {
            aboutLi.classList.remove("selected");
            aboutContainer.classList.add("is-hidden");
            contentPane.classList.remove("is-hidden");
        }

        function showAboutTab(e) {
            if (e) {
                e.preventDefault();
                e.stopPropagation();
            }
            var items = tabList.querySelectorAll("li");
            for (var i = 0; i < items.length; i++) {
                items[i].classList.remove("selected");
            }
            aboutLi.classList.add("selected");
            contentPane.classList.add("is-hidden");
            aboutContainer.classList.remove("is-hidden");
            aboutContainer.scrollTop = 0;
        }

        aboutLink.addEventListener("click", showAboutTab);

        // When any native tab is clicked, hide About and restore native pane
        var nativeLinks = tabList.querySelectorAll("li:not(.otd-settings-about-tab) a");
        for (var j = 0; j < nativeLinks.length; j++) {
            nativeLinks[j].addEventListener("click", showNativeTab);
        }
    }

    /* ----------------------------------------------------------------------
     * 3. Messages Column Stuck-Loading Guard & Retry UI
     * ---------------------------------------------------------------------- */
    var dmWatchTimers = new WeakMap();

    function checkMessagesColumns() {
        var cols = document.querySelectorAll(".column-type-message");
        for (var i = 0; i < cols.length; i++) {
            (function (col) {
                var hasItems = col.querySelectorAll(".stream-item, .js-stream-item, .dm-thread-item").length > 0;
                var existingBanner = col.querySelector(".otd-dm-status-banner");
                if (hasItems) {
                    if (existingBanner) existingBanner.remove();
                    var t = dmWatchTimers.get(col);
                    if (t) {
                        clearTimeout(t);
                        dmWatchTimers.delete(col);
                    }
                    return;
                }

                if (!dmWatchTimers.has(col) && !existingBanner) {
                    var timer = setTimeout(function () {
                        dmWatchTimers.delete(col);
                        var stillEmpty = col.querySelectorAll(".stream-item, .js-stream-item, .dm-thread-item").length === 0;
                        if (!stillEmpty || col.querySelector(".otd-dm-status-banner")) return;

                        var dmStatus = window.__OTD_DM_STATUS__ || null;
                        var detail = "Messages took too long to load.";
                        if (dmStatus && dmStatus.status && dmStatus.status >= 400) {
                            detail = "X returned HTTP " + dmStatus.status + " for Direct Messages (" + dmStatus.endpoint + ").";
                        } else if (dmStatus && dmStatus.status === 200 && dmStatus.length === 0) {
                            detail = "X returned an empty Direct Messages response.";
                        }

                        var scroller = col.querySelector(".column-scroller") || col.querySelector(".column-content") || col;
                        var spinner = col.querySelector(".js-stream-loading, .column-message, .spinner-centered");
                        if (spinner) spinner.style.display = "none";

                        var banner = document.createElement("div");
                        banner.className = "otd-dm-status-banner";
                        banner.innerHTML = '' +
                            '<div class="otd-dm-status-title">Messages Unavailable</div>' +
                            '<div class="otd-dm-status-detail">' + detail + '</div>' +
                            '<button type="button" class="otd-dm-retry-btn">Retry Messages</button>';

                        var retryBtn = banner.querySelector(".otd-dm-retry-btn");
                        retryBtn.addEventListener("click", function () {
                            banner.remove();
                            if (spinner) spinner.style.display = "";
                            var b = getBridge();
                            if (b && typeof b.reloadApp === "function") b.reloadApp();
                            else window.location.reload();
                        });
                        scroller.appendChild(banner);
                    }, 12000);
                    dmWatchTimers.set(col, timer);
                }
            })(cols[i]);
        }
    }

    /* ----------------------------------------------------------------------
     * 4. Branded App Startup Timeout Safeguard
     * ---------------------------------------------------------------------- */
    function initStartupSafeguard() {
        var retryBtn = document.querySelector(".js-otd-startup-retry");
        if (retryBtn && !retryBtn.getAttribute("data-bound")) {
            retryBtn.setAttribute("data-bound", "1");
            retryBtn.addEventListener("click", function () {
                var b = getBridge();
                if (b && typeof b.reloadApp === "function") b.reloadApp();
                else window.location.reload();
            });
        }
        setTimeout(function () {
            var loading = document.querySelector(".js-app-loading");
            if (loading && !loading.classList.contains("is-hidden") && loading.offsetParent !== null) {
                var statusEl = loading.querySelector(".js-otd-startup-status");
                var btn = loading.querySelector(".js-otd-startup-retry");
                if (statusEl) statusEl.textContent = "Taking longer than expected. Check your connection or reload.";
                if (btn) btn.style.display = "inline-block";
            }
        }, 18000);
    }

    function persistThemePreference() {
        try {
            var isDark = document.documentElement && document.documentElement.classList.contains("dark");
            localStorage.setItem("otd_last_theme", isDark ? "dark" : "light");
        } catch (_) {}
    }

    function hideStartupIfReady() {
        var app = document.querySelector(".js-app");
        var loading = document.querySelector(".js-app-loading");
        if (app && !app.classList.contains("is-hidden") && loading) {
            loading.style.display = "none";
            loading.style.pointerEvents = "none";
            loading.classList.add("is-hidden");
            persistThemePreference();
        }
    }

    function scanDom() {
        hideStartupIfReady();
        persistThemePreference();
        var menus = document.querySelectorAll(".dropdown-menu");
        for (var i = 0; i < menus.length; i++) {
            injectIntoSettingsDropdown(menus[i]);
        }
        var settingsModals = document.querySelectorAll(".settings-modal");
        for (var j = 0; j < settingsModals.length; j++) {
            enhanceSettingsModal(settingsModals[j]);
        }
        checkMessagesColumns();
    }

    var observer = new MutationObserver(function (mutations) {
        for (var i = 0; i < mutations.length; i++) {
            if (mutations[i].addedNodes && mutations[i].addedNodes.length > 0) {
                scanDom();
                break;
            }
        }
    });

    function startObserver() {
        if (document.body) {
            observer.observe(document.body, { childList: true, subtree: true });
            scanDom();
            initStartupSafeguard();
        } else {
            setTimeout(startObserver, 100);
        }
    }

    startObserver();
})();
