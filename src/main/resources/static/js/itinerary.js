(() => {
    "use strict";
    document.querySelectorAll('[data-bs-toggle="tab"]').forEach((tab) => {
        tab.addEventListener("shown.bs.tab", () => {
            const target = document.querySelector(tab.dataset.bsTarget);
            target?.querySelectorAll(".reveal").forEach((element) => element.classList.add("visible"));
            const map = document.getElementById("tripMap");
            if (map && window.innerWidth < 992) map.scrollIntoView({ block: "nearest" });
        });
    });
})();
