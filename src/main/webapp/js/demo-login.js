document.querySelectorAll('[data-demo-email]').forEach(function (button) {
    button.addEventListener('click', function () {
        var email = document.getElementById('email');
        var password = document.getElementById('password');
        if (email) {
            email.value = button.getAttribute('data-demo-email');
        }
        if (password) {
            password.value = button.getAttribute('data-demo-password');
        }
        if (email) {
            email.focus();
        }
    });
});
