let barChartInstance = null;
let avgChartInstance = null;

async function runBenchmark() {
    const iterations = parseInt(document.getElementById('iterations').value) || 100;
    const btn = document.getElementById('runBtn');
    const loader = document.getElementById('loader');
    const errorBox = document.getElementById('error');
    const section = document.getElementById('resultsSection');

    // Reset UI
    btn.disabled = true;
    loader.classList.remove('hidden');
    errorBox.classList.add('hidden');
    section.classList.add('hidden');

    try {
        const res = await fetch(`/api/benchmark/all?iterations=${iterations}`);
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const data = await res.json();

        renderTable(data);
        renderCharts(data);
        renderVerdict(data);

        section.classList.remove('hidden');
    } catch (err) {
        errorBox.textContent = `❌ Erreur : ${err.message}. Vérifiez que Spring Boot tourne sur localhost:8080.`;
        errorBox.classList.remove('hidden');
    } finally {
        loader.classList.add('hidden');
        btn.disabled = false;
    }
}

function renderTable(data) {
    const tbody = document.getElementById('resultsBody');
    tbody.innerHTML = '';

    data.forEach(r => {
        const avg = r.durationMs >= 0
            ? (r.durationMs / r.iterations).toFixed(3)
            : '—';

        const dbClass = r.database === 'Redis' ? 'db-redis' : 'db-mongo';
        const statusClass = r.status === 'SUCCESS' ? 'status-ok' : 'status-err';
        const durText = r.durationMs >= 0 ? r.durationMs + ' ms' : '—';

        tbody.innerHTML += `
      <tr>
        <td class="${dbClass}">${r.database}</td>
        <td><span class="op-badge op-${r.operation}">${r.operation}</span></td>
        <td>${r.iterations}</td>
        <td><strong>${durText}</strong></td>
        <td>${avg} ms</td>
        <td class="${statusClass}">${r.status}</td>
      </tr>`;
    });
}

function renderCharts(data) {
    const ops = ['CREATE', 'READ', 'UPDATE', 'DELETE'];
    const redisData = ops.map(op =>
        data.find(r => r.database === 'Redis' && r.operation === op)?.durationMs ?? 0);
    const mongoData = ops.map(op =>
        data.find(r => r.database === 'MongoDB' && r.operation === op)?.durationMs ?? 0);

    const iterations = data[0]?.iterations ?? 1;
    const redisAvg = redisData.map(v => +(v / iterations).toFixed(3));
    const mongoAvg = mongoData.map(v => +(v / iterations).toFixed(3));

    const chartDefaults = {
        labels: ops,
        options: {
            responsive: true,
            plugins: { legend: { labels: { color: '#e2e8f0' } } },
            scales: {
                x: { ticks: { color: '#94a3b8' }, grid: { color: '#2d3148' } },
                y: { ticks: { color: '#94a3b8' }, grid: { color: '#2d3148' } }
            }
        }
    };

    // Détruire les anciens graphiques s'ils existent
    if (barChartInstance) barChartInstance.destroy();
    if (avgChartInstance) avgChartInstance.destroy();

    barChartInstance = new Chart(document.getElementById('barChart'), {
        type: 'bar',
        data: {
            labels: chartDefaults.labels,
            datasets: [
                { label: 'Redis (ms)', data: redisData, backgroundColor: 'rgba(248,113,113,0.7)' },
                { label: 'MongoDB (ms)', data: mongoData, backgroundColor: 'rgba(74,222,128,0.7)' }
            ]
        },
        options: chartDefaults.options
    });

    avgChartInstance = new Chart(document.getElementById('avgChart'), {
        type: 'bar',
        data: {
            labels: chartDefaults.labels,
            datasets: [
                { label: 'Redis moy. (ms)', data: redisAvg, backgroundColor: 'rgba(248,113,113,0.5)' },
                { label: 'MongoDB moy. (ms)', data: mongoAvg, backgroundColor: 'rgba(74,222,128,0.5)' }
            ]
        },
        options: chartDefaults.options
    });
}

function renderVerdict(data) {
    const ops = ['CREATE', 'READ', 'UPDATE', 'DELETE'];
    let redisWins = 0, mongoWins = 0;
    let lines = '';

    ops.forEach(op => {
        const r = data.find(x => x.database === 'Redis' && x.operation === op);
        const m = data.find(x => x.database === 'MongoDB' && x.operation === op);
        if (!r || !m || r.durationMs < 0 || m.durationMs < 0) return;

        const winner = r.durationMs <= m.durationMs ? 'Redis' : 'MongoDB';
        const diff = Math.abs(r.durationMs - m.durationMs);
        if (winner === 'Redis') redisWins++; else mongoWins++;
        lines += `<p>➤ <strong>${op}</strong> : 
      <span class="winner">${winner}</span> plus rapide de ${diff} ms 
      (Redis: ${r.durationMs}ms | MongoDB: ${m.durationMs}ms)</p>`;
    });

    const overall = redisWins >= mongoWins ? 'Redis' : 'MongoDB';
    document.getElementById('verdict').innerHTML = `
    <h3>🏆 Verdict global — <span class="winner">${overall}</span> remporte ${Math.max(redisWins, mongoWins)}/4 opérations</h3>
    ${lines}`;
}