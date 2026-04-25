let charts = {};

const DB_COLORS = {
    Redis: { bar: 'rgba(248,113,113,0.75)', border: '#f87171' },
    MongoDB: { bar: 'rgba(74,222,128,0.75)', border: '#4ade80' },
    Couchbase: { bar: 'rgba(251,146,60,0.75)', border: '#fb923c' }
};

const CHART_OPTS = {
    responsive: true,
    plugins: { legend: { labels: { color: '#e2e8f0', font: { size: 12 } } } },
    scales: {
        x: { ticks: { color: '#94a3b8' }, grid: { color: '#2d3148' } },
        y: { ticks: { color: '#94a3b8' }, grid: { color: '#2d3148' }, beginAtZero: true }
    }
};

async function runBenchmark() {
    const iterations = parseInt(document.getElementById('iterations').value) || 100;
    const btn = document.getElementById('runBtn');
    const loader = document.getElementById('loader');
    const errorEl = document.getElementById('error');
    const section = document.getElementById('resultsSection');

    btn.disabled = true;
    loader.classList.remove('hidden');
    errorEl.classList.add('hidden');
    section.classList.add('hidden');

    try {
        const res = await fetch(`/api/benchmark/all?iterations=${iterations}`);
        if (!res.ok) throw new Error(`HTTP ${res.status} — ${res.statusText}`);
        const data = await res.json();

        renderTable(data);
        renderCharts(data);
        renderVerdict(data);
        section.classList.remove('hidden');
    } catch (err) {
        errorEl.textContent =
            `❌ Erreur : ${err.message}. Vérifiez que Spring Boot tourne sur localhost:8080 `
            + `et que Redis, MongoDB et Couchbase sont démarrés.`;
        errorEl.classList.remove('hidden');
    } finally {
        loader.classList.add('hidden');
        btn.disabled = false;
    }
}

// ── Table ──────────────────────────────────────────────────────────────────────
function renderTable(data) {
    const tbody = document.getElementById('resultsBody');
    tbody.innerHTML = '';
    const dbs = ['Redis', 'MongoDB', 'Couchbase'];
    const ops = ['CREATE', 'READ', 'UPDATE', 'DELETE'];

    // Afficher dans l'ordre : toutes les ops de Redis, puis MongoDB, puis Couchbase
    dbs.forEach(db => {
        ops.forEach(op => {
            const r = data.find(x => x.database === db && x.operation === op);
            if (!r) return;
            const avg = r.durationMs >= 0
                ? (r.durationMs / r.iterations).toFixed(3) + ' ms' : '—';
            const dur = r.durationMs >= 0 ? `<strong>${r.durationMs} ms</strong>` : '—';
            tbody.innerHTML += `
        <tr>
          <td class="db-${db.toLowerCase()}">${db}</td>
          <td><span class="op-badge op-${r.operation}">${r.operation}</span></td>
          <td>${r.iterations}</td>
          <td>${dur}</td>
          <td>${avg}</td>
          <td class="${r.status === 'SUCCESS' ? 'status-ok' : 'status-err'}">${r.status}</td>
        </tr>`;
        });
    });
}

// ── Charts ─────────────────────────────────────────────────────────────────────
function renderCharts(data) {
    const ops = ['CREATE', 'READ', 'UPDATE', 'DELETE'];
    const dbs = ['Redis', 'MongoDB', 'Couchbase'];
    const iter = data[0]?.iterations ?? 1;

    const totals = {};
    const avgs = {};
    dbs.forEach(db => {
        totals[db] = ops.map(op =>
            data.find(r => r.database === db && r.operation === op)?.durationMs ?? 0);
        avgs[db] = totals[db].map(v => +(v / iter).toFixed(3));
    });

    // Détruire anciens graphiques
    Object.values(charts).forEach(c => c.destroy());
    charts = {};

    // 1. Bar — durée totale
    charts.bar = new Chart(document.getElementById('barChart'), {
        type: 'bar',
        data: {
            labels: ops,
            datasets: dbs.map(db => ({
                label: db,
                data: totals[db],
                backgroundColor: DB_COLORS[db].bar,
                borderColor: DB_COLORS[db].border,
                borderWidth: 1
            }))
        },
        options: CHART_OPTS
    });

    // 2. Bar — moyenne par op
    charts.avg = new Chart(document.getElementById('avgChart'), {
        type: 'bar',
        data: {
            labels: ops,
            datasets: dbs.map(db => ({
                label: db,
                data: avgs[db],
                backgroundColor: DB_COLORS[db].bar,
                borderColor: DB_COLORS[db].border,
                borderWidth: 1
            }))
        },
        options: CHART_OPTS
    });

    // 3. Radar — profil global
    charts.radar = new Chart(document.getElementById('radarChart'), {
        type: 'radar',
        data: {
            labels: ops,
            datasets: dbs.map(db => ({
                label: db,
                data: totals[db],
                backgroundColor: DB_COLORS[db].bar.replace('0.75', '0.2'),
                borderColor: DB_COLORS[db].border,
                borderWidth: 2,
                pointBackgroundColor: DB_COLORS[db].border
            }))
        },
        options: {
            responsive: true,
            plugins: { legend: { labels: { color: '#e2e8f0' } } },
            scales: {
                r: {
                    ticks: { color: '#94a3b8', backdropColor: 'transparent' },
                    grid: { color: '#2d3148' },
                    angleLines: { color: '#2d3148' },
                    pointLabels: { color: '#e2e8f0' }
                }
            }
        }
    });

    // 4. Score normalisé — score = durée / min pour chaque op (1.0 = meilleur)
    const scores = {};
    dbs.forEach(db => { scores[db] = []; });
    ops.forEach((op, i) => {
        const vals = dbs.map(db => totals[db][i]);
        const minVal = Math.min(...vals.filter(v => v > 0)) || 1;
        dbs.forEach(db => {
            scores[db].push(+(totals[db][i] / minVal).toFixed(2));
        });
    });

    charts.score = new Chart(document.getElementById('scoreChart'), {
        type: 'bar',
        data: {
            labels: ops,
            datasets: dbs.map(db => ({
                label: db,
                data: scores[db],
                backgroundColor: DB_COLORS[db].bar,
                borderColor: DB_COLORS[db].border,
                borderWidth: 1
            }))
        },
        options: {
            ...CHART_OPTS,
            plugins: {
                ...CHART_OPTS.plugins,
                tooltip: {
                    callbacks: {
                        label: ctx => ` ${ctx.dataset.label}: ${ctx.raw}x (1.0 = meilleur)`
                    }
                }
            }
        }
    });
}

// ── Verdict ────────────────────────────────────────────────────────────────────
function renderVerdict(data) {
    const ops = ['CREATE', 'READ', 'UPDATE', 'DELETE'];
    const dbs = ['Redis', 'MongoDB', 'Couchbase'];
    const wins = { Redis: 0, MongoDB: 0, Couchbase: 0 };

    let cards = '';
    ops.forEach(op => {
        const results = dbs
            .map(db => ({ db, ms: data.find(r => r.database === db && r.operation === op)?.durationMs ?? Infinity }))
            .filter(r => r.ms >= 0)
            .sort((a, b) => a.ms - b.ms);

        if (!results.length) return;
        const best = results[0];
        wins[best.db]++;

        const dbClass = `db-${best.db.toLowerCase()}`;
        cards += `
      <div class="verdict-card">
        <div class="op-label">${op}</div>
        <div class="winner-name ${dbClass}">${best.db}</div>
        <div class="winner-time">${best.ms} ms</div>
      </div>`;
    });

    const sorted = Object.entries(wins).sort((a, b) => b[1] - a[1]);
    const champion = sorted[0][0];
    const champClass = `db-${champion.toLowerCase()}`;

    let ranking = sorted
        .map(([db, w]) => `<span class="db-${db.toLowerCase()}">${db}</span> : ${w} victoire(s)`)
        .join(' &nbsp;|&nbsp; ');

    document.getElementById('verdict').innerHTML = `
    <h3>🏆 Verdict — Champion global : <span class="${champClass}">${champion}</span></h3>
    <div class="verdict-grid">${cards}</div>
    <div class="overall-box">
      ${ranking}<br/>
      <small style="color:#64748b">Score relatif : 1.0 = meilleur sur l'opération. Plus la valeur est proche de 1, plus la base est rapide relativement aux autres.</small>
    </div>`;
}