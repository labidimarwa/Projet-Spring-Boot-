function showFlashMessages() {
    const getMessage = (id) => {
        const el = document.getElementById(id);
        return el && el.textContent.trim() !== '' ? el.textContent.trim() : null;
    };

    const success = getMessage('flash-success');
    const error = getMessage('flash-error');
    const warning = getMessage('flash-warning');
    const info = getMessage('flash-info');

    // Nettoyer les messages après lecture
    ['flash-success', 'flash-error', 'flash-warning', 'flash-info'].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.textContent = '';
    });

    if (success) {
        Swal.fire({
            icon: 'success',
            title: 'Succès',
            text: success,
            confirmButtonColor: '#3085d6',
            timer: 3000,
            timerProgressBar: true
        });
        return;
    }

    if (error) {
        Swal.fire({
            icon: 'error',
            title: 'Erreur',
            text: error,
            confirmButtonColor: '#d33'
        });
        return;
    }

    if (warning) {
        Swal.fire({
            icon: 'warning',
            title: 'Attention',
            text: warning
        });
        return;
    }

    if (info) {
        Swal.fire({
            icon: 'info',
            title: 'Information',
            text: info
        });
    }
}

// Version améliorée avec plusieurs tentatives
document.addEventListener('DOMContentLoaded', function() {
    // Première tentative après un court délai
    setTimeout(showFlashMessages, 100);
    
    // Deuxième tentative après chargement complet
    window.addEventListener('load', function() {
        setTimeout(showFlashMessages, 200);
    });
    
    // Troisième tentative (fallback)
    setTimeout(showFlashMessages, 500);
});