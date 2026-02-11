// 테마 즉시 초기화 (페이지 로드 전 실행)
(function(){
    var t = localStorage.getItem('shinaneco-theme');
    var b = {
        'green': 'linear-gradient(135deg,#e8f5e9 0%,#f1f8e9 50%,#e3f2fd 100%)',
        'blue': 'linear-gradient(135deg,#e3f2fd 0%,#bbdefb 50%,#e1f5fe 100%)',
        'purple': 'linear-gradient(135deg,#f3e5f5 0%,#e1bee7 50%,#ede7f6 100%)',
        'orange': 'linear-gradient(135deg,#fff3e0 0%,#ffe0b2 50%,#fff8e1 100%)',
        'pink': 'linear-gradient(135deg,#fce4ec 0%,#f8bbd0 50%,#fff0f5 100%)',
        'teal': 'linear-gradient(135deg,#e0f2f1 0%,#b2dfdb 50%,#e0f7fa 100%)',
        'brown': 'linear-gradient(135deg,#efebe9 0%,#d7ccc8 50%,#faf7f5 100%)',
        'navy': 'linear-gradient(135deg,#e8eaf6 0%,#c5cae9 50%,#e3f2fd 100%)',
        'dark': 'linear-gradient(135deg,#263238 0%,#37474f 50%,#455a64 100%)',
        'gold': 'linear-gradient(135deg,#fffde7 0%,#fff9c4 50%,#fff8e1 100%)'
    };
    if (t && b[t]) {
        var style = document.createElement('style');
        style.textContent = 'body,.dashboard-container{background:' + b[t] + ' !important;}';
        document.head.appendChild(style);
    }
})();
