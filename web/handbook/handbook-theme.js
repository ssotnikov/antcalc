// Restore the explicit choice before styles render the page.
try {
    const theme = JSON.parse(localStorage.getItem("antcalc-handbook-theme"));
    if (theme === "light" || theme === "dark") document.documentElement.dataset.theme = theme;
} catch {
    // The styles follow the system theme if storage is unavailable or invalid.
}
