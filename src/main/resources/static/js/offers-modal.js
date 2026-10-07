/**
 * ====================================================================
 * HTD Hotel Luxury Resort & Spa — Offers & Promotions Interactive Logic
 * Features:
 *  - Full 6-offer data repository with high-res galleries, specs & itineraries
 *  - Filter pills & interactive category dropdown
 *  - Wishlist favorites with localStorage persistence & animated bounce
 *  - 2-Step booking modal (Step 1: Details & Gallery, Step 2: Date & Guest Config)
 *  - Direct booking search redirection with query params & promoCode
 *  - Interactive FAQ Accordions
 *  - HTD Privé Voucher Registration & Clipboard copy
 *  - Best Rate Guarantee Policy Modal
 *  - 24/7 Concierge Support Modal & Direct Hotline
 *  - Toast notifications system
 * ====================================================================
 */

/* ---- 1. OFFER REPOSITORY ---- */
var offerRepo = {
    'summer': {
        title: 'Chào Hè Rực Rỡ — Nghỉ Dưỡng Trọn Vẹn',
        badge: 'Giảm 20% • Phổ Biến Nhất',
        categoryTag: 'Summer Special',
        desc: 'Đón nắng rực rỡ tại bãi biển riêng tuyệt mỹ, thảnh thơi tái tạo năng lượng với hệ thống hồ bơi vô cực và ẩm thực hải sản thượng hạng tiêu chuẩn quốc tế.',
        images: [
            'https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=1000&q=80',
            'https://images.unsplash.com/photo-1540541338287-41700207dee6?w=1000&q=80',
            'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=1000&q=80',
            'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=1000&q=80'
        ],
        roomName: 'Superior Ocean View',
        roomArea: '32m² • Hướng biển',
        roomCap: 'Tối đa 2 người lớn',
        price: '2.450.000đ',
        unit: '/ đêm',
        promoCode: 'SUMMER2026',
        roomTypeKey: 'deluxe',
        points: [
            'Buffet sáng + Tiệc ẩm thực cao cấp mỗi ngày',
            'Miễn phí vé vào Grand World & trung tâm Fitness',
            'Đồ uống đón mừng signature thượng hạng tại Sunset Lounge',
            'Ưu đãi giảm 20% toàn bộ dịch vụ Oasis Spa',
            'Trải nghiệm lặn ngắm san hô bằng thuyền buồm'
        ],
        itinerary: [
            { time: 'Ngày 1 • 14:00', title: 'Check-in VIP & Chào Hè', desc: 'Đón tiếp nồng nhiệt với khăn lạnh và cocktail signature tại Sunset Lounge, nhận phòng Superior Ocean View.' },
            { time: 'Ngày 1 • 18:30', title: 'Buffet Hải Sản Bên Bãi Biển', desc: 'Thưởng thức bữa tối hải sản tươi sống đánh bắt trong ngày cùng ban nhạc acoustic du dương.' },
            { time: 'Ngày 2 • 08:00', title: 'Thuyền Buồm Vịnh Biển', desc: 'Trải nghiệm du ngoạn ngắm làn nước trong vắt và tắm nắng giữa thiên nhiên hoang sơ.' },
            { time: 'Ngày 2 • 16:00', title: 'Hoàng Hôn Hồ Bơi Vô Cực', desc: 'Ngắm chiều tà tuyệt đẹp từ hồ bơi chân mây và thưởng thức tiệc finger food nhẹ nhàng.' }
        ]
    },
    'romantic': {
        title: 'Kỳ Nghỉ Lãng Mạn (Romantic Getaway)',
        badge: 'Tiết Kiệm 15% • Kỷ Niệm',
        categoryTag: 'Honeymoon & Couple',
        desc: 'Khơi gợi xúc cảm thăng hoa trong không gian biệt lập, nến thơm và tiếng sóng biển êm dịu vỗ về khoảnh khắc lứa đôi thêm gắn kết trọn vẹn.',
        images: [
            'https://images.unsplash.com/photo-1590490360182-c33d57733427?w=1000&q=80',
            'https://images.unsplash.com/photo-1514933651103-005eec06c04b?w=1000&q=80',
            'https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?w=1000&q=80',
            'https://images.unsplash.com/photo-1544161515-4ab6ce6db874?w=1000&q=80'
        ],
        roomName: 'Ocean View Suite',
        roomArea: '75m² • Ban công riêng',
        roomCap: 'Tối đa 2 người lớn',
        price: '5.800.000đ',
        unit: '/ gói 2 ngày',
        promoCode: 'ROMANTIC',
        roomTypeKey: 'suite',
        points: [
            'Nâng cấp Ocean Suite set up hoa tươi & vang nổ Pháp',
            '60 phút trị liệu massage thảo dược đôi tại Oasis Spa',
            'Bữa tối 4 món dưới ánh nến lãng mạn kèm cocktail thượng hạng',
            'In-room dining: Bữa sáng phục vụ tận ban công riêng tư',
            'Đưa đón sân bay khứ hồi bằng xe riêng cao cấp'
        ],
        itinerary: [
            { time: 'Ngày 1 • 14:00', title: 'Chào Đón Ngọt Ngào', desc: 'Set up phòng với cánh hoa hồng, sô-cô-la Bỉ thủ công và 1 chai rượu vang nổ ướp lạnh.' },
            { time: 'Ngày 1 • 19:00', title: 'Bữa Tối Dưới Ánh Nến', desc: 'Set menu 5 món tinh tế được phục vụ riêng sát bờ biển với ánh nến lung linh và tiếng sóng vỗ.' },
            { time: 'Ngày 2 • 09:00', title: 'Bữa Sáng Ban Công Biển', desc: 'Thưởng thức bữa sáng nóng hổi cùng cà phê thơm ngát ngay trên ban công hướng đại dương.' },
            { time: 'Ngày 2 • 15:00', title: 'Oasis Spa Cho Cặp Đôi', desc: '60 phút thư giãn chuyên sâu với tinh dầu oải hương trong phòng trị liệu đôi riêng tư.' }
        ]
    },
    'weekend': {
        title: 'Nạp Đầy Năng Lượng Cuối Tuần (Weekend Escape)',
        badge: 'Staycation • T6 - CN',
        categoryTag: 'Weekend Escape',
        desc: 'Trút bỏ mọi bận rộn của tuần làm việc, đắm mình trong làn nước ấm và thưởng thức tiệc trà chiều hoàng hôn sang trọng bên bờ đại dương.',
        images: [
            'https://images.unsplash.com/photo-1540555700478-4be289fbecef?w=1000&q=80',
            'https://images.unsplash.com/photo-1590490359683-658d3d23f972?w=1000&q=80',
            'https://images.unsplash.com/photo-1571003123894-1f0594d2b5d9?w=1000&q=80',
            'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=1000&q=80'
        ],
        roomName: 'Deluxe Pool Access',
        roomArea: '42m² • Lối ra hồ bơi',
        roomCap: 'Tối đa 2 người lớn',
        price: '1.450.000đ',
        unit: '/ đêm',
        promoCode: 'WEEKEND',
        roomTypeKey: 'deluxe',
        points: [
            'Tiệc trà chiều ngắm hoàng hôn tại hồ bơi vô cực',
            'Giảm giá 30% toàn bộ dịch vụ trị liệu tại Oasis Spa',
            'Set menu hải sản cao cấp tại nhà hàng Breeze',
            'Miễn phí gia hạn trả phòng muộn đến 16:00 chiều Chủ Nhật',
            'Sử dụng không giới hạn tiện ích phòng gym, xông hơi khô/ướt'
        ],
        itinerary: [
            { time: 'Thứ 6 • 15:00', title: 'Nhận Phòng & Lối Ra Hồ Bơi', desc: 'Bước ngay xuống làn nước trong xanh từ ban công phòng Deluxe Pool Access.' },
            { time: 'Thứ 7 • 16:30', title: 'High Tea Sunset Lounge', desc: 'Tiệc trà chiều Anh Quốc thượng hạng với bánh macaron và ngắm hoàng hôn biển lãng mạn.' },
            { time: 'Thứ 7 • 19:30', title: 'Bữa Tối Hải Sản Breeze', desc: 'Thưởng thức ẩm thực fusion độc đáo kết hợp cùng rượu vang hảo hạng.' },
            { time: 'Chủ Nhật • 16:00', title: 'Late Checkout Thảnh Thơi', desc: 'Nghỉ ngơi trọn vẹn đến 16:00 chiều trước khi xe riêng tiễn quý khách ra sân bay.' }
        ]
    },
    'earlybird': {
        title: 'Đặt Sớm — Ưu Đãi Cực Sốc (Early Bird)',
        badge: 'Flash Sale • Trước 30 Ngày',
        categoryTag: 'Early Bird Special',
        desc: 'Lên kế hoạch kỳ nghỉ chu đáo để thụ hưởng mức giá ưu đãi tốt nhất năm kèm nhiều đặc quyền cộng thêm hấp dẫn cho các kỳ lưu trú dài ngày.',
        images: [
            'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=1000&q=80',
            'https://images.unsplash.com/photo-1618773928121-c32242e63f39?w=1000&q=80',
            'https://images.unsplash.com/photo-1498654896293-37aacf113fd9?w=1000&q=80',
            'https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=1000&q=80'
        ],
        roomName: 'Deluxe City View',
        roomArea: '35m² • Hướng thành phố',
        roomCap: '2 người lớn & 1 trẻ em',
        price: '1.950.000đ',
        unit: '/ đêm',
        promoCode: 'EARLYBIRD',
        roomTypeKey: 'standard',
        points: [
            'Áp dụng cho mọi hạng phòng Deluxe & Ocean Suite (giảm tới 35%)',
            'Tặng vé du thuyền ngắm hoàng hôn vịnh biển triệu đô',
            'Nhận đồ đón mừng VIP / Gói quà hội viên HTD Privé',
            'Miễn phí 01 lần dời ngày lưu trú linh hoạt không tính phí',
            'Nhân đôi điểm tích lũy hội viên Privé (x2 Points)'
        ],
        itinerary: [
            { time: 'Đặt trước 30-60 ngày', title: 'Khóa Giá Tốt Nhất', desc: 'Hoàn tất đặt phòng sớm để sở hữu phòng view đẹp nhất với mức giá tiết kiệm kỷ lục.' },
            { time: 'Ngày nhận phòng', title: 'Check-in Ưu Tiên', desc: 'Nhận quà chào mừng từ Tổng Quản Lý và vé du thuyền hoàng hôn độc quyền.' },
            { time: 'Trong kỳ nghỉ', title: 'Trải Nghiệm Toàn Diện', desc: 'Tự do tham gia các lớp yoga bãi biển, chèo kayak và thưởng thức buffet mỗi ngày.' }
        ]
    },
    'family': {
        title: 'Family Escape — Kỳ Nghỉ Trọn Vẹn Tiếng Cười',
        badge: 'Gia Đình • Trẻ Em Miễn Phí',
        categoryTag: 'Family Getaway',
        desc: 'Không gian rộng mở đầm ấm kết nối từng thành viên trong gia đình với các hoạt động giải trí đặc sắc và ẩm thực tươi ngon ngập tràn niềm vui.',
        images: [
            'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=1000&q=80',
            'https://images.unsplash.com/photo-1600011689032-8b628b8a8747?w=1000&q=80',
            'https://images.unsplash.com/photo-1540555700478-4be289fbecef?w=1000&q=80',
            'https://images.unsplash.com/photo-1571003123894-1f0594d2b5d9?w=1000&q=80'
        ],
        roomName: 'Family Villa Suite',
        roomArea: '85m² • Sân vườn riêng',
        roomCap: '2 người lớn & 2 trẻ em',
        price: '4.200.000đ',
        unit: '/ đêm',
        promoCode: 'FAMILY',
        roomTypeKey: 'family',
        points: [
            'Tặng 01 vé công viên vui chơi Kids Club & công viên nước',
            'Miễn phí bữa sáng & thực đơn dinh dưỡng cho 2 trẻ em < 12 tuổi',
            'Đón tiễn sân bay 2 chiều bằng limousine sang trọng',
            'Set up nôi trẻ em, ghế ăn và quà tặng gấu bông độc quyền',
            'Trà chiều gia đình phục vụ tại khuôn viên biệt thự riêng'
        ],
        itinerary: [
            { time: 'Ngày 1 • 14:00', title: 'Check-in Family Villa', desc: 'Không gian biệt lập an toàn, sân cỏ rộng rãi cho trẻ em chạy nhảy nô đùa thỏa thích.' },
            { time: 'Ngày 1 • 18:30', title: 'Buffet Đầm Ấm Gia Đình', desc: 'Thực đơn phong phú với quầy món ngon dành riêng cho trẻ em đạt chuẩn an toàn thực phẩm.' },
            { time: 'Ngày 2 • 09:30', title: 'Công Viên Nước Kids Fun', desc: 'Cả gia đình vui chơi trọn ngày tại cụm cầu trượt nước và bể tạo sóng an toàn.' },
            { time: 'Ngày 2 • 16:00', title: 'Tiệc Bánh Ngọt Hồ Bơi', desc: 'Thưởng thức các loại bánh ngọt, nước ép trái cây tươi mát bên hồ bơi riêng của gia đình.' }
        ]
    },
    'business': {
        title: 'Doanh Nhân & Bleisure — Nghỉ Dưỡng Kết Hợp Công Tác',
        badge: 'HTD Privé • Bleisure VIP',
        categoryTag: 'Business & Leisure',
        desc: 'Sự phối hợp hài hòa giữa không gian làm việc tĩnh lặng hiện đại và tiện ích tái tạo tâm thân thư thái chuẩn thượng lưu cho giới tinh hoa.',
        images: [
            'https://images.unsplash.com/photo-1556761175-5973dc0f32d7?w=1000&q=80',
            'https://images.unsplash.com/photo-1598928506311-c55dd1b8a53f?w=1000&q=80',
            'https://images.unsplash.com/photo-1505691938895-1758d7feb511?w=1000&q=80',
            'https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=1000&q=80'
        ],
        roomName: 'Executive King Room',
        roomArea: '45m² • Bàn làm việc & view biển',
        roomCap: 'Tối đa 2 người lớn',
        price: '3.800.000đ',
        unit: '/ đêm',
        promoCode: 'BUSINESS',
        roomTypeKey: 'suite',
        points: [
            'Toàn quyền sử dụng Executive Club Lounge cả ngày',
            'Miễn phí 03 trang phục phòng ngơi cao cấp giặt ủi mỗi ngày',
            'Dịch vụ phòng cao cấp và đưa đón xe riêng tại sân bay',
            'Sử dụng phòng họp thông minh Business Center 4 giờ/ngày',
            'Tự do thưởng thức cocktail và canapés buổi tối tại tầng cao'
        ],
        itinerary: [
            { time: 'Check-in VIP', title: 'Lounge Check-in Riêng', desc: 'Thủ tục nhanh chóng tại Club Lounge tầng thượng không cần xếp hàng đợi tại sảnh chính.' },
            { time: 'Trong ngày', title: 'Làm Việc & Họp Đối Tác', desc: 'Hạ tầng internet siêu tốc độ, phòng họp riêng tư với thiết bị hội nghị màn hình lớn.' },
            { time: '17:30 - 19:30', title: 'Executive Cocktail Hour', desc: 'Thưởng thức rượu vang hảo hạng, cocktail pha chế riêng và đồ ăn nhẹ sang trọng.' },
            { time: 'Buổi tối', title: 'Tái Tạo Năng Lượng', desc: 'Thư giãn tại bể sục Jacuzzi nước nóng ngắm toàn cảnh vịnh biển về đêm.' }
        ]
    }
};

/* ---- 2. STATE VARIABLES ---- */
var activeOfferKey = 'summer';
var currentGalleryIndex = 0;
var favoriteOffers = [];

/* ---- 3. INITIALIZATION ON DOM READY ---- */
document.addEventListener('DOMContentLoaded', function() {
    loadFavoritesFromStorage();
    setupDefaultDates();
    setupKeyboardListeners();
});

/* Helper date formatting */
function formatDateToYMD(date) {
    var y = date.getFullYear();
    var m = ('0' + (date.getMonth() + 1)).slice(-2);
    var d = ('0' + date.getDate()).slice(-2);
    return y + '-' + m + '-' + d;
}

function setupDefaultDates() {
    var today = new Date();
    var tomorrow = new Date(today.getTime() + 86400000);
    var dayAfter = new Date(today.getTime() + 3 * 86400000);

    var ci = document.getElementById('bookCheckIn');
    var co = document.getElementById('bookCheckOut');
    if (ci) {
        ci.value = formatDateToYMD(tomorrow);
        ci.min = formatDateToYMD(today);
    }
    if (co) {
        co.value = formatDateToYMD(dayAfter);
        co.min = formatDateToYMD(tomorrow);
    }
    calcStayNights();
}

function setupKeyboardListeners() {
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            closeOfferModal();
            closeVoucherModal();
            closePricePolicyModal();
            closeConciergeModal();
            closeCategoryDropdown();
        }
    });
}

/* ---- 4. FILTER TABS & CATEGORIES LOGIC ---- */
function filterCategory(btnEl, catKey) {
    // Update active button
    if (btnEl) {
        document.querySelectorAll('.tab-btn').forEach(function(b) { b.classList.remove('active'); });
        btnEl.classList.add('active');
    }
    closeCategoryDropdown();

    var cards = document.querySelectorAll('.offer-card');
    var count = 0;

    cards.forEach(function(card) {
        var cardCat = card.getAttribute('data-category');
        if (catKey === 'all' || cardCat === catKey) {
            card.style.display = 'flex';
            card.style.opacity = '0';
            card.style.transform = 'translateY(14px)';
            count++;
            setTimeout(function() {
                card.style.transition = 'opacity 0.3s ease, transform 0.3s ease';
                card.style.opacity = '1';
                card.style.transform = 'translateY(0)';
            }, 10);
        } else {
            card.style.display = 'none';
        }
    });

    var countLabel = document.getElementById('filterCountLabel');
    if (countLabel) {
        countLabel.innerText = 'Đang hiển thị ' + count + ' gói ưu đãi' + (catKey === 'all' ? ' xuất sắc nhất' : '');
    }

    var gridTitle = document.getElementById('gridTitle');
    if (gridTitle) {
        if (catKey === 'all') gridTitle.innerText = 'Gói Ưu Đãi Đang Áp Dụng';
        else if (offerRepo[catKey]) gridTitle.innerText = 'Ưu Đãi: ' + offerRepo[catKey].title;
    }
}

function toggleCategoryDropdown() {
    var menu = document.getElementById('categoryDropdownMenu');
    if (menu) menu.classList.toggle('show');
}

function closeCategoryDropdown() {
    var menu = document.getElementById('categoryDropdownMenu');
    if (menu) menu.classList.remove('show');
}

document.addEventListener('click', function(e) {
    if (!e.target.closest('.category-dropdown-wrap')) {
        closeCategoryDropdown();
    }
    if (!e.target.closest('.btn-nav-user') && !e.target.closest('.user-dropdown-pane')) {
        var udp = document.getElementById('userDropdownPane');
        if (udp) udp.classList.remove('active');
    }
});

/* ---- 5. WISHLIST / FAVORITES LOGIC ---- */
function loadFavoritesFromStorage() {
    try {
        var saved = localStorage.getItem('htd_favorite_offers');
        if (saved) favoriteOffers = JSON.parse(saved);
    } catch(e) {
        favoriteOffers = [];
    }
    favoriteOffers.forEach(function(key) {
        var btn = document.getElementById('fav-' + key);
        if (btn) {
            btn.classList.add('active');
            btn.innerHTML = '<i class="fa-solid fa-heart" style="color:#ef4444;"></i>';
        }
    });
}

function toggleFavorite(e, offerKey) {
    if (e && e.stopPropagation) e.stopPropagation();
    var idx = favoriteOffers.indexOf(offerKey);
    var btn = document.getElementById('fav-' + offerKey);

    if (idx === -1) {
        favoriteOffers.push(offerKey);
        if (btn) {
            btn.classList.add('active');
            btn.innerHTML = '<i class="fa-solid fa-heart" style="color:#ef4444;"></i>';
            btn.style.transform = 'scale(1.25)';
            setTimeout(function() { btn.style.transform = ''; }, 200);
        }
        showToast('Đã thêm ưu đãi vào danh sách yêu thích!', 'fa-solid fa-heart');
    } else {
        favoriteOffers.splice(idx, 1);
        if (btn) {
            btn.classList.remove('active');
            btn.innerHTML = '<i class="fa-regular fa-heart"></i>';
        }
        showToast('Đã xóa ưu đãi khỏi danh sách yêu thích.', 'fa-regular fa-heart');
    }

    try {
        localStorage.setItem('htd_favorite_offers', JSON.stringify(favoriteOffers));
    } catch(err) {}
}

/* ---- 6. OFFER DETAIL MODAL (STEP 1 & STEP 2) ---- */
function openOfferModal(offerKey, roomIdx, autoStep2) {
    var data = offerRepo[offerKey];
    if (!data) return;

    activeOfferKey = offerKey;
    currentGalleryIndex = 0;

    // Set Header
    safeSetText('omBadgeTag', data.badge);
    safeSetText('omHeaderTitle', autoStep2 ? 'Chọn Ngày & Đặt Phòng' : 'Chi Tiết Gói Ưu Đãi');

    // Gallery
    safeSetSrc('omMainPhoto', data.images[0]);
    safeSetText('omCounterTag', '1 / ' + data.images.length);

    var thumbsHtml = '';
    data.images.forEach(function(imgUrl, i) {
        thumbsHtml += '<img src="' + imgUrl + '" class="om-thumb-img ' + (i === 0 ? 'active' : '') + '" onclick="changeModalPhoto(this, ' + i + ')" alt="Ảnh ' + (i + 1) + '">';
    });
    safeSetHtml('omThumbsStrip', thumbsHtml);

    // Quick info
    safeSetText('omRoomName', data.roomName);
    safeSetText('omRoomArea', data.roomArea);
    safeSetText('omRoomCap', data.roomCap);

    // Details pane
    safeSetText('omPkgTitle', data.title);
    safeSetText('omPkgDesc', data.desc);

    // Highlights
    var hlHtml = '';
    data.points.forEach(function(pt) {
        hlHtml += '<div class="om-hl-card"><i class="fa-solid fa-circle-check"></i><span>' + pt + '</span></div>';
    });
    safeSetHtml('omHighlightsGrid', hlHtml);

    // Timeline Itinerary
    var tlHtml = '';
    data.itinerary.forEach(function(item, idx) {
        tlHtml += '<div class="om-tl-card">' +
            '<div class="om-tl-num">' + (idx + 1) + '</div>' +
            '<div>' +
                '<div class="om-tl-time">' + item.time + '</div>' +
                '<div class="om-tl-title">' + item.title + '</div>' +
                '<div class="om-tl-text">' + item.desc + '</div>' +
            '</div>' +
        '</div>';
    });
    safeSetHtml('omTimelineList', tlHtml);

    // Price
    safeSetHtml('omPriceVal', data.price + ' <span>' + data.unit + '</span>');

    // Step 2 Pre-fill
    safeSetText('bspRoomName', data.roomName);
    safeSetText('bspRoomMeta', data.roomArea + ' • ' + data.roomCap);
    safeSetText('bspPriceVal', data.price + ' ' + data.unit);

    // Show modal
    var modal = document.getElementById('offerDetailModal');
    if (modal) modal.classList.add('active');
    document.body.style.overflow = 'hidden';

    if (autoStep2) {
        goToStep2Booking();
    } else {
        backToStep1();
    }
}

function closeOfferModal() {
    var modal = document.getElementById('offerDetailModal');
    if (modal) modal.classList.remove('active');
    document.body.style.overflow = '';
}

function handleModalOutsideClick(e) {
    if (e.target.id === 'offerDetailModal') {
        closeOfferModal();
    }
}

/* Gallery Controls */
function changeModalPhoto(thumbEl, idx) {
    var data = offerRepo[activeOfferKey];
    if (!data || !data.images[idx]) return;

    currentGalleryIndex = idx;
    safeSetSrc('omMainPhoto', data.images[idx]);
    safeSetText('omCounterTag', (idx + 1) + ' / ' + data.images.length);

    document.querySelectorAll('.om-thumb-img').forEach(function(img) { img.classList.remove('active'); });
    if (thumbEl) thumbEl.classList.add('active');
}

function nextModalImg() {
    var data = offerRepo[activeOfferKey];
    if (!data) return;
    var nextIdx = (currentGalleryIndex + 1) % data.images.length;
    var thumbs = document.querySelectorAll('.om-thumb-img');
    changeModalPhoto(thumbs[nextIdx], nextIdx);
}

function prevModalImg() {
    var data = offerRepo[activeOfferKey];
    if (!data) return;
    var prevIdx = (currentGalleryIndex - 1 + data.images.length) % data.images.length;
    var thumbs = document.querySelectorAll('.om-thumb-img');
    changeModalPhoto(thumbs[prevIdx], prevIdx);
}

/* Step Switching */
function goToStep2Booking() {
    var s1 = document.getElementById('omStep1Wrapper');
    var s2 = document.getElementById('omStep2Wrapper');
    if (s1) s1.style.display = 'none';
    if (s2) s2.classList.add('active');
    safeSetText('omHeaderTitle', 'Chọn Ngày & Đặt Phòng');
    calcStayNights();
}

function backToStep1() {
    var s1 = document.getElementById('omStep1Wrapper');
    var s2 = document.getElementById('omStep2Wrapper');
    if (s1) s1.style.display = 'flex';
    if (s2) s2.classList.remove('active');
    safeSetText('omHeaderTitle', 'Chi Tiết Gói Ưu Đãi');
}

/* Calculate nights in Step 2 */
function calcStayNights() {
    var ci = document.getElementById('bookCheckIn');
    var co = document.getElementById('bookCheckOut');
    var badge = document.getElementById('stayNightsBadge');
    var txt = document.getElementById('stayNightsText');
    var err = document.getElementById('bookingDateError');

    if (!ci || !co || !badge || !txt) return;

    var d1 = new Date(ci.value);
    var d2 = new Date(co.value);

    if (ci.value && co.value) {
        var diffTime = d2.getTime() - d1.getTime();
        var nights = Math.round(diffTime / 86400000);

        if (nights > 0) {
            txt.innerText = nights + ' đêm lưu trú • Giá ưu đãi áp dụng tự động';
            badge.style.display = 'block';
            badge.style.background = '#eff6ff';
            badge.style.borderColor = '#bfdbfe';
            badge.style.color = '#1d4ed8';
            if (err) err.style.display = 'none';
        } else {
            badge.style.display = 'none';
            if (err) {
                err.style.display = 'block';
                safeSetText('bookingDateErrorMsg', 'Ngày trả phòng phải sau ngày nhận phòng ít nhất 1 đêm.');
            }
        }
    }
}

/* Step 2 Form Submission -> Redirect to /rooms */
function executeBookingSearch() {
    var ci = document.getElementById('bookCheckIn');
    var co = document.getElementById('bookCheckOut');
    var adults = document.getElementById('bookAdults');
    var children = document.getElementById('bookChildren');
    var rooms = document.getElementById('bookRooms');
    var err = document.getElementById('bookingDateError');

    var checkInVal = ci ? ci.value : '';
    var checkOutVal = co ? co.value : '';

    if (!checkInVal || !checkOutVal) {
        if (err) {
            err.style.display = 'block';
            safeSetText('bookingDateErrorMsg', 'Vui lòng chọn đầy đủ ngày nhận phòng và trả phòng.');
        }
        return;
    }

    var d1 = new Date(checkInVal);
    var d2 = new Date(checkOutVal);
    if (d2 <= d1) {
        if (err) {
            err.style.display = 'block';
            safeSetText('bookingDateErrorMsg', 'Ngày trả phòng phải sau ngày nhận phòng ít nhất 1 đêm.');
        }
        return;
    }

    var data = offerRepo[activeOfferKey] || {};
    var params = new URLSearchParams({
        checkIn: checkInVal,
        checkOut: checkOutVal,
        adults: adults ? (parseInt(adults.value) || 2) : 2,
        children: children ? (parseInt(children.value) || 0) : 0,
        roomCount: rooms ? (parseInt(rooms.value) || 1) : 1
    });

    if (data.promoCode) params.append('promoCode', data.promoCode);
    if (data.roomTypeKey) params.append('roomType', data.roomTypeKey);

    window.location.href = '/book-offer?' + params.toString();
}

function viewRoomsInListing() {
    var data = offerRepo[activeOfferKey] || {};
    var today = new Date();
    var tomorrow = new Date(today.getTime() + 86400000);
    var dayAfter = new Date(today.getTime() + 3 * 86400000);

    var params = new URLSearchParams({
        checkIn: formatDateToYMD(tomorrow),
        checkOut: formatDateToYMD(dayAfter),
        adults: 2,
        children: 0,
        roomCount: 1
    });

    if (data.promoCode) params.append('promoCode', data.promoCode);
    if (data.roomTypeKey) params.append('roomType', data.roomTypeKey);

    window.location.href = '/rooms?' + params.toString();
}

/* Quick Book Button from Navbar */
function openQuickBookingModal() {
    openOfferModal('summer', 0, true);
}

/* User Dropdown */
function toggleUserDropdown() {
    var udp = document.getElementById('userDropdownPane');
    if (udp) udp.classList.toggle('active');
}

/* ---- 7. HTD PRIVÉ VOUCHER REGISTRATION ---- */
function handleVoucherSubmit(e) {
    if (e && e.preventDefault) e.preventDefault();

    var nameInput = document.getElementById('vcName');
    var emailInput = document.getElementById('vcEmail');
    var phoneInput = document.getElementById('vcPhone');

    var name = nameInput ? nameInput.value.trim() : '';
    var email = emailInput ? emailInput.value.trim() : '';
    var phone = phoneInput ? phoneInput.value.trim() : '';

    if (!name || !email || !phone) {
        showToast('Vui lòng điền đầy đủ họ tên, email và số điện thoại.', 'fa-solid fa-triangle-exclamation');
        return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        showToast('Địa chỉ email không hợp lệ, vui lòng kiểm tra lại.', 'fa-solid fa-triangle-exclamation');
        return;
    }

    safeSetText('vmGuestName', name);
    safeSetText('vmGuestEmail', email);

    var vModal = document.getElementById('voucherModal');
    if (vModal) {
        vModal.classList.add('active');
        document.body.style.overflow = 'hidden';
    }

    showToast('Đăng ký hội viên thành công! Mã voucher đã sẵn sàng.', 'fa-solid fa-gift');
}

function closeVoucherModal() {
    var vModal = document.getElementById('voucherModal');
    if (vModal) vModal.classList.remove('active');
    document.body.style.overflow = '';
}

function copyVoucherToClipboard() {
    var code = 'PRIVE1000';
    var btn = document.getElementById('btnCopyVoucher');

    if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(code).then(function() {
            if (btn) {
                var oldHtml = btn.innerHTML;
                btn.innerHTML = '<i class="fa-solid fa-check"></i> Đã chép!';
                btn.style.background = '#10b981';
                setTimeout(function() {
                    btn.innerHTML = oldHtml;
                    btn.style.background = '';
                }, 2000);
            }
            showToast('Đã sao chép mã PRIVE1000 vào bộ nhớ tạm!', 'fa-regular fa-copy');
        }).catch(function() {
            prompt('Mã voucher của quý khách:', code);
        });
    } else {
        prompt('Mã voucher của quý khách:', code);
    }
}

function applyVoucherAndBook() {
    closeVoucherModal();
    var today = new Date();
    var tomorrow = new Date(today.getTime() + 86400000);
    var dayAfter = new Date(today.getTime() + 3 * 86400000);

    var params = new URLSearchParams({
        checkIn: formatDateToYMD(tomorrow),
        checkOut: formatDateToYMD(dayAfter),
        adults: 2,
        children: 0,
        roomCount: 1,
        promoCode: 'PRIVE1000'
    });

    window.location.href = '/rooms?' + params.toString();
}

function scrollToVoucher() {
    var sec = document.getElementById('voucher-section');
    if (sec) sec.scrollIntoView({ behavior: 'smooth', block: 'center' });
}

/* ---- 8. BEST RATE GUARANTEE POLICY MODAL ---- */
function openPriceGuaranteeModal() {
    var modal = document.getElementById('pricePolicyModal');
    if (modal) {
        modal.classList.add('active');
        document.body.style.overflow = 'hidden';
    }
}

function closePricePolicyModal() {
    var modal = document.getElementById('pricePolicyModal');
    if (modal) modal.classList.remove('active');
    document.body.style.overflow = '';
}

/* ---- 9. CONCIERGE SUPPORT MODAL ---- */
function openConciergeModal() {
    var modal = document.getElementById('conciergeModal');
    if (modal) {
        modal.classList.add('active');
        document.body.style.overflow = 'hidden';
    }
}

function closeConciergeModal() {
    var modal = document.getElementById('conciergeModal');
    if (modal) modal.classList.remove('active');
    document.body.style.overflow = '';
}

/* ---- 10. FAQ ACCORDION LOGIC ---- */
function toggleFaqAccordion(cardEl) {
    if (!cardEl) return;
    var wasActive = cardEl.classList.contains('active');

    // Close all FAQs
    document.querySelectorAll('.faq-card-item').forEach(function(item) {
        item.classList.remove('active');
    });

    // Toggle current
    if (!wasActive) {
        cardEl.classList.add('active');
    }
}

/* ---- 11. FOOTER NEWSLETTER ---- */
function handleFooterNewsletter(e) {
    if (e && e.preventDefault) e.preventDefault();
    var input = e.target.querySelector('input[type="email"]');
    if (input && input.value) {
        showToast('Cảm ơn quý khách đã đăng ký bản tin HTD Privé!', 'fa-solid fa-envelope-circle-check');
        input.value = '';
    }
}

/* ---- 12. TOAST SYSTEM ---- */
function showToast(message, iconClass) {
    var hub = document.getElementById('toastHub');
    if (!hub) return;

    var toast = document.createElement('div');
    toast.className = 'toast-pill-msg';
    toast.innerHTML = '<i class="' + (iconClass || 'fa-solid fa-bell') + '"></i><span>' + message + '</span>';

    hub.appendChild(toast);

    setTimeout(function() {
        toast.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(16px)';
        setTimeout(function() {
            if (toast.parentNode) toast.parentNode.removeChild(toast);
        }, 400);
    }, 3200);
}

/* Helper DOM setters */
function safeSetText(id, text) {
    var el = document.getElementById(id);
    if (el) el.innerText = (text !== undefined && text !== null) ? text : '';
}
function safeSetHtml(id, html) {
    var el = document.getElementById(id);
    if (el) el.innerHTML = (html !== undefined && html !== null) ? html : '';
}
function safeSetSrc(id, src) {
    var el = document.getElementById(id);
    if (el && src) el.src = src;
}
