document.addEventListener('DOMContentLoaded', function () {

    // 1. 나이 자동 계산
    const yearInput = document.getElementById('birth-year');
    const monthSelect = document.getElementById('birth-month');
    const dayInput = document.getElementById('birth-day');
    const ageInput = document.getElementById('age');

    function calculateAge() {
        const year = parseInt(yearInput.value);
        const month = parseInt(monthSelect.value);
        const day = parseInt(dayInput.value);

        if (year && month && day) {
            const today = new Date();
            const birthDate = new Date(year, month - 1, day);

            let age = today.getFullYear() - birthDate.getFullYear();
            const m = today.getMonth() - birthDate.getMonth();

            if (m < 0 || (m === 0 && today.getDate() < birthDate.getDate())) {
                age--;
            }
            ageInput.value = (age < 0) ? "" : age + "세";
        }
    }

    if (yearInput) {
        yearInput.addEventListener('input', calculateAge);
        monthSelect.addEventListener('change', calculateAge);
        dayInput.addEventListener('input', calculateAge);
    }

    // 2. 비밀번호 불일치 확인 (빨간 테두리)
    const pwInput = document.getElementById('password');
    const confirmPwInput = document.getElementById('confirm_password');

    function checkPasswordMatch() {
        const pw = pwInput.value;
        const confirmPw = confirmPwInput.value;

        if (confirmPw.length > 0) {
            if (pw !== confirmPw) {
                confirmPwInput.classList.add('input-error');
            } else {
                confirmPwInput.classList.remove('input-error');
            }
        } else {
            confirmPwInput.classList.remove('input-error');
        }
    }

    if (pwInput) {
        pwInput.addEventListener('input', checkPasswordMatch);
        confirmPwInput.addEventListener('input', checkPasswordMatch);
    }
});
