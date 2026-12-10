document.addEventListener('click', function (e) {
    const btn = e.target.closest('.edit-product');
    if (!btn) return;

    const fill = (id, value) => {
        const el = document.getElementById(id);
        if (el) el.value = value || '';
    };

    fill('maSP', btn.dataset.id);
    fill('tenSP', btn.dataset.name);
    fill('donGia', btn.dataset.price);
    fill('soLuongTon', btn.dataset.stock);
    fill('tenDM', btn.dataset.category);
    fill('currentHinhAnh', btn.dataset.img);
    fill('mauSac', btn.dataset.color);
    fill('kichThuoc', btn.dataset.size);
    fill('chatLieu', btn.dataset.material);
    fill('trangThai', btn.dataset.status);
    fill('moTa', btn.dataset.desc);

    const imageInput = document.getElementById('imageFile');
    if (imageInput) imageInput.value = '';

    const title = document.getElementById('productFormTitle');
    if (title) title.textContent = 'Sửa sản phẩm #' + btn.dataset.id;

    const imageText = document.getElementById('currentImageText');
    if (imageText) {
        imageText.textContent = btn.dataset.img
            ? 'Ảnh hiện tại: ' + btn.dataset.img + '. Chọn ảnh mới nếu muốn thay đổi.'
            : 'Sản phẩm này chưa có ảnh. Hãy chọn ảnh từ máy tính.';
    }

    window.scrollTo({ top: 0, behavior: 'smooth' });
});

document.addEventListener('click', function (e) {
    const resetBtn = e.target.closest('#resetProductForm');
    if (!resetBtn) return;

    const form = document.getElementById('productForm');
    if (form) form.reset();

    const maSP = document.getElementById('maSP');
    const currentHinhAnh = document.getElementById('currentHinhAnh');
    if (maSP) maSP.value = '';
    if (currentHinhAnh) currentHinhAnh.value = '';

    const title = document.getElementById('productFormTitle');
    if (title) title.textContent = 'Thêm sản phẩm';

    const imageText = document.getElementById('currentImageText');
    if (imageText) {
        imageText.textContent = 'Chọn ảnh từ máy tính. Khi sửa sản phẩm, không chọn ảnh mới thì hệ thống giữ ảnh cũ.';
    }

    window.scrollTo({ top: 0, behavior: 'smooth' });
});


// Hero động trang chủ: hover/focus/click vào số 01-04 để đổi banner
(function () {
    function initDynamicHero() {
        const hero = document.querySelector('[data-dynamic-hero]');
        if (!hero) return;
        const buttons = hero.querySelectorAll('[data-hero-button]');
        function activate(slideNo) {
            hero.setAttribute('data-active-slide', slideNo);
            buttons.forEach(function (button) {
                button.classList.toggle('active', button.dataset.slide === slideNo);
            });
        }
        buttons.forEach(function (button) {
            const slideNo = button.dataset.slide;
            ['mouseenter', 'mouseover', 'focus', 'click'].forEach(function (eventName) {
                button.addEventListener(eventName, function () { activate(slideNo); });
            });
            button.addEventListener('touchstart', function () { activate(slideNo); }, { passive: true });
        });
    }
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initDynamicHero);
    } else {
        initDynamicHero();
    }
})();
