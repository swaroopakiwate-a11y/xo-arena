/**
 * Neon Confetti Animation Engine for Victory Celebrations.
 */
const ConfettiFX = (() => {
    const COLORS = ['#00f3ff', '#bc13fe', '#ffd166', '#00e676', '#ffffff'];
    let particles = [];
    let animId = null;

    function launch() {
        const canvas = document.getElementById('confetti-canvas');
        if (!canvas) return;
        const ctx = canvas.getContext('2d');

        canvas.width = window.innerWidth;
        canvas.height = window.innerHeight;

        particles = Array.from({ length: 130 }, () => ({
            x: canvas.width * (0.2 + Math.random() * 0.6),
            y: canvas.height * 0.32,
            vx: (Math.random() - 0.5) * 14,
            vy: -Math.random() * 12 - 4,
            size: Math.random() * 7 + 4,
            color: COLORS[Math.floor(Math.random() * COLORS.length)],
            rotation: Math.random() * Math.PI * 2,
            spin: (Math.random() - 0.5) * 0.22,
            life: 1
        }));

        if (animId) {
            cancelAnimationFrame(animId);
        }

        function tick() {
            ctx.clearRect(0, 0, canvas.width, canvas.height);
            particles = particles.filter((p) => p.life > 0.02 && p.y < canvas.height + 30);

            for (const p of particles) {
                p.x += p.vx;
                p.y += p.vy;
                p.vy += 0.34; // gravity
                p.vx *= 0.99;
                p.rotation += p.spin;
                p.life -= 0.011;

                ctx.save();
                ctx.translate(p.x, p.y);
                ctx.rotate(p.rotation);
                ctx.globalAlpha = Math.max(0, p.life);
                ctx.fillStyle = p.color;
                ctx.fillRect(-p.size / 2, -p.size / 2, p.size, p.size * 0.6);
                ctx.restore();
            }

            if (particles.length > 0) {
                animId = requestAnimationFrame(tick);
            } else {
                ctx.clearRect(0, 0, canvas.width, canvas.height);
                animId = null;
            }
        }

        animId = requestAnimationFrame(tick);
    }

    return { launch };
})();
