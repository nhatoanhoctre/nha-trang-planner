(() => {
    "use strict";

    const header = document.getElementById("siteHeader");
    const updateHeader = () => header?.classList.toggle("scrolled", window.scrollY > 30);
    updateHeader();
    window.addEventListener("scroll", updateHeader, { passive: true });

    const observer = "IntersectionObserver" in window
        ? new IntersectionObserver((entries) => {
            entries.forEach((entry) => {
                if (entry.isIntersecting) {
                    entry.target.classList.add("visible");
                    observer.unobserve(entry.target);
                }
            });
        }, { threshold: 0.12 })
        : null;
    document.querySelectorAll(".reveal").forEach((element) => {
        if (observer) observer.observe(element); else element.classList.add("visible");
    });

    window.addEventListener("offline", () => showNetworkToast("Bạn đang ngoại tuyến. Một số ảnh và bản đồ có thể chưa tải được."));

    function showNetworkToast(message) {
        const toast = document.createElement("div");
        toast.className = "position-fixed bottom-0 start-50 translate-middle-x alert alert-warning shadow mb-5";
        toast.style.zIndex = "2000";
        toast.setAttribute("role", "status");
        toast.textContent = message;
        document.body.appendChild(toast);
        setTimeout(() => toast.remove(), 5000);
    }

    async function initializeMap() {
        const mapElement = document.getElementById("tripMap");
        if (!mapElement || typeof L === "undefined") return;
        const map = L.map(mapElement, { scrollWheelZoom: false }).setView([12.245, 109.19], 12.5);
        L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
            maxZoom: 19,
            attribution: "&copy; OpenStreetMap contributors"
        }).addTo(map);

        const types = ["HOTEL", "RESTAURANT", "ATTRACTION"];
        try {
            const payloads = await Promise.all(types.map((type) => fetch(`/api/places?type=${type}`).then(checkResponse).then((response) => response.json())));
            const places = payloads.flatMap((payload) => payload.data || []);
            const bounds = [];
            places.forEach((place) => {
                if (place.latitude == null || place.longitude == null) return;
                const color = place.placeType === "HOTEL" ? "#0F4C5C" : place.placeType === "RESTAURANT" ? "#F27D60" : "#2A9D8F";
                const marker = L.circleMarker([Number(place.latitude), Number(place.longitude)], {
                    radius: 8, color: "#fff", weight: 2, fillColor: color, fillOpacity: 1
                }).addTo(map);
                const popup = document.createElement("div");
                const title = document.createElement("strong");
                title.textContent = place.name;
                const address = document.createElement("small");
                address.style.display = "block";
                address.style.margin = "5px 0";
                address.textContent = place.address;
                const button = document.createElement("button");
                button.className = "btn btn-sm btn-ocean js-place-detail";
                button.dataset.placeId = String(place.id);
                button.textContent = "Xem chi tiết";
                popup.append(title, address, button);
                marker.bindPopup(popup);
                bounds.push([Number(place.latitude), Number(place.longitude)]);
            });
            if (bounds.length > 1) map.fitBounds(bounds, { padding: [22, 22] });
        } catch (error) {
            mapElement.innerHTML = '<div class="h-100 d-flex align-items-center justify-content-center p-4 text-center text-muted">Không tải được bản đồ. Bạn vẫn có thể dùng nút Google Maps tại từng địa điểm.</div>';
        }
    }

    function checkResponse(response) {
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        return response;
    }

    initializeMap();
})();
