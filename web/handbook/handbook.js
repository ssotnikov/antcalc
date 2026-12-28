function readStorage(key, fallback) {
    try {
        return JSON.parse(localStorage.getItem(key)) ?? fallback;
    } catch {
        return fallback;
    }
}

function writeStorage(key, value) {
    try {
        localStorage.setItem(key, JSON.stringify(value));
    } catch {
        // The current page remains usable when persistent storage is unavailable.
    }
}

const root = document.documentElement;
const footer = document.querySelector(".handbook-footer");
if (footer && typeof ResizeObserver === "function") {
    const reserveFooterSpace = () => {
        root.style.setProperty("--handbook-footer-height", `${footer.getBoundingClientRect().height}px`);
    };
    reserveFooterSpace();
    new ResizeObserver(reserveFooterSpace).observe(footer, {box: "border-box"});
}
const stateKeys = ["q", "family", "band", "use", "bookmarks"];
function readCatalogParams() {
    const params = new URL(location.href).searchParams;
    return new URLSearchParams(stateKeys.filter(key => params.has(key)).map(key => [key, params.get(key)]));
}

// Keep the chosen views when the language switch replaces the article.
const hexbeam = {angle: "top", band: "20", photo: "top"};

function initializeHexbeam(panel) {
    const bands = panel.querySelectorAll("[data-band-choice]");
    const angles = panel.querySelectorAll("[data-angle]");
    const diagrams = panel.querySelectorAll("[data-diagram]");
    function update() {
        for (const button of bands) button.setAttribute("aria-pressed", button.dataset.bandChoice === hexbeam.band);
        for (const button of angles) button.setAttribute("aria-pressed", button.dataset.angle === hexbeam.angle);
        for (const diagram of diagrams) {
            diagram.hidden = diagram.dataset.diagram !== hexbeam.angle;
            for (const wire of diagram.querySelectorAll("[data-wire]")) {
                wire.classList.toggle("selected", wire.dataset.wire === hexbeam.band);
            }
        }
    }
    for (const button of bands) button.addEventListener("click", () => {
        hexbeam.band = button.dataset.bandChoice;
        update();
    });
    for (const button of angles) button.addEventListener("click", () => {
        hexbeam.angle = button.dataset.angle;
        update();
    });
    for (const controls of panel.querySelectorAll(".view-options")) controls.hidden = false;
    update();
}

function initializeHandbookPage(signal) {
    const themeButton = document.querySelector("#theme");
    themeButton.inert = false;
    themeButton.addEventListener("click", () => {
        const active = root.dataset.theme ?? (matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light");
        root.dataset.theme = active === "dark" ? "light" : "dark";
        writeStorage("antcalc-handbook-theme", root.dataset.theme);
    });

    const bookmarkKey = "antcalc-handbook-bookmarks";
    for (const selector of document.querySelectorAll("[data-vee-star]")) {
        const buttons = [...selector.querySelectorAll("[data-vee-pair]")];
        const diagrams = selector.querySelectorAll("[data-vee-diagram]");
        const statuses = selector.querySelectorAll("[data-vee-status]");
        buttons.forEach((button, index) => {
            button.addEventListener("click", () => {
                buttons.forEach((choice, current) => {
                    const active = current === index;
                    choice.setAttribute("aria-pressed", String(active));
                    diagrams[current].hidden = !active;
                    statuses[current].hidden = !active;
                });
            });
        });
        selector.querySelector("[data-vee-controls]").hidden = false;
    }
    const bookmarkButtons = [...document.querySelectorAll("[data-bookmark]")];
    function loadBookmarks(fallback = []) {
        const stored = readStorage(bookmarkKey, fallback);
        return new Set(Array.isArray(stored) ? stored : []);
    }
    let bookmarks = loadBookmarks();

    function updateBookmarkButtons() {
        for (const bookmark of bookmarkButtons) {
            const selected = bookmarks.has(bookmark.dataset.bookmark);
            const label = selected ? bookmark.dataset.remove : bookmark.dataset.add;
            bookmark.setAttribute("aria-pressed", String(selected));
            if (bookmark.hasAttribute("data-compact-bookmark")) {
                bookmark.textContent = selected ? "★" : "☆";
                const title = bookmark.closest("[data-entry]").querySelector("h3").textContent;
                bookmark.setAttribute("aria-label", `${label} · ${title}`);
                bookmark.title = label;
            } else {
                bookmark.querySelector('[data-action-label]').textContent = label;
            }
        }
    }
    for (const bookmark of bookmarkButtons) {
        bookmark.inert = false;
        bookmark.addEventListener("click", () => {
            const id = bookmark.dataset.bookmark;
            if (bookmarks.has(id)) bookmarks.delete(id);
            else bookmarks.add(id);
            writeStorage(bookmarkKey, [...bookmarks]);
            updateBookmarkButtons();
            renderCatalog?.();
            if (bookmark.closest("[data-entry][hidden]")) document.querySelector("#open-bookmarks").focus();
        });
    }
    updateBookmarkButtons();

    const savedScrollPrefix = "antcalc-handbook-scroll:";
    const stateLinks = [...document.querySelectorAll("[data-catalog-link]")].map(link => {
        const target = new URL(link.href);
        if (location.protocol === "file:" && target.pathname.endsWith("/")) target.pathname += "index.html";
        return {link, target};
    });

    function updateLinks(params) {
        for (const {link, target} of stateLinks) {
            const url = new URL(target);
            url.search = params;
            link.href = url.href;
        }
    }

    function saveListPosition() {
        try {
            sessionStorage.setItem(savedScrollPrefix + location.pathname + location.search, String(scrollY));
        } catch {
            // Native browser history still retains the scroll position when available.
        }
    }

    function restoreListPosition() {
        try {
            const key = savedScrollPrefix + location.pathname + location.search;
            const position = sessionStorage.getItem(key);
            if (position === null) return;
            sessionStorage.removeItem(key);
            requestAnimationFrame(() => requestAnimationFrame(() => scrollTo(0, Number(position))));
        } catch {
            // Storage is optional for using the catalog.
        }
    }

    function normalizeSearch(text) {
        return text.normalize("NFKC").toLowerCase().replaceAll("ё", "е").trim();
    }

    const catalog = document.querySelector("#catalog");
    let renderCatalog;
    let restoreFilters;
    if (catalog) {
        const controls = catalog.querySelector("#catalog-controls");
        const query = controls.elements.namedItem("q");
        const clearQuery = controls.querySelector("#clear-catalog-query");
        const filters = ["family", "band", "use"].map(key => controls.elements.namedItem(key));
        const dropdowns = enhanceCatalogFilters(filters, signal);
        const filterToggle = controls.querySelector(".filter-toggle");
        const filterLabel = filterToggle.querySelector("[data-filter-label]");
        filterToggle.addEventListener("click", () => {
            const expanded = filterToggle.getAttribute("aria-expanded") === "true";
            filterToggle.setAttribute("aria-expanded", String(!expanded));
            if (expanded) for (const dropdown of dropdowns.values()) dropdown.close();
        });
        const groups = [...catalog.querySelectorAll("[data-catalog-group]")].map(section => ({
            section,
            count: section.querySelector("[data-family-count]"),
            navigation: catalog.querySelector(`.catalog-sidebar a[href="#${section.id}"]`),
            entries: [...section.querySelectorAll("[data-entry]")].map(node => ({
                node, search: normalizeSearch(node.dataset.search),
            })),
        }));
        for (const { navigation } of groups) {
            navigation.addEventListener("click", event => {
                if (navigation.getAttribute("aria-disabled") === "true") event.preventDefault();
            });
        }
        const heading = catalog.querySelector("#catalog-title");
        const savedButton = catalog.querySelector("#open-bookmarks");
        const count = catalog.querySelector("#catalog-count");
        const empty = catalog.querySelector("#catalog-empty");
        let onlyBookmarks = false;

        function currentParams() {
            const params = new URLSearchParams();
            if (query.value.trim()) params.set("q", query.value.trim());
            for (const filter of filters) if (filter.value) params.set(filter.name, filter.value);
            if (onlyBookmarks) params.set("bookmarks", "1");
            return params;
        }

        renderCatalog = function () {
            clearQuery.hidden = query.value === "";
            const terms = normalizeSearch(query.value).split(/\s+/).filter(Boolean);
            const preferred = new Map();
            const matchesEntry = entry => {
                const data = entry.node.dataset;
                return (!onlyBookmarks || bookmarks.has(data.variantGroup || data.entry))
                    && terms.every(term => entry.search.includes(term))
                    && filters.every(filter => !filter.value || data[filter.name].split(" ").includes(filter.value));
            };
            for (const {entries} of groups) {
                for (const entry of entries) {
                    const {variantGroup, entry: id} = entry.node.dataset;
                    if (variantGroup && matchesEntry(entry) && (id === variantGroup || !preferred.has(variantGroup))) {
                        preferred.set(variantGroup, entry);
                    }
                }
            }
            let visible = 0;
            for (const group of groups) {
                let familyCount = 0;
                for (const entry of group.entries) {
                    const {variantGroup} = entry.node.dataset;
                    const matches = variantGroup ? preferred.get(variantGroup) === entry : matchesEntry(entry);
                    entry.node.hidden = !matches;
                    if (matches) familyCount++;
                }
                group.count.textContent = String(familyCount);
                group.section.hidden = familyCount === 0;
                group.navigation.setAttribute("aria-disabled", String(familyCount === 0));
                group.navigation.tabIndex = familyCount === 0 ? -1 : 0;
                visible += familyCount;
            }
            heading.textContent = onlyBookmarks ? heading.dataset.bookmarksLabel : heading.dataset.catalogLabel;
            catalog.querySelector(".catalog-credit").hidden = onlyBookmarks;
            const activeFilters = filters.filter(filter => filter.value).length;
            filterLabel.textContent = activeFilters ? `${filterLabel.dataset.filterLabel} (${activeFilters})` : filterLabel.dataset.filterLabel;
            savedButton.querySelector('[data-action-label]').textContent = onlyBookmarks ? savedButton.dataset.back : `${savedButton.dataset.label} (${bookmarks.size})`;
            savedButton.setAttribute("aria-pressed", String(onlyBookmarks));
            count.textContent = `${catalog.dataset.found} ${visible}`;
            empty.hidden = visible > 0;
            const message = empty.querySelector("p");
            message.textContent = onlyBookmarks && bookmarks.size === 0 ? message.dataset.noBookmarks : message.dataset.noResults;
            empty.querySelector("button").hidden = !query.value && filters.every(filter => !filter.value);
            for (const filter of filters) {
                controls.querySelector(`[data-clear="${filter.name}"]`).hidden = !filter.value;
                dropdowns.get(filter).update();
            }
            updateLinks(currentParams());
        };

        restoreFilters = function () {
            const params = readCatalogParams();
            query.value = (params.get("q") || "").slice(0, query.maxLength);
            for (const filter of filters) {
                filter.value = params.get(filter.name) || "";
                if (filter.selectedIndex < 0) filter.selectedIndex = 0;
            }
            onlyBookmarks = params.get("bookmarks") === "1";
            renderCatalog();
        };

        function applyFilters() {
            const url = new URL(location.href);
            url.search = currentParams();
            try {
                history.replaceState(history.state, "", url);
            } catch {
                // Controls still work when local-file navigation restricts history.
            }
            renderCatalog();
        }

        controls.addEventListener("submit", event => event.preventDefault());
        query.addEventListener("input", applyFilters);
        clearQuery.addEventListener("pointerdown", event => {
            if (document.activeElement === query) event.preventDefault();
        });
        clearQuery.addEventListener("click", () => {
            query.value = "";
            query.focus({preventScroll: true});
            applyFilters();
        });
        for (const filter of filters) {
            filter.addEventListener("change", applyFilters);
            controls.querySelector(`[data-clear="${filter.name}"]`).addEventListener("click", () => {
                filter.value = "";
                applyFilters();
                const dropdown = dropdowns.get(filter);
                dropdown.close();
                dropdown.trigger.focus();
            });
        }
        savedButton.addEventListener("click", () => {
            onlyBookmarks = !onlyBookmarks;
            applyFilters();
        });
        empty.querySelector("button").addEventListener("click", () => {
            query.value = "";
            for (const filter of filters) filter.value = "";
            applyFilters();
            query.focus();
        });
        for (const {link} of stateLinks) {
            if (!link.closest(".language-switch")) link.addEventListener("click", saveListPosition);
        }
        controls.inert = false;
        restoreFilters();
    } else {
        updateLinks(readCatalogParams());
    }

    function refreshBookmarks() {
        bookmarks = loadBookmarks([...bookmarks]);
        updateBookmarkButtons();
        renderCatalog?.();
    }
    addEventListener("pageshow", event => {
        refreshBookmarks();
        if (catalog && !event.persisted) restoreListPosition();
    }, {signal});
    addEventListener("storage", event => {
        if (event.key === bookmarkKey || event.key === null) refreshBookmarks();
    }, {signal});

    const panel = document.querySelector("[data-hexbeam]");
    if (panel) initializeHexbeam(panel);
    const photos = document.querySelectorAll(".gallery [data-view-image]");
    const choices = document.querySelectorAll("[data-photo]");
    function selectPhoto(view) {
        hexbeam.photo = view;
        choices.forEach((button, index) => {
            const active = button.dataset.photo === view;
            button.setAttribute("aria-pressed", active);
            photos[index].hidden = !active;
        });
    }
    if (choices.length) {
        selectPhoto(hexbeam.photo);
        for (const button of choices) button.addEventListener("click", () => selectPhoto(button.dataset.photo));
        document.querySelector(".gallery .view-options").hidden = false;
    }

    const viewer = document.querySelector("#image-viewer");
    if (viewer && typeof viewer.showModal === "function") {
        const viewport = viewer.querySelector(".zoom");
        const zoomOut = viewer.querySelector('[data-zoom="-0.5"]');
        const zoomIn = viewer.querySelector('[data-zoom="0.5"]');
        const minZoom = 1;
        const maxZoom = 3;
        let subject;
        let zoom = minZoom;
        let drag = null;

        function setZoom(value) {
            zoom = Math.min(maxZoom, Math.max(minZoom, value));
            subject.style.width = `${zoom * 100}%`;
            viewport.toggleAttribute("data-pannable", zoom > minZoom);
            const focused = document.activeElement;
            if ((focused === zoomOut && zoom === minZoom) || (focused === zoomIn && zoom === maxZoom)) {
                viewport.focus({preventScroll: true});
            }
            zoomOut.disabled = zoom === minZoom;
            zoomIn.disabled = zoom === maxZoom;
        }

        let galleryActive = false;
        const photoButtons = viewer.querySelectorAll("[data-switch-photo]");
        function openViewer(content, label, isScheme, gallery = false) {
            galleryActive = gallery;
            for (const button of photoButtons) button.hidden = !gallery;
            subject = content;
            viewport.replaceChildren(subject);
            setZoom(minZoom);
            viewer.classList.toggle("diagram-viewer", isScheme);
            viewer.setAttribute("aria-label", label);
            if (!viewer.open) viewer.showModal();
            viewport.scrollTo(0, 0);
        }

        function switchPhoto() {
            selectPhoto(hexbeam.photo === "top" ? "side" : "top");
            const image = document.querySelector(".gallery a:not([hidden]) img").cloneNode(true);
            openViewer(image, image.alt, false, true);
        }
        for (const button of photoButtons) button.addEventListener("click", switchPhoto);
        for (const link of document.querySelectorAll("[data-view-image]")) {
            link.addEventListener("click", event => {
                if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
                event.preventDefault();
                const image = link.querySelector("img").cloneNode(true);
                openViewer(image, image.alt, false, Boolean(link.closest(".gallery")));
            });
        }
        for (const button of document.querySelectorAll("[data-view-scheme]")) {
            button.addEventListener("click", () => {
                const diagram = button.querySelector("svg").cloneNode(true);
                openViewer(diagram, button.getAttribute("aria-label"), true);
            });
        }
        for (const control of [zoomOut, zoomIn]) {
            control.addEventListener("click", () => setZoom(zoom + Number(control.dataset.zoom)));
        }

        const arrowSteps = {ArrowLeft: [-48, 0], ArrowRight: [48, 0], ArrowUp: [0, -48], ArrowDown: [0, 48]};
        viewer.addEventListener("keydown", event => {
            const step = arrowSteps[event.key];
            if (!Array.isArray(step) || event.altKey || event.ctrlKey || event.metaKey) return;
            if (zoom === minZoom) {
                if (galleryActive && step[0]) {
                    event.preventDefault();
                    switchPhoto();
                }
                return;
            }
            event.preventDefault();
            viewport.scrollBy(...step);
        });

        viewport.addEventListener("pointerdown", event => {
            if (event.pointerType !== "mouse" || event.button !== 0 || zoom === minZoom || !subject.contains(event.target)) return;
            event.preventDefault();
            viewport.setPointerCapture(event.pointerId);
            drag = {x: event.clientX, y: event.clientY, left: viewport.scrollLeft, top: viewport.scrollTop};
            viewport.toggleAttribute("data-dragging", true);
        });
        viewport.addEventListener("pointermove", event => {
            if (!drag || !viewport.hasPointerCapture(event.pointerId)) return;
            viewport.scrollTo(drag.left + drag.x - event.clientX, drag.top + drag.y - event.clientY);
        });
        viewport.addEventListener("lostpointercapture", () => {
            drag = null;
            viewport.removeAttribute("data-dragging");
        });
    }
    return restoreFilters;
}

function enhanceCatalogFilters(selects, signal) {
    const pickers = new Map();
    let openPicker = null;

    for (const select of selects) {
        const label = select.labels[0];
        const control = select.parentElement;
        const reset = control.querySelector("[data-clear]");
        reset.classList.add("filter-reset");
        const wrapper = document.createElement("div");
        wrapper.className = "filter-picker";
        const field = document.createElement("div");
        field.className = "filter-field-line";

        const trigger = document.createElement("button");
        trigger.className = "filter-trigger";
        trigger.id = select.id + "-trigger";
        trigger.type = "button";
        trigger.setAttribute("role", "combobox");
        trigger.setAttribute("aria-haspopup", "listbox");
        trigger.setAttribute("aria-expanded", "false");

        const value = document.createElement("span");
        value.className = "filter-value";
        value.id = select.id + "-value";
        label.id = select.id + "-label";
        label.htmlFor = trigger.id;
        trigger.setAttribute("aria-labelledby", label.id + " " + value.id);
        const chevron = document.createElement("span");
        chevron.className = "filter-chevron";
        chevron.setAttribute("aria-hidden", "true");
        trigger.append(value, chevron);

        const menu = document.createElement("div");
        menu.className = "filter-options";
        menu.id = select.id + "-options";
        menu.setAttribute("role", "listbox");
        menu.setAttribute("aria-labelledby", label.id);
        menu.hidden = true;
        trigger.setAttribute("aria-controls", menu.id);

        const options = [...select.options].map((option, index) => {
            const item = document.createElement("div");
            item.className = "filter-option";
            item.id = select.id + "-option-" + index;
            item.setAttribute("role", "option");
            item.textContent = option.textContent;
            item.addEventListener("pointerdown", event => {
                if (event.pointerType === "mouse") event.preventDefault();
            });
            item.addEventListener("click", () => selectOption(index));
            menu.append(item);
            return item;
        });

        let active = 0;
        let inputMode = "neutral";
        let lastPointer = null;
        let typed = "";
        let lastTyped = 0;
        let inlineReturnPosition = null;

        function updateTooltip() {
            if (value.scrollWidth > value.clientWidth) trigger.title = value.textContent;
            else trigger.removeAttribute("title");
        }

        function update() {
            const current = select.selectedIndex < 0 ? 0 : select.selectedIndex;
            value.textContent = options[current].textContent;
            updateTooltip();
            options.forEach((item, index) => {
                item.setAttribute("aria-selected", String(index === current));
            });
        }

        function viewportEdges() {
            return {
                top: document.querySelector("header")?.getBoundingClientRect().bottom ?? 0,
                bottom: document.querySelector("footer")?.getBoundingClientRect().top ?? innerHeight,
            };
        }

        function place() {
            if (wrapper.dataset.placement === "inline") return;
            const box = trigger.getBoundingClientRect();
            const { top, bottom } = viewportEdges();
            if (box.bottom <= top || box.top >= bottom) {
                close();
                return;
            }
            const height = menu.offsetHeight;
            if (height <= bottom - box.bottom) wrapper.dataset.placement = "below";
            else if (height <= box.top - top) wrapper.dataset.placement = "above";
            else {
                wrapper.dataset.placement = "inline";
                const list = menu.getBoundingClientRect();
                const spare = bottom - top - list.height;
                if (list.bottom > bottom && list.top > top) {
                    const shift = spare >= 0 ? list.bottom - bottom : list.top - top;
                    if (shift > 0) {
                        inlineReturnPosition = scrollY;
                        scrollBy(0, shift);
                    }
                }
            }
        }

        function activate(index, mode = "keyboard") {
            options[active].classList.remove("filter-option-active");
            active = Math.max(0, Math.min(options.length - 1, index));
            inputMode = mode;
            const option = options[active];
            option.classList.toggle("filter-option-active", mode !== "neutral");
            trigger.setAttribute("aria-activedescendant", option.id);
            if (mode === "keyboard" && wrapper.dataset.placement === "inline") {
                const { top, bottom } = viewportEdges();
                const box = option.getBoundingClientRect();
                const shift = box.top < top ? box.top - top : Math.max(0, box.bottom - bottom);
                if (shift) {
                    inlineReturnPosition ??= scrollY;
                    scrollBy(0, shift);
                }
            }
        }

        function open(initial = Math.max(select.selectedIndex, 0)) {
            if (openPicker && openPicker !== picker) openPicker.close();
            openPicker = picker;
            typed = "";
            trigger.setAttribute("aria-expanded", "true");
            menu.hidden = false;
            place();
            if (!menu.hidden) activate(initial, "neutral");
        }

        function close() {
            if (openPicker === picker) openPicker = null;
            menu.hidden = true;
            trigger.setAttribute("aria-expanded", "false");
            trigger.removeAttribute("aria-activedescendant");
            options[active].classList.remove("filter-option-active");
            delete wrapper.dataset.placement;
            if (inlineReturnPosition !== null) {
                const position = inlineReturnPosition;
                inlineReturnPosition = null;
                requestAnimationFrame(() => { if (!openPicker) scrollTo(0, position); });
            }
        }

        function selectOption(index) {
            select.selectedIndex = index;
            close();
            select.dispatchEvent(new Event("change", { bubbles: true }));
            trigger.focus({ preventScroll: true });
        }

        menu.addEventListener("pointermove", event => {
            if (event.pointerType !== "mouse" || menu.hidden) return;
            const previous = lastPointer;
            lastPointer = { x: event.clientX, y: event.clientY };
            if (previous?.x === lastPointer.x && previous.y === lastPointer.y) return;
            const index = options.indexOf(event.target.closest(".filter-option"));
            if (index >= 0 && (inputMode !== "pointer" || active !== index)) activate(index, "pointer");
        });
        menu.addEventListener("pointerleave", () => {
            if (inputMode === "pointer" && !menu.hidden) activate(active, "neutral");
        });

        trigger.addEventListener("click", () => {
            if (menu.hidden) open();
            else close();
        });
        trigger.addEventListener("keydown", event => {
            const key = event.key;
            if (key === "Tab") {
                close();
                return;
            }
            if (key === "Escape" && !menu.hidden) {
                event.preventDefault();
                event.stopPropagation();
                close();
                return;
            }
            if (["ArrowDown", "ArrowUp", "Home", "End"].includes(key)) {
                event.preventDefault();
                const current = Math.max(select.selectedIndex, 0);
                const index = key === "Home" ? 0 : key === "End" ? options.length - 1
                    : menu.hidden ? current : active + (key === "ArrowDown" ? 1 : -1);
                if (menu.hidden) open(index);
                else activate(index);
                return;
            }
            if (["Enter", " "].includes(key) && !menu.hidden) {
                event.preventDefault();
                selectOption(active);
                return;
            }
            if (key.length === 1 && key !== " " && !event.ctrlKey && !event.altKey && !event.metaKey) {
                event.preventDefault();
                if (menu.hidden) open();
                const now = performance.now();
                typed = (now - lastTyped < 650 ? typed : "") + key.toLocaleLowerCase();
                lastTyped = now;
                const index = options.findIndex(item => item.textContent.trim().toLocaleLowerCase().startsWith(typed));
                if (index >= 0 && !menu.hidden) activate(index);
            }
        });

        const picker = { wrapper, trigger, update, close, place };
        pickers.set(select, picker);
        field.append(trigger, reset);
        wrapper.append(field, menu);
        control.insertBefore(wrapper, select);
        select.hidden = true;
        if (typeof ResizeObserver === "function") {
            const observer = new ResizeObserver(updateTooltip);
            observer.observe(value);
            signal.addEventListener("abort", () => observer.disconnect(), {once: true});
        }
        trigger.addEventListener("pointerenter", updateTooltip);
        update();
    }

    document.addEventListener("pointerdown", event => {
        if (openPicker && !openPicker.wrapper.contains(event.target)) openPicker.close();
    }, {signal});
    addEventListener("resize", () => openPicker?.place(), {signal});
    addEventListener("scroll", () => openPicker?.place(), {passive: true, signal});
    addEventListener("pagehide", () => openPicker?.close(), {signal});
    return pickers;
}

const pageRegion = document.querySelector("main");
const pageHeader = document.querySelector("body > header");
const localePages = new Map([[location.pathname, root.outerHTML]]);
let renderedPath = location.pathname;
let pageEvents = new AbortController();
let restoreCatalogFilters = initializeHandbookPage(pageEvents.signal);
let pendingLocale;

function visibleCatalogEntries() {
    const top = pageHeader.getBoundingClientRect().bottom;
    const bottom = footer.getBoundingClientRect().top;
    return [...pageRegion.querySelectorAll(".entry:not([hidden])")].filter(entry => {
        const rect = entry.getBoundingClientRect();
        return rect.bottom > top && rect.top < bottom;
    });
}

function localeScrollPosition() {
    if (scrollY === 0) return {scroll: 0};
    const visible = visibleCatalogEntries()[0] ??
        [...pageRegion.querySelectorAll("article h2[id]")].findLast(
            heading => heading.getBoundingClientRect().top <= pageHeader.getBoundingClientRect().bottom
        );
    return {
        entry: visible?.dataset.entry,
        section: visible?.id,
        offset: visible ? visible.getBoundingClientRect().top : 0,
        scroll: scrollY,
    };
}

function restoreLocaleScroll(position) {
    const target = position.entry
        ? pageRegion.querySelector(`[data-entry="${CSS.escape(position.entry)}"]:not([hidden])`)
        : position.section && document.getElementById(position.section);
    scrollTo(0, target ? scrollY + target.getBoundingClientRect().top - position.offset : position.scroll);
}

async function prepareLocaleImages(next, url) {
    const visible = new Set(visibleCatalogEntries().map(entry => entry.dataset.entry));
    const images = next.querySelectorAll(".entry img");
    const upcoming = images.length
        ? [...images].filter((img, index) => index < 3 || visible.has(img.closest("[data-entry]").dataset.entry))
        : [...next.querySelectorAll("article figure img")].slice(0, 1);
    const decoded = upcoming.map(img => {
        const preload = new Image();
        preload.src = new URL(img.getAttribute("src"), url).href;
        return preload.decode().catch(() => {});
    });
    let timer;
    try {
        await Promise.race([Promise.all(decoded), new Promise(resolve => { timer = setTimeout(resolve, 240); })]);
    } finally {
        clearTimeout(timer);
    }
}

async function switchHandbookLanguage(url, language, fromHistory = false, historyPosition = null) {
    pendingLocale?.abort();
    const request = new AbortController();
    pendingLocale = request;
    pageHeader.querySelector(".language-switch").setAttribute("aria-busy", "true");
    try {
        let markup = localePages.get(url.pathname);
        if (!markup) {
            const response = await fetch(url, {signal: request.signal, redirect: "error"});
            if (!response.ok) throw new Error("Handbook language page is unavailable");
            markup = await response.text();
        }
        const next = new DOMParser().parseFromString(markup, "text/html");
        const nextHeader = next.querySelector("body > header");
        const nextMain = next.querySelector("main");
        const nextFooter = next.querySelector(".handbook-footer");
        if (next.documentElement.lang !== language || next.documentElement.dataset.handbookBuild !== root.dataset.handbookBuild
            || !nextHeader || !nextMain || !nextFooter) throw new Error("Handbook language page changed");
        localePages.set(url.pathname, markup);
        await prepareLocaleImages(nextMain, url);
        if (request.signal.aborted) return;

        const position = historyPosition ?? localeScrollPosition();
        if (!fromHistory) {
            url.search = readCatalogParams();
            history.scrollRestoration = "manual";
            history.replaceState({...history.state, handbookScroll: position}, "");
            history.pushState({handbookScroll: position}, "", url);
        }
        renderedPath = url.pathname;
        pageEvents.abort();
        pageEvents = new AbortController();
        root.lang = language;
        document.title = next.title;
        for (const relation of ["canonical", "alternate"]) {
            const link = document.querySelector(`head link[rel="${relation}"]`);
            const nextLink = next.querySelector(`head link[rel="${relation}"]`);
            if (link && nextLink) {
                link.href = nextLink.getAttribute("href");
                if (relation === "alternate") link.hreflang = nextLink.hreflang;
            }
        }
        pageHeader.replaceChildren(...nextHeader.childNodes);
        pageRegion.replaceChildren(...nextMain.childNodes);
        footer.replaceChildren(...nextFooter.childNodes);
        restoreCatalogFilters = initializeHandbookPage(pageEvents.signal);
        restoreLocaleScroll(position);
        pageHeader.querySelector('[aria-current="page"]').focus({preventScroll: true});
    } catch (error) {
        if (request.signal.aborted) return;
        if (fromHistory || location.pathname === url.pathname) location.reload();
        else location.assign(url);
    } finally {
        if (pendingLocale === request) {
            pendingLocale = null;
            pageHeader.querySelector(".language-switch")?.removeAttribute("aria-busy");
        }
    }
}

pageHeader.addEventListener("click", event => {
    const link = event.target.closest(".language-switch a");
    if (!link || event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey
        || !["http:", "https:"].includes(location.protocol)) return;
    const url = new URL(link.href);
    if (url.origin !== location.origin) return;
    event.preventDefault();
    if (link.lang === root.lang) {
        pendingLocale?.abort();
        return;
    }
    url.hash = location.hash;
    void switchHandbookLanguage(url, link.lang);
});

addEventListener("popstate", event => {
    if (location.pathname === renderedPath) {
        pendingLocale?.abort();
        restoreCatalogFilters?.();
        if (event.state?.handbookScroll) restoreLocaleScroll(event.state.handbookScroll);
        return;
    }
    const url = new URL(location.href);
    const language = url.pathname.startsWith("/en/handbook/") ? "en" : "ru";
    void switchHandbookLanguage(url, language, true, event.state?.handbookScroll);
});

if (root.hasAttribute("data-count-handbook-visit") && location.protocol === "https:") {
    const recordVisit = () => {
        if (document.visibilityState !== "visible") return;
        document.removeEventListener("visibilitychange", recordVisit);
        void fetch("/__visits/handbook", {
            method: "POST",
            credentials: "omit",
            referrerPolicy: "origin",
            keepalive: true
        }).catch(() => {});
    };
    document.addEventListener("visibilitychange", recordVisit);
    recordVisit();
}
