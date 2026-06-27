(() => {
    "use strict";
    let modalSwiper = null;

    window.destroyPlaceSwiper = () => {
        if (modalSwiper) {
            modalSwiper.destroy(true, true);
            modalSwiper = null;
        }
    };

    window.initializePlaceSwiper = () => {
        window.destroyPlaceSwiper();
        if (typeof Swiper === "undefined") return;
        modalSwiper = new Swiper(".place-swiper", {
            loop: document.querySelectorAll(".place-swiper .swiper-slide").length > 1,
            keyboard: { enabled: true },
            pagination: { el: ".place-swiper .swiper-pagination", clickable: true },
            navigation: {
                nextEl: ".place-swiper .swiper-button-next",
                prevEl: ".place-swiper .swiper-button-prev"
            }
        });
    };
})();
