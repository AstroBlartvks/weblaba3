function updateRDisplay(value) {
    const display = document.getElementById('rDisplay');
    if (display) {
        display.textContent = value;
    }
}

function drawArea(r) {
    const canvas = document.getElementById('areaCanvas');
    if (!canvas || r > 4 || r < 1) return;

    if (r === undefined || r === null || isNaN(r)) {
        r = 1.0;
    }

    r = parseFloat(r);

    const ctx = canvas.getContext('2d');
    const width = canvas.width;
    const height = canvas.height;
    const centerX = width / 2;
    const centerY = height / 2;
    const scale = 40;

    ctx.clearRect(0, 0, width, height);

    const rScaled = r * scale;

    ctx.fillStyle = 'rgba(102, 126, 234, 0.3)';
    ctx.strokeStyle = '#667eea';
    ctx.lineWidth = 2;

    ctx.beginPath();
    ctx.arc(centerX, centerY, rScaled, Math.PI, 3*Math.PI/2);
    ctx.lineTo(centerX, centerY);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    ctx.fillRect(centerX, centerY, rScaled, rScaled);
    ctx.strokeRect(centerX, centerY, rScaled, rScaled);

    ctx.beginPath();
    ctx.moveTo(centerX, centerY);
    ctx.lineTo(centerX - rScaled, centerY);
    ctx.lineTo(centerX, centerY + rScaled / 2);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    ctx.strokeStyle = '#000';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(0, centerY);
    ctx.lineTo(width, centerY);
    ctx.moveTo(centerX, 0);
    ctx.lineTo(centerX, height);
    ctx.stroke();

    ctx.fillStyle = '#000';
    ctx.beginPath();
    ctx.moveTo(width - 10, centerY - 5);
    ctx.lineTo(width, centerY);
    ctx.lineTo(width - 10, centerY + 5);
    ctx.fill();

    ctx.beginPath();
    ctx.moveTo(centerX - 5, 10);
    ctx.lineTo(centerX, 0);
    ctx.lineTo(centerX + 5, 10);
    ctx.fill();

    ctx.fillStyle = '#000';
    ctx.font = '14px Arial';
    ctx.fillText('X', width - 20, centerY - 10);
    ctx.fillText('Y', centerX + 10, 20);

    ctx.strokeStyle = '#666';
    ctx.lineWidth = 1;
    ctx.font = '12px Arial';
    for (let i = -4; i <= 4; i++) {
        if (i === 0) continue;

        const x = centerX + i * scale;
        ctx.beginPath();
        ctx.moveTo(x, centerY - 5);
        ctx.lineTo(x, centerY + 5);
        ctx.stroke();
        ctx.fillText(i.toString(), x - 5, centerY + 20);

        const y = centerY - i * scale;
        ctx.beginPath();
        ctx.moveTo(centerX - 5, y);
        ctx.lineTo(centerX + 5, y);
        ctx.stroke();
        ctx.fillText(i.toString(), centerX + 10, y + 5);
    }

    drawPointsFromTable(ctx, centerX, centerY, scale);
}

function drawPointsFromTable(ctx, centerX, centerY, scale) {
    const table = document.querySelector('[id$="resultsTable"]');
    if (!table) return;

    const rows = table.querySelectorAll('tbody tr');
    const rowsArray = Array.from(rows).reverse();

    rowsArray.forEach(row => {
        const cells = row.querySelectorAll('td');
        if (cells.length >= 4) {
            const x = parseFloat(cells[0].textContent.trim());
            const y = parseFloat(cells[1].textContent.trim());
            const hit = cells[3].textContent.trim().includes('Попадание');

            const canvasX = centerX + x * scale;
            const canvasY = centerY - y * scale;

            ctx.beginPath();
            ctx.arc(canvasX, canvasY, 4, 0, 2 * Math.PI);
            ctx.fillStyle = hit ? 'green' : 'red';
            ctx.fill();
            ctx.strokeStyle = hit ? 'darkgreen' : 'darkred';
            ctx.lineWidth = 1;
            ctx.stroke();
        }
    });
}

function handleCanvasClick(event) {
    const canvas = document.getElementById('areaCanvas');
    const rect = canvas.getBoundingClientRect();

    const clickX = event.clientX - rect.left;
    const clickY = event.clientY - rect.top;

    const centerX = canvas.width / 2;
    const centerY = canvas.height / 2;
    const scale = 40;

    const x = (clickX - centerX) / scale;
    const y = (centerY - clickY) / scale;

    const canvasXField = document.getElementById('pointForm:canvasX');
    const canvasYField = document.getElementById('pointForm:canvasY');

    if (!canvasXField || !canvasYField) {
        console.error('Скрытые поля не найдены!');
        return;
    }

    canvasXField.value = x.toFixed(3);
    canvasYField.value = y.toFixed(3);

    if (typeof submitCanvasClick !== 'function') {
        console.error('Функция submitCanvasClick не найдена!');
        return;
    }

    submitCanvasClick();
}