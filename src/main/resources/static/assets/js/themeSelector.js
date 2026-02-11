/**
 * 신안에코 테마 선택기 (Theme Selector)
 * 10가지 색상 테마를 지원하며 localStorage에 저장
 * 모든 페이지에서 동작하며 페이지 전환 시에도 테마 유지
 */

const themes = {
    'green': {
        name: '기본 녹색',
        color: '#2e7d32',
        accent: '#4caf50',
        mint: '#81c784',
        lightBg: '#e8f5e9',
        midBg: '#f1f8e9',
        bg: 'linear-gradient(135deg, #e8f5e9 0%, #f1f8e9 50%, #e3f2fd 100%)'
    },
    'blue': {
        name: '파란색',
        color: '#1565c0',
        accent: '#42a5f5',
        mint: '#90caf9',
        lightBg: '#e3f2fd',
        midBg: '#bbdefb',
        bg: 'linear-gradient(135deg, #e3f2fd 0%, #bbdefb 50%, #e1f5fe 100%)'
    },
    'purple': {
        name: '보라색',
        color: '#7b1fa2',
        accent: '#ab47bc',
        mint: '#ce93d8',
        lightBg: '#f3e5f5',
        midBg: '#e1bee7',
        bg: 'linear-gradient(135deg, #f3e5f5 0%, #e1bee7 50%, #ede7f6 100%)'
    },
    'orange': {
        name: '주황색',
        color: '#e65100',
        accent: '#ff9800',
        mint: '#ffcc80',
        lightBg: '#fff3e0',
        midBg: '#ffe0b2',
        bg: 'linear-gradient(135deg, #fff3e0 0%, #ffe0b2 50%, #fff8e1 100%)'
    },
    'pink': {
        name: '분홍색',
        color: '#c2185b',
        accent: '#e91e63',
        mint: '#f48fb1',
        lightBg: '#fce4ec',
        midBg: '#f8bbd0',
        bg: 'linear-gradient(135deg, #fce4ec 0%, #f8bbd0 50%, #fff0f5 100%)'
    },
    'teal': {
        name: '청록색',
        color: '#00796b',
        accent: '#26a69a',
        mint: '#80cbc4',
        lightBg: '#e0f2f1',
        midBg: '#b2dfdb',
        bg: 'linear-gradient(135deg, #e0f2f1 0%, #b2dfdb 50%, #e0f7fa 100%)'
    },
    'brown': {
        name: '갈색',
        color: '#5d4037',
        accent: '#8d6e63',
        mint: '#bcaaa4',
        lightBg: '#efebe9',
        midBg: '#d7ccc8',
        bg: 'linear-gradient(135deg, #efebe9 0%, #d7ccc8 50%, #faf7f5 100%)'
    },
    'navy': {
        name: '네이비',
        color: '#1a237e',
        accent: '#3949ab',
        mint: '#9fa8da',
        lightBg: '#e8eaf6',
        midBg: '#c5cae9',
        bg: 'linear-gradient(135deg, #e8eaf6 0%, #c5cae9 50%, #e3f2fd 100%)'
    },
    'dark': {
        name: '다크 글로시',
        color: '#64b5f6',
        accent: '#42a5f5',
        mint: '#90caf9',
        lightBg: 'rgba(66, 165, 245, 0.15)',
        midBg: 'rgba(100, 181, 246, 0.1)',
        bg: 'linear-gradient(135deg, #0d1b2a 0%, #1b263b 40%, #1f3044 70%, #253a4e 100%)',
        isDark: true,
        isGlossy: true
    },
    'gold': {
        name: '골드',
        color: '#bf8c2e',
        accent: '#ffc107',
        mint: '#ffe082',
        lightBg: '#fffde7',
        midBg: '#fff9c4',
        bg: 'linear-gradient(135deg, #fffde7 0%, #fff9c4 50%, #fff8e1 100%)'
    }
};

// 색상 밝기 계산 (보색 대비용)
function getColorBrightness(hexColor) {
    const hex = hexColor.replace('#', '');
    const r = parseInt(hex.substr(0, 2), 16);
    const g = parseInt(hex.substr(2, 2), 16);
    const b = parseInt(hex.substr(4, 2), 16);
    // YIQ 공식으로 밝기 계산
    return (r * 299 + g * 587 + b * 114) / 1000;
}

// 배경색에 따른 텍스트 색상 결정
function getContrastTextColor(bgColor) {
    return getColorBrightness(bgColor) > 150 ? '#1a1a2e' : '#ffffff';
}

// 동적 스타일 시트 생성/업데이트
function updateDynamicStyles(theme) {
    let styleEl = document.getElementById('theme-dynamic-style');
    if (!styleEl) {
        styleEl = document.createElement('style');
        styleEl.id = 'theme-dynamic-style';
        document.head.appendChild(styleEl);
    }

    const isDark = theme.isDark;

    // 악센트 색상에 따른 버튼 텍스트 색상 결정
    const btnTextColor = getContrastTextColor(theme.accent);
    const btnHoverTextColor = getContrastTextColor(theme.mint);
    const accentTextColor = getContrastTextColor(theme.color);

    styleEl.textContent = `
        /* 배경 그라데이션 전역 적용 */
        body,
        .dashboard-container {
            background: ${theme.bg} !important;
        }

        /* 메인 컨텐츠 영역 배경 */
        .main-content,
        .page-inner {
            background: transparent !important;
        }

        /* Primary 버튼 - 보색 대비 텍스트 */
        .btn-primary,
        .btn-check,
        .btn-action-primary,
        .btn-register-new,
        .btn-register-link,
        .btn-save {
            background: linear-gradient(145deg, ${theme.accent}, ${theme.color}) !important;
            box-shadow: 0 4px 12px ${theme.accent}4d !important;
            color: ${btnTextColor} !important;
        }

        .btn-primary:hover,
        .btn-check:hover,
        .btn-action-primary:hover,
        .btn-register-new:hover,
        .btn-register-link:hover,
        .btn-save:hover {
            background: linear-gradient(145deg, ${theme.mint}, ${theme.accent}) !important;
            box-shadow: 0 6px 16px ${theme.accent}66 !important;
            color: ${btnHoverTextColor} !important;
        }

        /* Secondary 버튼 */
        .btn-secondary,
        .btn-action-secondary {
            background: ${theme.lightBg} !important;
            color: ${theme.color} !important;
            border-color: ${theme.color} !important;
        }

        .btn-secondary:hover,
        .btn-action-secondary:hover {
            background: ${theme.color} !important;
            color: ${accentTextColor} !important;
        }

        /* 사이드바 메뉴 호버 */
        .menu-link:hover,
        .menu-item.active > .menu-link {
            background-color: ${theme.lightBg} !important;
            color: ${theme.color} !important;
            border-color: ${theme.accent} !important;
        }

        .submenu-link:hover,
        .submenu-link.active {
            color: ${theme.color} !important;
            background: ${theme.lightBg} !important;
        }

        /* 로고 영역 */
        .logo-area {
            color: ${theme.color} !important;
        }

        /* 테이블 헤더 */
        .styled-table thead,
        .person-table thead,
        .summary-table thead {
            background: linear-gradient(135deg, ${theme.lightBg} 0%, ${theme.midBg} 100%) !important;
        }

        .styled-table th,
        .person-table th,
        .summary-table th {
            color: ${theme.color} !important;
        }

        .styled-table thead tr,
        .person-table thead tr {
            border-bottom: 2px solid ${theme.accent} !important;
        }

        /* 리스트 헤더 */
        .list-header {
            border-bottom-color: ${theme.lightBg} !important;
        }

        .list-header h2 {
            color: ${theme.color} !important;
        }

        /* 패널 타이틀 */
        .panel-title {
            color: ${theme.color} !important;
            border-bottom-color: ${theme.lightBg} !important;
        }

        /* 통계 아이콘 - revenue */
        .stats-icon.revenue {
            background: linear-gradient(145deg, ${theme.accent}, ${theme.color}) !important;
            box-shadow: 0 4px 12px ${theme.accent}4d !important;
            color: ${btnTextColor} !important;
        }

        .stats-icon.revenue i {
            color: ${btnTextColor} !important;
        }

        /* 통계 아이콘 - schedule */
        .stats-icon.schedule {
            background: linear-gradient(145deg, ${theme.accent}, ${theme.color}) !important;
            box-shadow: 0 4px 12px ${theme.accent}4d !important;
            color: ${btnTextColor} !important;
        }

        .stats-icon.schedule i {
            color: ${btnTextColor} !important;
        }

        /* 통계 아이콘 - client */
        .stats-icon.client {
            background: linear-gradient(145deg, ${theme.mint}, ${theme.accent}) !important;
            box-shadow: 0 4px 12px ${theme.mint}4d !important;
            color: ${btnHoverTextColor} !important;
        }

        .stats-icon.client i {
            color: ${btnHoverTextColor} !important;
        }

        /* 알림 헤더 */
        .notification-header {
            background: linear-gradient(135deg, ${theme.lightBg}, ${theme.midBg}) !important;
        }

        .notification-header span {
            color: ${theme.color} !important;
        }

        /* 알림 배지 읽지 않음 */
        .notification-item.unread {
            background: linear-gradient(135deg, ${theme.lightBg}, ${theme.midBg}) !important;
            border-left-color: ${theme.color} !important;
        }

        /* 검색 영역 */
        .search-area {
            background: ${theme.lightBg}80 !important;
            border-color: ${theme.mint} !important;
        }

        /* 입력 필드 포커스 */
        .custom-input:focus,
        .custom-select:focus,
        .filter-select:focus,
        .input-group input:focus,
        .input-group textarea:focus {
            border-color: ${theme.color} !important;
            box-shadow: 0 0 0 3px ${theme.accent}26 !important;
        }

        /* 시간 컨트롤 */
        .time-control-box {
            background: ${theme.lightBg}80 !important;
            border-color: ${theme.mint} !important;
        }

        .btn-time {
            background: ${theme.lightBg} !important;
            border-color: ${theme.color} !important;
            color: ${theme.color} !important;
        }

        .btn-time:hover {
            background: ${theme.color} !important;
            color: ${accentTextColor} !important;
        }

        #totalTimeDisplay {
            color: ${theme.color} !important;
            border-top-color: ${theme.mint} !important;
        }

        /* 직원 선택 영역 */
        .worker-selection-area {
            background: ${theme.lightBg}80 !important;
            border-color: ${theme.mint} !important;
        }

        .worker-item:hover {
            background: ${theme.lightBg} !important;
            border-color: ${theme.color} !important;
        }

        /* 라이브 요약 */
        .live-summary {
            background: ${theme.lightBg} !important;
            border-color: ${theme.color} !important;
        }

        .live-summary span {
            color: ${theme.color} !important;
        }

        /* 비용 박스 */
        .cost-box {
            background: ${theme.lightBg}80 !important;
            border-color: ${theme.mint} !important;
        }

        .cost-label span {
            color: ${theme.color} !important;
        }

        /* 총 비용 표시 */
        .total-cost-display {
            background: ${theme.lightBg} !important;
            border-color: ${theme.color} !important;
            color: ${theme.color} !important;
        }

        /* btn-gold 반전 스타일 (기본이 채워진 상태) */
        .btn-gold {
            background: linear-gradient(145deg, ${theme.accent}, ${theme.color}) !important;
            color: ${btnTextColor} !important;
            border: 1px solid ${theme.color} !important;
            box-shadow: 0 4px 12px ${theme.accent}4d !important;
        }

        .btn-gold:hover {
            background: ${theme.lightBg} !important;
            color: ${theme.color} !important;
            border-color: ${theme.color} !important;
            box-shadow: none !important;
        }

        /* 이동 버튼 */
        .btn-move {
            border-color: ${theme.color} !important;
            background: ${theme.lightBg} !important;
            color: ${theme.color} !important;
        }

        .btn-move:hover {
            background: ${theme.color} !important;
            color: ${accentTextColor} !important;
        }

        /* 모달 헤더 */
        .modal-header {
            background: ${theme.lightBg} !important;
            border-bottom-color: ${theme.midBg} !important;
        }

        .modal-title {
            color: ${theme.color} !important;
        }

        /* 모달 닫기 버튼 */
        .modal-close:hover {
            color: ${theme.color} !important;
        }

        /* 검색 리스트 */
        .search-list-container {
            background: ${theme.lightBg}80 !important;
            border-color: ${theme.mint} !important;
        }

        .search-list-item:hover {
            background: ${theme.lightBg} !important;
            color: ${theme.color} !important;
        }

        .search-list-item:hover strong {
            color: ${theme.color} !important;
        }

        /* 배정 박스 */
        .assign-box {
            background: ${theme.lightBg}80 !important;
            border-color: ${theme.mint} !important;
        }

        /* 선택된 행 */
        .worker-list-table tr.selected {
            background: ${theme.midBg} !important;
        }

        .worker-list-table tr:hover {
            background: ${theme.lightBg} !important;
        }

        /* 스크롤바 */
        ::-webkit-scrollbar-thumb {
            background: ${theme.mint} !important;
        }

        ::-webkit-scrollbar-thumb:hover {
            background: ${theme.accent} !important;
        }

        /* 체크박스 */
        input[type="checkbox"] {
            accent-color: ${theme.color} !important;
        }

        /* 알림 버튼 호버 */
        .btn-notification:hover {
            background: ${theme.lightBg} !important;
            border-color: ${theme.color} !important;
        }

        /* 읽기 전용 필드 */
        input[readonly],
        input:read-only,
        .custom-input[readonly],
        .custom-input:read-only {
            background: linear-gradient(135deg, ${theme.lightBg}, ${theme.midBg}) !important;
            color: ${theme.color} !important;
            border-color: ${theme.mint} !important;
        }

        /* 테마 선택기 아이콘 */
        .theme-selector-wrapper .theme-icon {
            color: ${theme.color} !important;
        }

        /* 달력 헤더 */
        .cal-custom-header {
            background: ${theme.lightBg} !important;
        }

        /* FullCalendar 스타일 */
        .fc .fc-button-primary {
            background-color: ${theme.color} !important;
            border-color: ${theme.color} !important;
        }

        .fc .fc-button-primary:hover {
            background-color: ${theme.accent} !important;
            border-color: ${theme.accent} !important;
        }

        .fc-day-today {
            background-color: ${theme.lightBg} !important;
        }

        /* 테이블 액션 버튼 - 보색 대비 */
        .btn-edit,
        .action-btn.btn-edit {
            background: ${theme.color} !important;
            color: ${accentTextColor} !important;
        }

        .btn-edit:hover {
            background: ${theme.accent} !important;
            color: ${btnTextColor} !important;
        }

        /* FullCalendar 버튼 텍스트 대비 */
        .fc .fc-button-primary {
            color: ${accentTextColor} !important;
        }

        .fc .fc-button-primary:hover {
            color: ${btnTextColor} !important;
        }

        /* 다크 글로시 모드 전용 스타일 */
        ${isDark ? `
            /* 글로시 유리 효과 기본 변수 */
            :root {
                --glass-bg: rgba(30, 41, 59, 0.85);
                --glass-border: rgba(100, 181, 246, 0.2);
                --glass-highlight: rgba(255, 255, 255, 0.08);
                --glass-shadow: rgba(0, 0, 0, 0.4);
                --neon-glow: rgba(66, 165, 245, 0.4);
            }

            /* 글로시 패널 공통 스타일 */
            .sidebar,
            .top-header,
            .form-panel,
            .list-panel,
            .dashboard-box,
            .stats-widget,
            .modal-window,
            .modal-body,
            .notification-panel {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.95) 0%,
                    rgba(30, 41, 59, 0.9) 50%,
                    rgba(26, 32, 44, 0.95) 100%) !important;
                backdrop-filter: blur(20px) !important;
                -webkit-backdrop-filter: blur(20px) !important;
                border: 1px solid rgba(100, 181, 246, 0.15) !important;
                box-shadow:
                    0 8px 32px rgba(0, 0, 0, 0.4),
                    inset 0 1px 0 rgba(255, 255, 255, 0.1),
                    inset 0 -1px 0 rgba(0, 0, 0, 0.2) !important;
            }

            /* 사이드바 글로시 효과 */
            .sidebar {
                background: linear-gradient(180deg,
                    rgba(45, 55, 72, 0.98) 0%,
                    rgba(26, 32, 44, 0.95) 100%) !important;
                border-right: 1px solid rgba(100, 181, 246, 0.1) !important;
            }

            /* 헤더 글로시 효과 */
            .top-header {
                background: linear-gradient(90deg,
                    rgba(45, 55, 72, 0.95) 0%,
                    rgba(30, 41, 59, 0.9) 50%,
                    rgba(45, 55, 72, 0.95) 100%) !important;
                border-bottom: 1px solid rgba(100, 181, 246, 0.15) !important;
                box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3) !important;
            }

            /* 테이블 글로시 효과 */
            .styled-table,
            .person-table,
            .summary-table {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.85) 100%) !important;
                backdrop-filter: blur(10px) !important;
                border: 1px solid rgba(100, 181, 246, 0.12) !important;
                border-radius: 12px !important;
                overflow: hidden;
            }

            .styled-table thead,
            .person-table thead,
            .summary-table thead {
                background: linear-gradient(180deg,
                    rgba(66, 165, 245, 0.2) 0%,
                    rgba(66, 165, 245, 0.08) 100%) !important;
            }

            .styled-table th,
            .person-table th,
            .summary-table th {
                background: transparent !important;
                color: #90caf9 !important;
                border-bottom: 1px solid rgba(100, 181, 246, 0.2) !important;
                text-shadow: 0 0 10px rgba(66, 165, 245, 0.3);
            }

            .styled-table td,
            .person-table td {
                border-bottom-color: rgba(100, 181, 246, 0.08) !important;
            }

            .styled-table tbody tr:hover,
            .person-table tbody tr:hover {
                background: linear-gradient(90deg,
                    rgba(66, 165, 245, 0.15) 0%,
                    rgba(66, 165, 245, 0.08) 50%,
                    rgba(66, 165, 245, 0.15) 100%) !important;
            }

            /* 입력 필드 글로시 효과 */
            .custom-input,
            .custom-select,
            .filter-select,
            .input-group input,
            .input-group textarea,
            .modal-search,
            .search-area input,
            .search-area select,
            .date-input-group input {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.8) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.2) !important;
                color: #e2e8f0 !important;
                box-shadow:
                    inset 0 2px 4px rgba(0, 0, 0, 0.2),
                    0 1px 0 rgba(255, 255, 255, 0.05) !important;
                transition: all 0.3s ease !important;
            }

            .custom-input:focus,
            .custom-select:focus,
            .input-group input:focus,
            .input-group textarea:focus {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.15) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                border-color: rgba(66, 165, 245, 0.5) !important;
                box-shadow:
                    0 0 20px rgba(66, 165, 245, 0.3),
                    inset 0 2px 4px rgba(0, 0, 0, 0.1) !important;
            }

            /* 워커/서치 아이템 글로시 */
            .worker-item,
            .search-list-item {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.8) 0%,
                    rgba(30, 41, 59, 0.7) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.1) !important;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2) !important;
                transition: all 0.3s ease !important;
            }

            .worker-item:hover,
            .search-list-item:hover {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.2) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                border-color: rgba(66, 165, 245, 0.3) !important;
                box-shadow:
                    0 6px 20px rgba(66, 165, 245, 0.2),
                    0 2px 8px rgba(0, 0, 0, 0.3) !important;
                transform: translateY(-2px);
            }

            /* 테마 선택기 글로시 */
            .theme-selector-wrapper {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.8) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.2) !important;
                box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3) !important;
            }

            .theme-selector {
                color: #e2e8f0 !important;
            }

            /* 버튼 글로시 효과 */
            .btn-logout {
                background: linear-gradient(145deg,
                    rgba(239, 83, 80, 0.2) 0%,
                    rgba(239, 83, 80, 0.1) 100%) !important;
                border: 1px solid rgba(239, 83, 80, 0.4) !important;
                color: #ef9a9a !important;
                box-shadow: 0 2px 8px rgba(239, 83, 80, 0.2) !important;
            }

            .btn-logout:hover {
                background: linear-gradient(145deg,
                    rgba(239, 83, 80, 0.4) 0%,
                    rgba(239, 83, 80, 0.2) 100%) !important;
                box-shadow: 0 4px 16px rgba(239, 83, 80, 0.3) !important;
            }

            .btn-notification {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.8) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.2) !important;
            }

            .btn-notification:hover {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.2) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                border-color: rgba(66, 165, 245, 0.4) !important;
                box-shadow: 0 0 15px rgba(66, 165, 245, 0.3) !important;
            }

            .btn-notification i {
                color: #90caf9 !important;
            }

            /* 다크 글로시 텍스트 색상 */
            body,
            .page-title,
            .page-title h1,
            .section-title,
            .section-title span,
            .panel-title,
            .list-header h2,
            .stats-label,
            .stats-value,
            .menu-link,
            .submenu-link,
            .day-name,
            .day-date,
            .mini-card,
            .mini-card strong,
            .status-title,
            .zone-label,
            .info-value,
            .total-num,
            .work-sub,
            .status-graph-info,
            .status-graph-info div,
            .today-table td,
            .today-table th,
            .styled-table td,
            .person-table td,
            .summary-table td,
            .input-group label,
            .input-label,
            .cost-label,
            .cost-value,
            .summary-label,
            .summary-value,
            .worker-item,
            .worker-name,
            .worker-info,
            .search-list-item,
            .search-list-item strong,
            .notification-item,
            .notification-text,
            .notification-time,
            .modal-body,
            .modal-body label,
            .modal-body span,
            .form-panel,
            .form-panel label,
            .list-panel,
            .cal-custom-header,
            #calMonthDisplay,
            .fc-daygrid-day-number,
            .fc-col-header-cell,
            .week-nav-btn,
            .time-display,
            #totalTimeDisplay,
            .pending-input,
            .price-input,
            .cost-input,
            .filter-label,
            .client-info,
            .address-info,
            .schedule-info,
            .total-price-text,
            .total-price-box,
            .w-name,
            .w-detail,
            .w-info,
            .worker-checkbox,
            .info-value b,
            .status-graph-info b {
                color: #e2e8f0 !important;
            }

            /* 강조 텍스트 - 네온 효과 */
            .stats-value,
            .total-num,
            .panel-title,
            .list-header h2 {
                text-shadow: 0 0 10px rgba(66, 165, 245, 0.3) !important;
            }

            /* 서브 텍스트 */
            .text-sub,
            .text-muted,
            .w-detail,
            .zone-label,
            .fc-day-other .fc-daygrid-day-number {
                color: #94a3b8 !important;
            }

            /* 달력 글로시 효과 */
            .fc-scrollgrid,
            .fc-theme-standard td,
            .fc-theme-standard th {
                border-color: rgba(100, 181, 246, 0.1) !important;
            }

            .fc-col-header-cell {
                background: linear-gradient(180deg,
                    rgba(66, 165, 245, 0.15) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
            }

            .fc-daygrid-day-frame {
                background: transparent !important;
            }

            .fc-day-today {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.2) 0%,
                    rgba(66, 165, 245, 0.1) 100%) !important;
                border: 1px solid rgba(66, 165, 245, 0.3) !important;
            }

            /* 버튼 글로시 */
            .week-nav-btn,
            .cal-nav-btn {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.8) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.2) !important;
                color: #e2e8f0 !important;
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2) !important;
            }

            .week-nav-btn:hover,
            .cal-nav-btn:hover {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.2) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                border-color: rgba(66, 165, 245, 0.4) !important;
                box-shadow: 0 4px 16px rgba(66, 165, 245, 0.2) !important;
            }

            /* 상태 박스 글로시 */
            .status-box-item {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.8) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.12) !important;
                box-shadow:
                    0 4px 16px rgba(0, 0, 0, 0.25),
                    inset 0 1px 0 rgba(255, 255, 255, 0.05) !important;
            }

            /* 테이블 헤더 글로시 */
            .today-table th {
                background: linear-gradient(180deg,
                    rgba(66, 165, 245, 0.15) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                color: #90caf9 !important;
                border-color: rgba(100, 181, 246, 0.15) !important;
            }

            /* Select 드롭다운 글로시 */
            select,
            #calYearSelect {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.8) 100%) !important;
                color: #e2e8f0 !important;
                border: 1px solid rgba(100, 181, 246, 0.2) !important;
            }

            select option {
                background: rgba(30, 41, 59, 0.98) !important;
                color: #e2e8f0 !important;
            }

            /* 도넛 차트 */
            .circle-bg {
                stroke: rgba(100, 181, 246, 0.2) !important;
            }

            /* Placeholder */
            ::placeholder {
                color: #64748b !important;
            }

            /* 주간 그리드 글로시 */
            .day-column {
                background: linear-gradient(180deg,
                    rgba(45, 55, 72, 0.85) 0%,
                    rgba(30, 41, 59, 0.8) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.1) !important;
            }

            .day-header {
                border-bottom: 1px solid rgba(100, 181, 246, 0.15) !important;
                background: linear-gradient(180deg,
                    rgba(66, 165, 245, 0.1) 0%,
                    transparent 100%) !important;
            }

            /* 미니카드 글로시 */
            .mini-card {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.15) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.15) !important;
                box-shadow:
                    0 4px 12px rgba(0, 0, 0, 0.2),
                    inset 0 1px 0 rgba(255, 255, 255, 0.05) !important;
            }

            .mini-card:hover {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.25) 0%,
                    rgba(45, 55, 72, 0.95) 100%) !important;
                box-shadow:
                    0 6px 20px rgba(66, 165, 245, 0.2),
                    inset 0 1px 0 rgba(255, 255, 255, 0.08) !important;
                transform: translateY(-2px);
            }

            /* 검색 영역 글로시 */
            .search-area {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.85) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.12) !important;
                backdrop-filter: blur(10px) !important;
            }

            /* 시간 컨트롤 글로시 */
            .time-control-box {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.85) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.12) !important;
            }

            .btn-time {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.15) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.2) !important;
                color: #e2e8f0 !important;
            }

            .btn-time:hover {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.3) 0%,
                    rgba(45, 55, 72, 0.95) 100%) !important;
                box-shadow: 0 0 15px rgba(66, 165, 245, 0.3) !important;
            }

            /* 비용 박스/서머리 글로시 */
            .cost-box,
            .live-summary,
            .summary-list-area,
            .worker-selection-area {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.85) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.12) !important;
                backdrop-filter: blur(10px) !important;
            }

            /* 추가 컨테이너 글로시 */
            .list-header,
            .summary-card,
            .list-container,
            .search-container,
            .filter-container,
            .table-container,
            .card,
            .panel,
            .box,
            .content-area,
            .data-table,
            .info-box,
            .detail-panel,
            .total-price-box {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.85) 0%,
                    rgba(30, 41, 59, 0.8) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.1) !important;
            }

            /* 테이블 행 글로시 */
            .summary-table tbody tr:nth-child(odd),
            .summary-table tbody tr:nth-child(even),
            .today-table tbody tr,
            .price-input,
            .cost-input,
            .address-list,
            .client-list,
            .schedule-list,
            .status-zone-graph,
            .status-zone-holiday,
            .status-zone-pending {
                background: rgba(45, 55, 72, 0.6) !important;
                border-color: rgba(100, 181, 246, 0.08) !important;
            }

            /* 선택된 워커 아이템 */
            .worker-item.selected {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.3) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                border-color: rgba(66, 165, 245, 0.5) !important;
                box-shadow: 0 0 20px rgba(66, 165, 245, 0.25) !important;
            }

            .worker-item.disabled {
                background: rgba(30, 41, 59, 0.5) !important;
                opacity: 0.5;
            }

            /* Textarea 글로시 */
            .custom-textarea,
            .custom-textarea:focus {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.8) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.2) !important;
                color: #e2e8f0 !important;
            }

            /* 입력 필드 hover/focus */
            .custom-input:hover,
            .custom-select:hover,
            .filter-select:hover,
            .input-group input:hover,
            .modal-search:hover,
            .search-area input:hover,
            .search-area select:hover {
                border-color: rgba(66, 165, 245, 0.4) !important;
            }

            .custom-input:focus,
            .custom-select:focus,
            .filter-select:focus,
            .input-group input:focus,
            .input-group textarea:focus,
            .modal-search:focus,
            .search-area input:focus,
            .search-area select:focus,
            .custom-textarea:focus,
            .cost-input:focus {
                border-color: rgba(66, 165, 245, 0.6) !important;
                box-shadow:
                    0 0 20px rgba(66, 165, 245, 0.25),
                    inset 0 2px 4px rgba(0, 0, 0, 0.1) !important;
            }

            /* 테이블 행 */
            .styled-table tbody tr,
            .person-table tbody tr,
            .summary-table tbody tr,
            .today-table tbody tr {
                background: rgba(45, 55, 72, 0.6) !important;
            }

            .styled-table tbody tr:nth-child(even),
            .person-table tbody tr:nth-child(even),
            .today-table tbody tr:nth-child(even) {
                background: rgba(30, 41, 59, 0.7) !important;
            }

            /* 드롭다운 옵션 */
            .custom-select option,
            .filter-select option,
            .theme-selector option {
                background: rgba(30, 41, 59, 0.98) !important;
                color: #e2e8f0 !important;
            }

            /* 알림 아이템 글로시 */
            .notification-item {
                background: linear-gradient(145deg,
                    rgba(45, 55, 72, 0.9) 0%,
                    rgba(30, 41, 59, 0.85) 100%) !important;
                border: 1px solid rgba(100, 181, 246, 0.1) !important;
            }

            .notification-item:hover {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.15) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
            }

            .notification-item.unread {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.2) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                border-left: 3px solid #42a5f5 !important;
            }

            /* 모달 글로시 */
            .modal-header {
                background: linear-gradient(180deg,
                    rgba(66, 165, 245, 0.15) 0%,
                    rgba(45, 55, 72, 0.95) 100%) !important;
                border-bottom: 1px solid rgba(100, 181, 246, 0.15) !important;
            }

            .modal-footer {
                background: linear-gradient(0deg,
                    rgba(66, 165, 245, 0.1) 0%,
                    rgba(45, 55, 72, 0.95) 100%) !important;
                border-top: 1px solid rgba(100, 181, 246, 0.15) !important;
            }

            .modal-close {
                color: #94a3b8 !important;
            }

            .modal-close:hover {
                color: #90caf9 !important;
                text-shadow: 0 0 10px rgba(66, 165, 245, 0.5) !important;
            }

            /* 배지 글로시 */
            .badge,
            .status-badge {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.2) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                color: #90caf9 !important;
                border: 1px solid rgba(66, 165, 245, 0.3) !important;
            }

            .badge-paid,
            .status-badge.paid {
                background: linear-gradient(145deg,
                    rgba(76, 175, 80, 0.25) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                color: #81c784 !important;
                border: 1px solid rgba(76, 175, 80, 0.4) !important;
                box-shadow: 0 0 10px rgba(76, 175, 80, 0.2) !important;
            }

            .badge-unpaid,
            .status-badge.unpaid {
                background: linear-gradient(145deg,
                    rgba(239, 83, 80, 0.25) 0%,
                    rgba(45, 55, 72, 0.9) 100%) !important;
                color: #ef9a9a !important;
                border: 1px solid rgba(239, 83, 80, 0.4) !important;
                box-shadow: 0 0 10px rgba(239, 83, 80, 0.2) !important;
            }

            /* 스크롤바 글로시 */
            ::-webkit-scrollbar-track {
                background: rgba(26, 32, 44, 0.8) !important;
            }

            ::-webkit-scrollbar-thumb {
                background: linear-gradient(180deg,
                    rgba(66, 165, 245, 0.4) 0%,
                    rgba(66, 165, 245, 0.2) 100%) !important;
                border-radius: 4px !important;
            }

            ::-webkit-scrollbar-thumb:hover {
                background: linear-gradient(180deg,
                    rgba(66, 165, 245, 0.6) 0%,
                    rgba(66, 165, 245, 0.3) 100%) !important;
            }

            /* 액션 버튼 글로시 */
            .btn-edit,
            .btn-primary,
            .btn-action,
            .action-btn {
                background: linear-gradient(145deg,
                    rgba(66, 165, 245, 0.9) 0%,
                    rgba(30, 136, 229, 0.9) 100%) !important;
                color: #ffffff !important;
                box-shadow:
                    0 4px 15px rgba(66, 165, 245, 0.4),
                    inset 0 1px 0 rgba(255, 255, 255, 0.2) !important;
            }

            .btn-edit:hover,
            .btn-primary:hover,
            .btn-action:hover,
            .action-btn:hover {
                box-shadow:
                    0 6px 25px rgba(66, 165, 245, 0.5),
                    inset 0 1px 0 rgba(255, 255, 255, 0.3) !important;
                transform: translateY(-1px);
            }

            .btn-delete {
                background: linear-gradient(145deg,
                    rgba(239, 83, 80, 0.9) 0%,
                    rgba(211, 47, 47, 0.9) 100%) !important;
                color: #ffffff !important;
                box-shadow: 0 4px 15px rgba(239, 83, 80, 0.3) !important;
            }

            /* 메뉴 호버 효과 */
            .menu-link:hover,
            .menu-item.active > .menu-link {
                background: linear-gradient(90deg,
                    rgba(66, 165, 245, 0.2) 0%,
                    transparent 100%) !important;
                border-left: 3px solid #42a5f5 !important;
            }

            .submenu-link:hover,
            .submenu-link.active {
                background: linear-gradient(90deg,
                    rgba(66, 165, 245, 0.15) 0%,
                    transparent 100%) !important;
                color: #90caf9 !important;
            }
        ` : ''}
    `;
}

// 테마 적용 함수
function applyTheme(themeKey) {
    const theme = themes[themeKey];
    if (!theme) return;

    const root = document.documentElement;

    // 기본 색상 변수 적용
    root.style.setProperty('--accent-green', theme.color);
    root.style.setProperty('--accent-light-green', theme.accent);
    root.style.setProperty('--accent-mint', theme.mint);
    root.style.setProperty('--accent-gold', theme.color);

    // 입력 필드 테두리
    root.style.setProperty('--input-border', theme.mint);

    // 다크 모드 특별 처리
    if (theme.isDark) {
        root.style.setProperty('--bg-color', '#37474f');
        root.style.setProperty('--sidebar-bg', '#263238');
        root.style.setProperty('--card-bg', '#455a64');
        root.style.setProperty('--box-bg', '#455a64');
        root.style.setProperty('--text-main', '#eceff1');
        root.style.setProperty('--text-sub', '#b0bec5');
        root.style.setProperty('--text-muted', '#78909c');
        root.style.setProperty('--input-bg', '#455a64');
        root.style.setProperty('--border-color', '#546e7a');
        root.style.setProperty('--border-light', '#3d5259');
        root.style.setProperty('--accent-bg', '#3d5259');
        root.style.setProperty('--accent-bg-mid', '#455a64');
        root.style.setProperty('--error-bg', '#5c2828');
        root.style.setProperty('--success-bg', '#2e5032');
        root.style.setProperty('--warning-bg', '#5c4a28');
        root.style.setProperty('--scrollbar-track', '#263238');
        root.style.setProperty('--scrollbar-thumb', '#546e7a');
        root.style.setProperty('--shadow-light', 'rgba(0, 0, 0, 0.2)');
        root.style.setProperty('--shadow-medium', 'rgba(0, 0, 0, 0.3)');
        root.style.setProperty('--shadow-accent', 'rgba(96, 125, 139, 0.3)');
        document.body.classList.add('dark-theme');
    } else {
        root.style.setProperty('--bg-color', '#f0f7f4');
        root.style.setProperty('--sidebar-bg', '#ffffff');
        root.style.setProperty('--card-bg', '#ffffff');
        root.style.setProperty('--box-bg', '#ffffff');
        root.style.setProperty('--text-main', '#1a1a2e');
        root.style.setProperty('--text-sub', '#5c5c6d');
        root.style.setProperty('--text-muted', '#8e8e9a');
        root.style.setProperty('--input-bg', '#f5f9f7');
        root.style.setProperty('--border-color', '#e0e0e0');
        root.style.setProperty('--border-light', '#f0f0f0');
        root.style.setProperty('--accent-bg', theme.lightBg);
        root.style.setProperty('--accent-bg-mid', theme.midBg);
        root.style.setProperty('--error-bg', '#ffebee');
        root.style.setProperty('--success-bg', theme.lightBg);
        root.style.setProperty('--warning-bg', '#fff3e0');
        root.style.setProperty('--scrollbar-track', '#f0f0f0');
        root.style.setProperty('--scrollbar-thumb', theme.mint);
        root.style.setProperty('--shadow-light', 'rgba(0, 0, 0, 0.05)');
        root.style.setProperty('--shadow-medium', 'rgba(0, 0, 0, 0.08)');
        root.style.setProperty('--shadow-accent', `${theme.accent}33`);
        document.body.classList.remove('dark-theme');
    }

    // 동적 스타일 업데이트
    updateDynamicStyles(theme);

    // 드롭다운 선택 상태 업데이트
    const selector = document.getElementById('themeSelector');
    if (selector) {
        selector.value = themeKey;
    }

    // localStorage에 저장
    localStorage.setItem('shinaneco-theme', themeKey);
}

// 저장된 테마 불러오기 및 적용
function loadSavedTheme() {
    const savedTheme = localStorage.getItem('shinaneco-theme');
    if (savedTheme && themes[savedTheme]) {
        applyTheme(savedTheme);
    } else {
        // 기본 테마 적용
        applyTheme('green');
    }
}

// 테마 드롭다운 HTML 생성
function createThemeDropdownHTML() {
    const savedTheme = localStorage.getItem('shinaneco-theme') || 'green';
    let optionsHTML = '';
    for (const [key, theme] of Object.entries(themes)) {
        const selected = key === savedTheme ? 'selected' : '';
        optionsHTML += `<option value="${key}" ${selected}>${theme.name}</option>`;
    }
    return `
        <div class="theme-selector-wrapper">
            <i class="fas fa-palette theme-icon"></i>
            <select id="themeSelector" class="theme-selector" onchange="applyTheme(this.value)">
                ${optionsHTML}
            </select>
        </div>
    `;
}

// 드롭다운 자동 삽입 (다양한 헤더 구조 지원)
function insertThemeSelector() {
    // 이미 삽입되어 있으면 중복 방지
    if (document.getElementById('themeSelector')) return;

    // 케이스 1: header-actions가 있는 경우 (dashboard.html)
    const headerActions = document.querySelector('.top-header .header-actions');
    if (headerActions) {
        const logoutBtn = headerActions.querySelector('.btn-logout');
        if (logoutBtn) {
            const tempDiv = document.createElement('div');
            tempDiv.innerHTML = createThemeDropdownHTML();
            headerActions.insertBefore(tempDiv.firstElementChild, logoutBtn);
            return;
        }
    }

    // 케이스 2: top-header에 직접 btn-logout이 있는 경우 (대부분의 페이지)
    const topHeader = document.querySelector('.top-header');
    if (topHeader) {
        const logoutBtn = topHeader.querySelector('.btn-logout');
        if (logoutBtn) {
            // header-actions wrapper 생성
            const actionsWrapper = document.createElement('div');
            actionsWrapper.className = 'header-actions';
            actionsWrapper.innerHTML = createThemeDropdownHTML();

            // 로그아웃 버튼을 wrapper로 이동
            const logoutClone = logoutBtn.cloneNode(true);
            actionsWrapper.appendChild(logoutClone);

            // 기존 로그아웃 버튼 교체
            logoutBtn.parentNode.replaceChild(actionsWrapper, logoutBtn);
            return;
        }
    }

    // 케이스 3: header 태그에 직접 있는 경우
    const header = document.querySelector('header');
    if (header) {
        const logoutBtn = header.querySelector('.btn-logout');
        if (logoutBtn) {
            const actionsWrapper = document.createElement('div');
            actionsWrapper.className = 'header-actions';
            actionsWrapper.innerHTML = createThemeDropdownHTML();

            const logoutClone = logoutBtn.cloneNode(true);
            actionsWrapper.appendChild(logoutClone);

            logoutBtn.parentNode.replaceChild(actionsWrapper, logoutBtn);
        }
    }
}

// 초기화 함수
function initThemeSelector() {
    // 테마 드롭다운 삽입
    insertThemeSelector();

    // 저장된 테마 적용 (드롭다운 삽입 후)
    loadSavedTheme();
}

// 페이지 로드 전에 테마 적용 (깜박임 방지)
(function() {
    const savedTheme = localStorage.getItem('shinaneco-theme');
    if (savedTheme && themes[savedTheme]) {
        // 즉시 배경 적용
        const theme = themes[savedTheme];
        document.documentElement.style.setProperty('--accent-green', theme.color);
        document.documentElement.style.setProperty('--accent-light-green', theme.accent);
        document.documentElement.style.setProperty('--accent-mint', theme.mint);

        // body가 있으면 바로 적용
        if (document.body) {
            document.body.style.background = theme.bg;
        }
    }
})();

// DOM 로드 완료 시 초기화
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initThemeSelector);
} else {
    initThemeSelector();
}
