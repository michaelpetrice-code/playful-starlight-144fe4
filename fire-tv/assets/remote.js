(function () {
    if (document.getElementById('the-local-tv-focus')) return;
    var style = document.createElement('style');
    style.id = 'the-local-tv-focus';
    style.textContent = ':focus { outline: 3px solid #f0c577 !important; outline-offset: 2px !important; }';
    document.head.appendChild(style);

    var directions = {ArrowLeft: [-1, 0], ArrowRight: [1, 0], ArrowUp: [0, -1], ArrowDown: [0, 1]};
    var selector = 'a[href], button, input, select, textarea, summary, [tabindex], [contenteditable="true"]';

    document.addEventListener('keydown', function (event) {
        var direction = directions[event.key];
        var active = document.activeElement;
        if (!direction || event.defaultPrevented || event.altKey || event.ctrlKey || event.metaKey ||
            active.matches('input, select, textarea, audio, video, [contenteditable="true"]')) return;

        var dialog = active.closest('[aria-modal="true"], dialog[open]');
        var scope = dialog || document;
        var candidates = Array.prototype.filter.call(scope.querySelectorAll(selector), function (node) {
            var rect = node.getBoundingClientRect();
            var style = getComputedStyle(node);
            return node !== active && node.tabIndex >= 0 && !node.disabled &&
                !node.closest('[inert], [aria-hidden="true"]') &&
                style.visibility === 'visible' && rect.width > 0 && rect.height > 0 &&
                rect.bottom > 0 && rect.top < innerHeight && rect.right > 0 && rect.left < innerWidth;
        });

        var next = candidates[0];
        if (active !== document.body && active !== document.documentElement) {
            var origin = active.getBoundingClientRect();
            var best = Infinity;
            next = null;
            candidates.forEach(function (node) {
                var rect = node.getBoundingClientRect();
                var dx = (rect.left + rect.right - origin.left - origin.right) / 2;
                var dy = (rect.top + rect.bottom - origin.top - origin.bottom) / 2;
                var forward = dx * direction[0] + dy * direction[1];
                var sideways = Math.abs(dx * direction[1] + dy * direction[0]);
                if (forward <= 2) return;
                var score = forward + sideways * 3;
                if (score < best) {
                    next = node;
                    best = score;
                }
            });
        }

        if (next) {
            event.preventDefault();
            next.focus();
            next.scrollIntoView({block: 'nearest', inline: 'nearest'});
        }
    });
})();
