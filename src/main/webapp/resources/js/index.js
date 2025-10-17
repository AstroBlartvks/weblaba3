function updateClock() {
    var now = new Date();
    var options = {
        weekday: 'long',
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    };
    document.getElementById('currentTime').innerHTML = now.toLocaleDateString('ru-RU', options);
}

window.onload = function() {
    updateClock();
    setInterval(updateClock, 7000);
};