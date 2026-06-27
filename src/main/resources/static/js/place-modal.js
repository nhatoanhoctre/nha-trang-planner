(() => {
    "use strict";
    const modalElement = document.getElementById("placeDetailModal");
    if (!modalElement || typeof bootstrap === "undefined") return;

    const modal = bootstrap.Modal.getOrCreateInstance(modalElement);
    const skeleton = document.getElementById("placeModalSkeleton");
    const content = document.getElementById("placeModalContent");
    const errorBox = document.getElementById("placeModalError");
    const slides = document.getElementById("placeModalSlides");
    const fallback = "/images/placeholders/place-default.svg";

    document.addEventListener("click", (event) => {
        const trigger = event.target.closest(".js-place-detail");
        if (!trigger) return;
        event.preventDefault();
        const id = trigger.dataset.placeId;
        if (id) openPlace(id);
    });

    modalElement.addEventListener("hidden.bs.modal", () => {
        window.destroyPlaceSwiper?.();
        slides.replaceChildren();
    });

    async function openPlace(id) {
        resetModal();
        modal.show();
        try {
            const detailPayload = await fetch(`/api/places/${encodeURIComponent(id)}`, {
                headers: { Accept: "application/json" }
            }).then(toJson);
            if (!detailPayload.success) throw new Error(detailPayload.message || "Không tải được địa điểm");
            let remoteImages = [];
            try {
                const imagePayload = await fetch(`/api/places/${encodeURIComponent(id)}/images`, {
                    headers: { Accept: "application/json" }
                }).then(toJson);
                remoteImages = imagePayload.data || [];
            } catch (imageError) {
                remoteImages = detailPayload.data.images || [];
            }
            renderPlace(detailPayload.data, remoteImages);
            skeleton.classList.add("d-none");
            content.classList.remove("d-none");
            requestAnimationFrame(() => window.initializePlaceSwiper?.());
        } catch (error) {
            skeleton.classList.add("d-none");
            content.classList.remove("d-none");
            errorBox.textContent = navigator.onLine
                ? "Không thể tải thông tin địa điểm. Vui lòng thử lại."
                : "Bạn đang ngoại tuyến. Hãy kiểm tra kết nối mạng.";
            errorBox.classList.remove("d-none");
        }
    }

    function resetModal() {
        window.destroyPlaceSwiper?.();
        skeleton.classList.remove("d-none");
        content.classList.add("d-none");
        errorBox.classList.add("d-none");
        errorBox.textContent = "";
        slides.replaceChildren();
    }

    function renderPlace(place, images) {
        setText("placeModalTitle", place.name);
        setText("placeModalType", translateType(place.placeType));
        setText("placeModalAddress", place.address);
        setText("placeModalDescription", place.fullDescription || place.shortDescription || "Thông tin đang cập nhật.");
        setText("placeModalHighlights", place.highlights || "Thông tin đang cập nhật.");
        setText("placeModalHours", place.openingHours || "Đang cập nhật");
        setText("placeModalPhone", place.phone || "Đang cập nhật");
        setText("placeModalReviewCount", place.reviewCount ? `${Number(place.reviewCount).toLocaleString("vi-VN")} lượt` : "Đang cập nhật");
        setText("placeModalPrice", place.averagePrice ? `${Number(place.averagePrice).toLocaleString("vi-VN")}đ ${place.priceUnit || ""}` : "Đang cập nhật");

        const rating = place.googleRating ?? place.tripadvisorRating ?? place.foodyRating;
        const ratingBox = document.getElementById("placeModalRating");
        ratingBox.textContent = rating == null ? "Chưa có rating" : `★ ${rating}/5`;

        const tagContainer = document.getElementById("placeModalTags");
        tagContainer.replaceChildren();
        (place.tags || []).forEach((tag) => {
            const badge = document.createElement("span");
            badge.className = "soft-tag";
            badge.textContent = tag;
            tagContainer.appendChild(badge);
        });

        document.getElementById("placeModalMap").href = place.mapUrl || "#";
        document.getElementById("placeModalSeo").href = `/dia-diem/${encodeURIComponent(place.slug)}`;
        renderImages(images.length ? images : [{ imageUrl: place.coverImageUrl || fallback, altText: `Hình ảnh ${place.name}` }], place.name);
    }

    function renderImages(images, placeName) {
        slides.replaceChildren();
        images.slice(0, 8).forEach((image) => {
            const slide = document.createElement("div");
            slide.className = "swiper-slide";
            const img = document.createElement("img");
            img.src = image.imageUrl || image.thumbnailUrl || fallback;
            img.alt = image.altText || `Hình ảnh ${placeName}`;
            img.loading = "lazy";
            img.addEventListener("error", () => { img.src = fallback; }, { once: true });
            slide.appendChild(img);
            slides.appendChild(slide);
        });
    }

    function setText(id, value) {
        const element = document.getElementById(id);
        if (element) element.textContent = value || "";
    }

    function translateType(type) {
        const labels = { RESTAURANT: "Ẩm thực", ATTRACTION: "Tham quan", HOTEL: "Khách sạn", BEACH: "Bãi biển", ISLAND: "Đảo", CAFE: "Cà phê", TRANSPORT: "Di chuyển", OTHER: "Địa điểm" };
        return labels[type] || type;
    }

    async function toJson(response) {
        const payload = await response.json().catch(() => null);
        if (!response.ok) throw new Error(payload?.message || `HTTP ${response.status}`);
        return payload;
    }
})();
