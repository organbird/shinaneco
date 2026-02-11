/**
 * 신안에코 반응형 기능 스크립트
 * - 모바일 메뉴 토글
 * - 사이드바 제어
 * - 자동 스크롤 처리
 */

document.addEventListener('DOMContentLoaded', function() {
    // 모바일 메뉴 토글 버튼 생성
    createMobileMenuToggle();

    // 사이드바 오버레이 생성
    createSidebarOverlay();

    // 윈도우 리사이즈 이벤트 처리
    handleWindowResize();
});

/**
 * 모바일 메뉴 토글 버튼 생성
 */
function createMobileMenuToggle() {
    // 이미 존재하면 생성하지 않음
    if (document.querySelector('.mobile-menu-toggle')) return;

    const sidebar = document.querySelector('.sidebar');
    if (!sidebar) return;

    // 토글 버튼 생성
    const toggleBtn = document.createElement('button');
    toggleBtn.className = 'mobile-menu-toggle';
    toggleBtn.innerHTML = '<i class="fas fa-bars"></i>';
    toggleBtn.setAttribute('aria-label', '메뉴 열기/닫기');

    // 버튼 클릭 이벤트
    toggleBtn.addEventListener('click', function(e) {
        e.stopPropagation();
        toggleSidebar();
    });

    // body에 버튼 추가
    document.body.appendChild(toggleBtn);
}

/**
 * 사이드바 오버레이 생성
 */
function createSidebarOverlay() {
    // 이미 존재하면 생성하지 않음
    if (document.querySelector('.sidebar-overlay')) return;

    const sidebar = document.querySelector('.sidebar');
    if (!sidebar) return;

    // 오버레이 생성
    const overlay = document.createElement('div');
    overlay.className = 'sidebar-overlay';

    // 오버레이 클릭 시 사이드바 닫기
    overlay.addEventListener('click', function() {
        closeSidebar();
    });

    // body에 오버레이 추가
    document.body.appendChild(overlay);
}

/**
 * 사이드바 토글
 */
function toggleSidebar() {
    const sidebar = document.querySelector('.sidebar');
    const overlay = document.querySelector('.sidebar-overlay');
    const toggleBtn = document.querySelector('.mobile-menu-toggle');

    if (!sidebar) return;

    const isActive = sidebar.classList.toggle('active');

    if (overlay) {
        overlay.classList.toggle('active', isActive);
    }

    // 아이콘 변경
    if (toggleBtn) {
        const icon = toggleBtn.querySelector('i');
        if (icon) {
            icon.className = isActive ? 'fas fa-times' : 'fas fa-bars';
        }
    }

    // body 스크롤 제어
    document.body.style.overflow = isActive ? 'hidden' : '';
}

/**
 * 사이드바 닫기
 */
function closeSidebar() {
    const sidebar = document.querySelector('.sidebar');
    const overlay = document.querySelector('.sidebar-overlay');
    const toggleBtn = document.querySelector('.mobile-menu-toggle');

    if (sidebar) {
        sidebar.classList.remove('active');
    }

    if (overlay) {
        overlay.classList.remove('active');
    }

    if (toggleBtn) {
        const icon = toggleBtn.querySelector('i');
        if (icon) {
            icon.className = 'fas fa-bars';
        }
    }

    document.body.style.overflow = '';
}

/**
 * 윈도우 리사이즈 처리
 */
function handleWindowResize() {
    let resizeTimer;

    window.addEventListener('resize', function() {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(function() {
            // 데스크탑 크기로 리사이즈되면 사이드바 상태 초기화
            if (window.innerWidth > 768) {
                closeSidebar();
            }
        }, 250);
    });
}

/**
 * 테이블 스크롤 힌트 표시
 */
function showTableScrollHint() {
    const tableContainers = document.querySelectorAll('.table-container, .table-responsive');

    tableContainers.forEach(function(container) {
        const table = container.querySelector('table');
        if (!table) return;

        // 테이블이 컨테이너보다 넓으면 스크롤 힌트 표시
        if (table.scrollWidth > container.clientWidth) {
            container.classList.add('has-scroll');
        }
    });
}

// 페이지 로드 후 테이블 스크롤 힌트 표시
window.addEventListener('load', showTableScrollHint);
