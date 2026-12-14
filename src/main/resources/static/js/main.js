/* 校园失物招领平台 —— 少量交互增强脚本 */
(function () {
    'use strict';

    // 删除类操作二次确认（form 上加 data-confirm 属性即可）
    document.addEventListener('submit', function (event) {
        var form = event.target;
        if (!(form instanceof HTMLFormElement)) {
            return;
        }
        var message = form.getAttribute('data-confirm');
        if (message && !window.confirm(message)) {
            event.preventDefault();
        }
    });

    // 提示条 4 秒后自动淡出
    var alerts = document.querySelectorAll('.alert-success');
    Array.prototype.forEach.call(alerts, function (el) {
        window.setTimeout(function () {
            el.style.transition = 'opacity .4s ease';
            el.style.opacity = '0';
            window.setTimeout(function () {
                el.style.display = 'none';
            }, 420);
        }, 4000);
    });
})();
