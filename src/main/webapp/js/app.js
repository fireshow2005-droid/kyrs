document.querySelectorAll('.cancel-form').forEach(function (form) {
    form.addEventListener('submit', function (event) {
        if (!window.confirm('Отменить запись?')) {
            event.preventDefault();
        }
    });
});
