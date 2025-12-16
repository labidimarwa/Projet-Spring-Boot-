// flash-messages.js - Fonctions communes pour les messages flash

/**
 * Affiche les messages flash avec SweetAlert2
 */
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

/**
 * Fonction utilitaire pour afficher un toast
 * @param {string} type - 'success', 'error', 'warning', 'info'
 * @param {string} message - Le message à afficher
 * @param {number} duration - Durée en millisecondes
 */
function showToast(type, message, duration = 3000) {
    const Toast = Swal.mixin({
        toast: true,
        position: 'top-end',
        showConfirmButton: false,
        timer: duration,
        timerProgressBar: true,
        didOpen: (toast) => {
            toast.addEventListener('mouseenter', Swal.stopTimer);
            toast.addEventListener('mouseleave', Swal.resumeTimer);
        }
    });

    Toast.fire({
        icon: type,
        title: message
    });
}

/**
 * Fonction utilitaire pour confirmer une action
 * @param {string} title - Titre de la confirmation
 * @param {string} text - Texte de la confirmation
 * @param {string} confirmText - Texte du bouton de confirmation
 * @param {string} cancelText - Texte du bouton d'annulation
 * @returns {Promise} - Promise résolue si confirmé, rejetée si annulé
 */
function confirmAction(title, text, confirmText = 'Confirmer', cancelText = 'Annuler') {
    return Swal.fire({
        title: title,
        text: text,
        icon: 'question',
        showCancelButton: true,
        confirmButtonText: confirmText,
        cancelButtonText: cancelText,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33'
    });
}

/**
 * Fonction pour gérer les erreurs Ajax
 * @param {Error} error - L'erreur à afficher
 * @param {string} defaultMessage - Message par défaut si l'erreur n'en a pas
 */
function handleAjaxError(error, defaultMessage = 'Une erreur est survenue') {
    console.error('Ajax error:', error);
    
    let message = defaultMessage;
    if (error.response && error.response.data && error.response.data.message) {
        message = error.response.data.message;
    } else if (error.message) {
        message = error.message;
    }
    
    showToast('error', message);
}

/**
 * Fonction pour formater une date
 * @param {string|Date} date - La date à formater
 * @param {string} format - Format de date ('fr-FR' par défaut)
 * @returns {string} - Date formatée
 */
function formatDate(date, format = 'fr-FR') {
    const d = new Date(date);
    return d.toLocaleDateString(format, {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

/**
 * Fonction pour valider un email
 * @param {string} email - L'email à valider
 * @returns {boolean} - true si valide
 */
function isValidEmail(email) {
    const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return re.test(email);
}

/**
 * Fonction pour valider un téléphone
 * @param {string} phone - Le téléphone à valider
 * @returns {boolean} - true si valide
 */
function isValidPhone(phone) {
    const re = /^[\+]?[0-9\s\-\(\)]{8,15}$/;
    return re.test(phone);
}

/**
 * Fonction pour formater un numéro de téléphone
 * @param {string} phone - Le téléphone à formater
 * @returns {string} - Téléphone formaté
 */
function formatPhone(phone) {
    return phone.replace(/(\d{2})(\d{2})(\d{2})(\d{2})(\d{2})/, '$1 $2 $3 $4 $5');
}

/**
 * Fonction pour copier du texte dans le presse-papier
 * @param {string} text - Le texte à copier
 * @returns {Promise} - Promise résolue si copié
 */
function copyToClipboard(text) {
    return navigator.clipboard.writeText(text)
        .then(() => {
            showToast('success', 'Copié dans le presse-papier');
        })
        .catch(err => {
            console.error('Erreur de copie:', err);
            showToast('error', 'Erreur lors de la copie');
        });
}

/**
 * Fonction pour déconnecter l'utilisateur
 */
function logoutUser() {
    confirmAction('Déconnexion', 'Êtes-vous sûr de vouloir vous déconnecter ?', 'Déconnexion', 'Annuler')
        .then((result) => {
            if (result.isConfirmed) {
                // Soumettre le formulaire de déconnexion
                const logoutForm = document.getElementById('logout-form');
                if (logoutForm) {
                    logoutForm.submit();
                } else {
                    window.location.href = '/logout';
                }
            }
        });
}

/**
 * Initialisation avec plusieurs tentatives
 */
document.addEventListener('DOMContentLoaded', function() {
    // Première tentative après un court délai
    setTimeout(showFlashMessages, 100);
    
    // Deuxième tentative après chargement complet
    window.addEventListener('load', function() {
        setTimeout(showFlashMessages, 200);
    });
    
    // Troisième tentative (fallback)
    setTimeout(showFlashMessages, 500);
    
    // Exposer les fonctions utiles globalement
    window.FlashMessages = {
        show: showFlashMessages,
        toast: showToast,
        confirm: confirmAction,
        handleAjaxError: handleAjaxError,
        formatDate: formatDate,
        isValidEmail: isValidEmail,
        isValidPhone: isValidPhone,
        formatPhone: formatPhone,
        copyToClipboard: copyToClipboard,
        logout: logoutUser
    };
});