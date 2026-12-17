/**
 * XO Arena Frontend Application Controller
 * Connects the multi-page UI to the Spring Boot REST API.
 */
(() => {
    const API_BASE = '/api';

    const state = {
        mode: 'PVP',
        difficulty: 'MEDIUM',
        humanMark: 'X',
        game: null,
        busy: false,
        sessionScore: {
            xWins: 0,
            xLosses: 0,
            oWins: 0,
            oLosses: 0,
            draws: 0,
            rounds: 0
        },
        leaderboardCache: [],
        historyCache: []
    };

    const DIFFICULTY_HINTS = {
        EASY: 'Casual opponent that picks open spaces unpredictably.',
        MEDIUM: 'Tactical opponent that blocks threats and takes wins.',
        HARD: 'Unbeatable opponent that calculates every possible move.'
    };

    const VALID_PAGES = new Set(['home', 'play', 'leaderboard', 'history', 'how-to-play']);

    const SPEAKER_ON_SVG = `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/><path d="M15.54 8.46a5 5 0 0 1 0 7.07"/><path d="M19.07 4.93a10 10 0 0 1 0 14.14"/></svg>`;
    const SPEAKER_OFF_SVG = `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/><line x1="23" y1="9" x2="17" y2="15"/><line x1="17" y1="9" x2="23" y2="15"/></svg>`;

    // ==================== INITIALIZATION ====================
    document.addEventListener('DOMContentLoaded', () => {
        initAmbientParticles();
        initNavigation();
        initSoundButtons();
        initHeroPreview();
        initPlayControls();
        initLeaderboardControls();
        initHistoryControls();

        const initialPage = (window.location.hash || '#home').replace('#', '');
        navigateTo(VALID_PAGES.has(initialPage) ? initialPage : 'home', false);

        startNewMatch(true);
    });

    // ==================== AMBIENT PARTICLE FIELD ====================
    function initAmbientParticles() {
        const canvas = document.getElementById('bg-particles');
        if (!canvas) return;
        const ctx = canvas.getContext('2d');

        let width = (canvas.width = window.innerWidth);
        let height = (canvas.height = window.innerHeight);

        const dots = Array.from({ length: 38 }, () => ({
            x: Math.random() * width,
            y: Math.random() * height,
            vx: (Math.random() - 0.5) * 0.28,
            vy: (Math.random() - 0.5) * 0.28,
            r: Math.random() * 1.5 + 0.6,
            tint: Math.random() > 0.5 ? 'rgba(0, 229, 255, 0.35)' : 'rgba(168, 85, 247, 0.32)'
        }));

        window.addEventListener('resize', () => {
            width = canvas.width = window.innerWidth;
            height = canvas.height = window.innerHeight;
        });

        function render() {
            ctx.clearRect(0, 0, width, height);

            for (let i = 0; i < dots.length; i++) {
                const a = dots[i];
                a.x += a.vx;
                a.y += a.vy;

                if (a.x < 0 || a.x > width) a.vx *= -1;
                if (a.y < 0 || a.y > height) a.vy *= -1;

                ctx.beginPath();
                ctx.arc(a.x, a.y, a.r, 0, Math.PI * 2);
                ctx.fillStyle = a.tint;
                ctx.fill();

                for (let j = i + 1; j < dots.length; j++) {
                    const b = dots[j];
                    const dx = a.x - b.x;
                    const dy = a.y - b.y;
                    const dist = Math.hypot(dx, dy);
                    if (dist < 130) {
                        ctx.beginPath();
                        ctx.moveTo(a.x, a.y);
                        ctx.lineTo(b.x, b.y);
                        ctx.strokeStyle = `rgba(148, 163, 184, ${0.08 * (1 - dist / 130)})`;
                        ctx.lineWidth = 0.8;
                        ctx.stroke();
                    }
                }
            }

            requestAnimationFrame(render);
        }

        requestAnimationFrame(render);
    }

    // ==================== NAVIGATION ====================
    function initNavigation() {
        const navToggle = document.getElementById('nav-toggle');
        const navMenu = document.getElementById('nav-menu');

        if (navToggle && navMenu) {
            navToggle.addEventListener('click', () => {
                const open = navMenu.classList.toggle('open');
                navToggle.setAttribute('aria-expanded', String(open));
            });
        }

        document.addEventListener('click', (e) => {
            const trigger = e.target.closest('[data-nav]');
            if (!trigger) return;
            e.preventDefault();
            const target = trigger.getAttribute('data-nav');
            SoundFX.playClick();
            navigateTo(target, true);
            if (navMenu && navMenu.classList.contains('open')) {
                navMenu.classList.remove('open');
                navToggle?.setAttribute('aria-expanded', 'false');
            }
        });

        window.addEventListener('hashchange', () => {
            const page = (window.location.hash || '#home').replace('#', '');
            if (VALID_PAGES.has(page)) {
                navigateTo(page, false);
            }
        });
    }

    function navigateTo(pageName, updateHash) {
        if (!VALID_PAGES.has(pageName)) return;

        document.querySelectorAll('.page').forEach((sec) => {
            sec.classList.toggle('active', sec.id === `page-${pageName}`);
        });

        document.querySelectorAll('.nav-link').forEach((link) => {
            link.classList.toggle('active', link.getAttribute('data-nav') === pageName);
        });

        if (updateHash) {
            window.location.hash = pageName;
        }

        if (pageName === 'leaderboard') {
            fetchLeaderboard();
        } else if (pageName === 'history') {
            fetchHistory();
        }

        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    // ==================== SOUND TOGGLE ====================
    function initSoundButtons() {
        syncSoundUI();
        document.querySelectorAll('.sound-toggle').forEach((btn) => {
            btn.addEventListener('click', () => {
                SoundFX.toggleMute();
                syncSoundUI();
            });
        });
    }

    function syncSoundUI() {
        const muted = SoundFX.isMuted();
        document.querySelectorAll('.sound-toggle').forEach((btn) => {
            btn.classList.toggle('muted', muted);
            const icon = btn.querySelector('.sound-icon');
            const label = btn.querySelector('.sound-label');
            if (icon) icon.innerHTML = muted ? SPEAKER_OFF_SVG : SPEAKER_ON_SVG;
            if (label) label.textContent = muted ? 'SFX Off' : 'SFX On';
        });
    }

    // ==================== HERO ANIMATED PREVIEW ====================
    function initHeroPreview() {
        const boardEl = document.getElementById('preview-board');
        const statusEl = document.getElementById('preview-status');
        if (!boardEl || !statusEl) return;

        const cells = Array.from(boardEl.querySelectorAll('.preview-cell'));
        const script = [
            { idx: 4, mark: 'X', msg: "X's Turn" },
            { idx: 0, mark: 'O', msg: "O's Turn" },
            { idx: 2, mark: 'X', msg: "X's Turn" },
            { idx: 6, mark: 'O', msg: "O's Turn" },
            { idx: 1, mark: 'X', msg: "X's Turn" },
            { idx: 7, mark: 'O', msg: "O's Turn" },
            { idx: 8, mark: 'X', msg: "X's Turn" },
            { idx: 3, mark: 'O', msg: 'O Wins!', win: [0, 3, 6] }
        ];

        let step = 0;

        function resetPreview() {
            cells.forEach((cell) => {
                cell.textContent = '';
                cell.className = 'preview-cell';
            });
            statusEl.textContent = 'Live Round';
            step = 0;
        }

        setInterval(() => {
            if (step >= script.length) {
                resetPreview();
                return;
            }
            const move = script[step];
            const cell = cells[move.idx];
            cell.textContent = move.mark;
            cell.classList.add(move.mark === 'X' ? 'is-x' : 'is-o');
            statusEl.textContent = move.msg;
            if (move.win) {
                move.win.forEach((wIdx) => cells[wIdx].classList.add('is-win'));
            }
            step++;
        }, 1100);
    }

    // ==================== PLAY ARENA ====================
    function initPlayControls() {
        buildBoardCells();

        document.querySelectorAll('.seg-btn[data-mode]').forEach((btn) => {
            btn.addEventListener('click', () => {
                SoundFX.playClick();
                state.mode = btn.getAttribute('data-mode');
                document.querySelectorAll('.seg-btn[data-mode]').forEach((b) => b.classList.toggle('active', b === btn));
                updateSetupVisibility();
            });
        });

        document.querySelectorAll('.diff-btn[data-difficulty]').forEach((btn) => {
            btn.addEventListener('click', () => {
                SoundFX.playClick();
                state.difficulty = btn.getAttribute('data-difficulty');
                document.querySelectorAll('.diff-btn[data-difficulty]').forEach((b) => b.classList.toggle('active', b === btn));
                const hintEl = document.getElementById('difficulty-hint');
                if (hintEl) hintEl.textContent = DIFFICULTY_HINTS[state.difficulty];
            });
        });

        document.querySelectorAll('.mark-btn[data-mark]').forEach((btn) => {
            btn.addEventListener('click', () => {
                SoundFX.playClick();
                state.humanMark = btn.getAttribute('data-mark');
                document.querySelectorAll('.mark-btn[data-mark]').forEach((b) => b.classList.toggle('active', b === btn));
            });
        });

        document.getElementById('start-match-btn')?.addEventListener('click', () => {
            SoundFX.playClick();
            startNewMatch(false);
        });

        document.getElementById('restart-game-btn')?.addEventListener('click', () => {
            SoundFX.playClick();
            restartCurrentGame();
        });

        document.getElementById('reset-score-btn')?.addEventListener('click', () => {
            SoundFX.playClick();
            resetSessionScore();
        });

        updateSetupVisibility();
    }

    function updateSetupVisibility() {
        const isPvc = state.mode === 'PVC';
        document.getElementById('difficulty-group')?.classList.toggle('hidden', !isPvc);
        document.getElementById('human-mark-group')?.classList.toggle('hidden', !isPvc);
        document.getElementById('player-o-group')?.classList.toggle('hidden', isPvc);

        const playerXLabel = document.getElementById('player-x-label');
        const playerXInput = document.getElementById('player-x-input');
        if (playerXLabel && playerXInput) {
            playerXLabel.textContent = isPvc ? 'Your Player Name' : 'Player X Name';
            if (isPvc && playerXInput.value === 'Player 1') {
                playerXInput.value = 'Challenger';
            } else if (!isPvc && playerXInput.value === 'Challenger') {
                playerXInput.value = 'Player 1';
            }
        }
    }

    function buildBoardCells() {
        const boardEl = document.getElementById('game-board');
        if (!boardEl) return;
        boardEl.innerHTML = '';

        for (let r = 0; r < 3; r++) {
            for (let c = 0; c < 3; c++) {
                const cell = document.createElement('button');
                cell.type = 'button';
                cell.className = 'board-cell';
                cell.dataset.row = String(r);
                cell.dataset.col = String(c);
                cell.setAttribute('aria-label', `Row ${r + 1} Column ${c + 1}`);
                cell.addEventListener('click', () => handleCellClick(r, c));
                boardEl.appendChild(cell);
            }
        }
    }

    async function startNewMatch(silent) {
        const nameInputX = document.getElementById('player-x-input')?.value?.trim() || '';
        const nameInputO = document.getElementById('player-o-input')?.value?.trim() || '';

        const payload = {
            mode: state.mode,
            difficulty: state.mode === 'PVC' ? state.difficulty : null,
            humanMark: state.mode === 'PVC' ? state.humanMark : 'X',
            playerXName: state.mode === 'PVC'
                ? (state.humanMark === 'X' ? (nameInputX || 'Challenger') : null)
                : (nameInputX || 'Player 1'),
            playerOName: state.mode === 'PVC'
                ? (state.humanMark === 'O' ? (nameInputX || 'Challenger') : null)
                : (nameInputO || 'Player 2')
        };

        try {
            state.busy = true;
            setFeedback(silent ? '' : 'Starting new match...');
            const res = await fetch(`${API_BASE}/games`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            const data = await res.json();
            if (!res.ok) {
                throw new Error(data.message || 'Failed to start game');
            }

            state.game = data;
            renderGame();
            if (!silent) {
                setFeedback('New match ready.');
            }
        } catch (err) {
            setFeedback(err.message || 'Unable to connect to game service.', true);
            SoundFX.playError();
        } finally {
            state.busy = false;
        }
    }

    async function handleCellClick(row, col) {
        if (state.busy || !state.game) return;

        if (state.game.status !== 'IN_PROGRESS') {
            setFeedback('Match ended. Click "Restart Game" to play again.', true);
            SoundFX.playError();
            return;
        }

        if (state.game.board[row][col] !== '') {
            setFeedback('That cell is already occupied.', true);
            SoundFX.playError();
            return;
        }

        const expectedMark = state.game.currentTurn;
        try {
            state.busy = true;
            setFeedback('');
            const res = await fetch(`${API_BASE}/games/${state.game.gameId}/moves`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ row, col })
            });

            const data = await res.json();
            if (!res.ok) {
                throw new Error(data.message || 'Invalid move');
            }

            const prevStatus = state.game.status;
            state.game = data;

            SoundFX.playMove(expectedMark);
            if (data.lastAiMove && data.status === 'IN_PROGRESS') {
                setTimeout(() => SoundFX.playMove(expectedMark === 'X' ? 'O' : 'X'), 140);
            }

            renderGame();

            if (prevStatus === 'IN_PROGRESS' && data.status !== 'IN_PROGRESS') {
                handleMatchEnd(data);
            }
        } catch (err) {
            setFeedback(err.message, true);
            SoundFX.playError();
        } finally {
            state.busy = false;
        }
    }

    async function restartCurrentGame() {
        if (!state.game) {
            return startNewMatch(false);
        }
        try {
            state.busy = true;
            const res = await fetch(`${API_BASE}/games/${state.game.gameId}/restart`, {
                method: 'POST'
            });
            const data = await res.json();
            if (!res.ok) {
                return startNewMatch(false);
            }
            state.game = data;
            renderGame();
            setFeedback('New round started.');
        } catch {
            await startNewMatch(false);
        } finally {
            state.busy = false;
        }
    }

    function handleMatchEnd(game) {
        state.sessionScore.rounds++;
        if (game.status === 'X_WON') {
            state.sessionScore.xWins++;
            state.sessionScore.oLosses++;
            SoundFX.playWin();
            ConfettiFX.launch();
            setFeedback(`${game.winnerName} (X) wins the round!`);
        } else if (game.status === 'O_WON') {
            state.sessionScore.oWins++;
            state.sessionScore.xLosses++;
            SoundFX.playWin();
            ConfettiFX.launch();
            setFeedback(`${game.winnerName} (O) wins the round!`);
        } else if (game.status === 'DRAW') {
            state.sessionScore.draws++;
            SoundFX.playDraw();
            setFeedback('Round ended in a Draw.');
        }
        renderScoreboard();
    }

    function resetSessionScore() {
        state.sessionScore = {
            xWins: 0,
            xLosses: 0,
            oWins: 0,
            oLosses: 0,
            draws: 0,
            rounds: 0
        };
        renderScoreboard();
        setFeedback('Scoreboard reset.');
    }

    function renderGame() {
        const game = state.game;
        if (!game) return;

        const banner = document.getElementById('turn-banner');
        const turnText = document.getElementById('turn-text');
        if (banner && turnText) {
            banner.className = 'turn-banner';
            if (game.status === 'IN_PROGRESS') {
                banner.classList.add(game.currentTurn === 'X' ? 'turn-x' : 'turn-o');
                turnText.textContent = `${game.activePlayerName}'s Turn (${game.currentTurn})`;
            } else if (game.status === 'DRAW') {
                banner.classList.add('turn-draw');
                turnText.textContent = 'Match Draw';
            } else {
                banner.classList.add('turn-win');
                turnText.textContent = `${game.winnerName} (${game.winnerMark}) Wins!`;
            }
        }

        const winningCoords = new Set(
            (game.winningLine || []).map(([r, c]) => `${r}-${c}`)
        );
        const aiMoveKey = game.lastAiMove ? `${game.lastAiMove[0]}-${game.lastAiMove[1]}` : null;

        document.querySelectorAll('#game-board .board-cell').forEach((cell) => {
            const r = Number(cell.dataset.row);
            const c = Number(cell.dataset.col);
            const val = game.board[r][c];
            const key = `${r}-${c}`;

            cell.className = 'board-cell';
            cell.disabled = val !== '' || game.status !== 'IN_PROGRESS';

            if (val === 'X') {
                cell.classList.add('cell-x');
                cell.innerHTML = createMarkSvg('X');
            } else if (val === 'O') {
                cell.classList.add('cell-o');
                cell.innerHTML = createMarkSvg('O');
            } else {
                cell.innerHTML = '';
            }

            if (winningCoords.has(key)) {
                cell.classList.add('win-cell');
            }
            if (aiMoveKey === key) {
                cell.classList.add('ai-last');
            }
        });

        renderWinLine(game.winningLine, game.winnerMark);
        renderScoreboard();
        renderMoveLog(game.moveLog || []);
    }

    function createMarkSvg(mark) {
        if (mark === 'X') {
            return `
                <svg class="mark-svg" viewBox="0 0 100 100" aria-hidden="true">
                    <line x1="22" y1="22" x2="78" y2="78" stroke="#00e5ff" stroke-width="12" stroke-linecap="round"/>
                    <line x1="78" y1="22" x2="22" y2="78" stroke="#00e5ff" stroke-width="12" stroke-linecap="round"/>
                </svg>`;
        }
        return `
            <svg class="mark-svg" viewBox="0 0 100 100" aria-hidden="true">
                <circle cx="50" cy="50" r="30" fill="none" stroke="#a855f7" stroke-width="12"/>
            </svg>`;
    }

    function renderWinLine(winningLine, winnerMark) {
        const svg = document.getElementById('win-line-svg');
        const line = document.getElementById('win-line');
        if (!svg || !line) return;

        svg.className = 'win-line-svg';
        if (!winningLine || winningLine.length !== 3) {
            line.setAttribute('x1', '0');
            line.setAttribute('y1', '0');
            line.setAttribute('x2', '0');
            line.setAttribute('y2', '0');
            return;
        }

        const center = (idx) => 54 + idx * 96;
        const [r1, c1] = winningLine[0];
        const [r2, c2] = winningLine[2];

        line.setAttribute('x1', String(center(c1)));
        line.setAttribute('y1', String(center(r1)));
        line.setAttribute('x2', String(center(c2)));
        line.setAttribute('y2', String(center(r2)));

        svg.classList.add('active', winnerMark === 'X' ? 'win-x' : 'win-o');
    }

    function renderScoreboard() {
        const game = state.game;
        if (game) {
            document.getElementById('score-x-name').textContent = game.playerXName;
            document.getElementById('score-o-name').textContent = game.playerOName;
        }
        const s = state.sessionScore;
        document.getElementById('score-x-wins').textContent = String(s.xWins);
        document.getElementById('score-x-losses').textContent = String(s.xLosses);
        document.getElementById('score-x-draws').textContent = String(s.draws);

        document.getElementById('score-o-wins').textContent = String(s.oWins);
        document.getElementById('score-o-losses').textContent = String(s.oLosses);
        document.getElementById('score-o-draws').textContent = String(s.draws);

        document.getElementById('score-total-draws').textContent = String(s.draws);
        document.getElementById('score-total-rounds').textContent = String(s.rounds);
    }

    function renderMoveLog(logs) {
        const listEl = document.getElementById('move-log');
        if (!listEl) return;

        if (!logs.length) {
            listEl.innerHTML = '<li class="move-log-empty">Make a move to begin...</li>';
            return;
        }

        listEl.innerHTML = logs
            .map((entry, i) => `<li><span>#${i + 1}</span><span>${escapeHtml(entry)}</span></li>`)
            .join('');
        listEl.scrollTop = listEl.scrollHeight;
    }

    function setFeedback(message, isError = false) {
        const el = document.getElementById('game-feedback');
        if (!el) return;
        el.textContent = message;
        el.classList.toggle('error', isError);
    }

    // ==================== LEADERBOARD ====================
    function initLeaderboardControls() {
        document.getElementById('refresh-leaderboard-btn')?.addEventListener('click', () => {
            SoundFX.playClick();
            fetchLeaderboard();
        });
        document.getElementById('leaderboard-search')?.addEventListener('input', renderLeaderboard);
        document.getElementById('leaderboard-filter')?.addEventListener('change', renderLeaderboard);
    }

    async function fetchLeaderboard() {
        try {
            const res = await fetch(`${API_BASE}/leaderboard`);
            if (!res.ok) throw new Error('Failed to load leaderboard');
            state.leaderboardCache = await res.json();
            renderLeaderboard();
        } catch (err) {
            const tbody = document.getElementById('leaderboard-tbody');
            if (tbody) {
                tbody.innerHTML = `<tr><td colspan="8" class="empty-cell">${escapeHtml(err.message)}</td></tr>`;
            }
        }
    }

    function renderLeaderboard() {
        const search = (document.getElementById('leaderboard-search')?.value || '').trim().toLowerCase();
        const filter = document.getElementById('leaderboard-filter')?.value || 'ALL';

        const filtered = state.leaderboardCache.filter((entry) => {
            if (search && !entry.playerName.toLowerCase().includes(search)) return false;
            if (filter === 'HUMAN' && entry.computer) return false;
            if (filter === 'BOT' && !entry.computer) return false;
            return true;
        });

        const podiumEl = document.getElementById('podium-grid');
        if (podiumEl) {
            const topThree = filtered.slice(0, 3);
            const labels = ['#1 LEADER', '#2 RUNNER-UP', '#3 CONTENDER'];
            podiumEl.innerHTML = topThree.length
                ? topThree.map((item, idx) => `
                    <div class="glass-card podium-card rank-${idx + 1}">
                        <div class="podium-rank">${labels[idx]}</div>
                        <div class="podium-name">${escapeHtml(item.playerName)}</div>
                        <div class="podium-meta">${item.wins} Wins • ${item.winRate.toFixed(1)}% Win Rate</div>
                    </div>
                `).join('')
                : '';
        }

        const tbody = document.getElementById('leaderboard-tbody');
        if (!tbody) return;

        if (!filtered.length) {
            tbody.innerHTML = '<tr><td colspan="8" class="empty-cell">No ranked players yet. Finish a match to appear here!</td></tr>';
            return;
        }

        tbody.innerHTML = filtered.map((entry, idx) => `
            <tr>
                <td><strong>#${idx + 1}</strong></td>
                <td><strong>${escapeHtml(entry.playerName)}</strong></td>
                <td><span class="type-badge ${entry.computer ? 'bot' : 'human'}">${entry.computer ? 'BOT' : 'HUMAN'}</span></td>
                <td><span class="text-cyan">${entry.wins}</span></td>
                <td>${entry.losses}</td>
                <td>${entry.draws}</td>
                <td>${entry.gamesPlayed}</td>
                <td>
                    <div class="winrate-wrap">
                        <div class="winrate-bar"><div class="winrate-fill" style="width:${Math.min(100, entry.winRate)}%"></div></div>
                        <span>${entry.winRate.toFixed(1)}%</span>
                    </div>
                </td>
            </tr>
        `).join('');
    }

    // ==================== MATCH HISTORY ====================
    function initHistoryControls() {
        document.getElementById('refresh-history-btn')?.addEventListener('click', () => {
            SoundFX.playClick();
            fetchHistory();
        });
        document.getElementById('history-search')?.addEventListener('input', renderHistory);
        document.getElementById('history-mode-filter')?.addEventListener('change', renderHistory);
    }

    async function fetchHistory() {
        try {
            const res = await fetch(`${API_BASE}/history`);
            if (!res.ok) throw new Error('Failed to load match history');
            state.historyCache = await res.json();
            renderHistory();
        } catch (err) {
            const container = document.getElementById('history-list');
            if (container) {
                container.innerHTML = `<div class="glass-card empty-state">${escapeHtml(err.message)}</div>`;
            }
        }
    }

    function renderHistory() {
        const container = document.getElementById('history-list');
        if (!container) return;

        const search = (document.getElementById('history-search')?.value || '').trim().toLowerCase();
        const modeFilter = document.getElementById('history-mode-filter')?.value || 'ALL';

        const filtered = state.historyCache.filter((m) => {
            if (modeFilter !== 'ALL' && m.mode !== modeFilter) return false;
            if (search) {
                const hay = `${m.playerXName} ${m.playerOName} ${m.winnerName}`.toLowerCase();
                if (!hay.includes(search)) return false;
            }
            return true;
        });

        if (!filtered.length) {
            container.innerHTML = '<div class="glass-card empty-state">No matches recorded yet. Play a match to build your history!</div>';
            return;
        }

        container.innerHTML = filtered.map((m) => {
            const resultClass = m.status === 'X_WON' ? 'result-x' : (m.status === 'O_WON' ? 'result-o' : 'result-draw');
            const resultText = m.status === 'DRAW' ? 'Draw' : `Winner: ${m.winnerName} (${m.winnerMark})`;
            const modeLabel = m.mode === 'PVC' ? `vs Computer (${m.difficulty || 'MEDIUM'})` : 'PvP';
            const cells = (m.boardSnapshot || '---------').split('').map((ch) => {
                if (ch === 'X') return '<span class="mark-x">X</span>';
                if (ch === 'O') return '<span class="mark-o">O</span>';
                return '<span></span>';
            }).join('');

            return `
                <article class="glass-card history-card">
                    <div class="history-meta">
                        <span class="history-date">${formatDate(m.playedAt)}</span>
                        <div class="history-players">
                            <span class="text-cyan">${escapeHtml(m.playerXName)}</span>
                            <span class="vs-divider"> VS </span>
                            <span class="text-purple">${escapeHtml(m.playerOName)}</span>
                        </div>
                        <div class="history-badges">
                            <span class="tag-pill ${resultClass}">${escapeHtml(resultText)}</span>
                            <span class="tag-pill">${escapeHtml(modeLabel)}</span>
                            <span class="tag-pill">${m.moveCount} Moves</span>
                        </div>
                    </div>
                    <div class="mini-snapshot" aria-label="Final board state">${cells}</div>
                </article>
            `;
        }).join('');
    }

    // ==================== UTILITIES ====================
    function formatDate(isoStr) {
        if (!isoStr) return '';
        const date = new Date(isoStr);
        if (Number.isNaN(date.getTime())) return isoStr;
        return date.toLocaleString(undefined, {
            dateStyle: 'medium',
            timeStyle: 'short'
        });
    }

    function escapeHtml(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }
})();
