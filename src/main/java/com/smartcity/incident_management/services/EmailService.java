package com.smartcity.incident_management.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    /**
     * Envoi d'un code de vérification
     */
    public void sendVerificationCode(String toEmail, String verificationCode) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Code de vérification - Réinitialisation de mot de passe");
        message.setText("Bonjour,\n\n"
                + "Vous avez demandé à réinitialiser votre mot de passe.\n"
                + "Votre code de vérification est : " + verificationCode + "\n\n"
                + "Ce code expirera dans 15 minutes.\n\n"
                + "Cordialement,\nL'équipe Ville Intelligente");
        
        mailSender.send(message);
        log.info("Code de vérification envoyé à {}", toEmail);
    }
    
    /**
     * Notification pour un nouvel administrateur municipal
     */
    public void sendAdminWelcomeEmail(String toEmail, String nomComplet, 
                                      String motDePasseTemporaire, 
                                      String municipalite, String superAdminContact) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Bienvenue - Compte Administrateur Municipal");
        message.setText("Bonjour " + nomComplet + ",\n\n"
                + "Votre compte Administrateur Municipal a été créé avec succès.\n\n"
                + "**Détails de votre compte :**\n"
                + "- Municipalité d'affectation : " + municipalite + "\n"
                + "- Email de connexion : " + toEmail + "\n"
                + "- Mot de passe temporaire : " + motDePasseTemporaire + "\n\n"
                + "**Instructions importantes :**\n"
                + "1. Connectez-vous à la plateforme avec ces identifiants\n"
                + "2. Changez votre mot de passe dès votre première connexion\n"
                + "3. Complétez votre profil si nécessaire\n\n"
                + "**Sécurité :**\n"
                + "- Ne partagez jamais votre mot de passe\n"
                + "- Utilisez un mot de passe fort\n"
                + "- Contactez " + superAdminContact + " en cas de problème\n\n"
                + "Cordialement,\n"
                + "L'équipe de gestion des incidents municipaux\n"
                + "Ville Intelligente");
        
        mailSender.send(message);
        log.info("Email de bienvenue envoyé au nouvel admin : {}", toEmail);
    }
    
    /**
     * Notification pour un nouvel agent municipal
     */
    public void sendAgentWelcomeEmail(String toEmail, String nomComplet, 
                                      String motDePasseTemporaire, 
                                      String departement, String municipalite, 
                                      String adminContact) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Bienvenue - Compte Agent Municipal");
        message.setText("Bonjour " + nomComplet + ",\n\n"
                + "Votre compte Agent Municipal a été créé avec succès.\n\n"
                + "**Détails de votre compte :**\n"
                + "- Municipalité : " + municipalite + "\n"
                + "- Département : " + departement + "\n"
                + "- Email de connexion : " + toEmail + "\n"
                + "- Mot de passe temporaire : " + motDePasseTemporaire + "\n\n"
                + "**Instructions importantes :**\n"
                + "1. Connectez-vous à la plateforme avec ces identifiants\n"
                + "2. Changez votre mot de passe dès votre première connexion\n"
                + "3. Consultez les incidents qui vous sont assignés\n\n"
                + "**Votre rôle :**\n"
                + "- Traitez les incidents signalés par les citoyens\n"
                + "- Mettez à jour le statut des incidents\n"
                + "- Gérez les communications avec les citoyens\n\n"
                + "**Sécurité :**\n"
                + "- Ne partagez jamais votre mot de passe\n"
                + "- Utilisez un mot de passe fort\n"
                + "- Contactez " + adminContact + " en cas de problème\n\n"
                + "Cordialement,\n"
                + "L'équipe de gestion des incidents municipaux\n"
                + "Ville Intelligente");
        
        mailSender.send(message);
        log.info("Email de bienvenue envoyé au nouvel agent : {}", toEmail);
    }
    
    /**
     * Notification de réaffectation d'agent (changement de département)
     */
    public void sendAgentReassignmentEmail(String toEmail, String nomComplet, 
                                           String ancienDepartement, 
                                           String nouveauDepartement, 
                                           String municipalite) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Modification de votre affectation départementale");
        message.setText("Bonjour " + nomComplet + ",\n\n"
                + "Votre affectation en tant qu'Agent Municipal a été modifiée.\n\n"
                + "**Changement effectué :**\n"
                + "- Municipalité : " + municipalite + "\n"
                + "- Ancien département : " + ancienDepartement + "\n"
                + "- Nouveau département : " + nouveauDepartement + "\n\n"
                + "Cette modification est effective immédiatement.\n"
                + "Vos autres informations de compte restent inchangées.\n\n"
                + "Vous recevrez désormais les incidents du nouveau département.\n\n"
                + "Si vous avez des questions concernant ce changement, "
                + "veuillez contacter votre administrateur municipal.\n\n"
                + "Cordialement,\n"
                + "L'équipe de gestion des incidents municipaux");
        
        mailSender.send(message);
        log.info("Email de réaffectation d'agent envoyé à {}", toEmail);
    }
    
    /**
     * Notification de réaffectation d'admin (changement de municipalité)
     */
    public void sendAdminReassignmentEmail(String toEmail, String nomComplet, 
                                           String ancienneMunicipalite, 
                                           String nouvelleMunicipalite) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Modification de votre affectation municipale");
        message.setText("Bonjour " + nomComplet + ",\n\n"
                + "Votre affectation en tant qu'Administrateur Municipal a été modifiée.\n\n"
                + "**Changement effectué :**\n"
                + "- Ancienne municipalité : " + ancienneMunicipalite + "\n"
                + "- Nouvelle municipalité : " + nouvelleMunicipalite + "\n\n"
                + "Cette modification est effective immédiatement.\n"
                + "Vos autres informations de compte restent inchangées.\n\n"
                + "Si vous avez des questions concernant ce changement, "
                + "veuillez contacter l'administrateur système.\n\n"
                + "Cordialement,\n"
                + "L'équipe de gestion des incidents municipaux");
        
        mailSender.send(message);
        log.info("Email de réaffectation d'admin envoyé à {}", toEmail);
    }
    
    /**
     * Notification de suppression de compte d'agent
     */
    public void sendAgentDeletionEmail(String toEmail, String nomComplet, String raison) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Suppression de votre compte Agent Municipal");
        message.setText("Bonjour " + nomComplet + ",\n\n"
                + "Votre compte Agent Municipal a été supprimé.\n\n"
                + "**Raison :** " + raison + "\n\n"
                + "À compter de maintenant, vous ne pouvez plus accéder à la plateforme.\n"
                + "Tous les incidents qui vous étaient assignés ont été réaffectés.\n\n"
                + "Si vous pensez qu'il s'agit d'une erreur ou si vous avez des questions, "
                + "veuillez contacter votre administrateur municipal.\n\n"
                + "Cordialement,\n"
                + "L'équipe de gestion des incidents municipaux");
        
        mailSender.send(message);
        log.info("Email de suppression d'agent envoyé à {}", toEmail);
    }
    
    /**
     * Notification de suppression de compte d'admin
     */
    public void sendAdminDeletionEmail(String toEmail, String nomComplet, String raison) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Suppression de votre compte Administrateur Municipal");
        message.setText("Bonjour " + nomComplet + ",\n\n"
                + "Votre compte Administrateur Municipal a été supprimé.\n\n"
                + "**Raison :** " + raison + "\n\n"
                + "À compter de maintenant, vous ne pouvez plus accéder à la plateforme.\n\n"
                + "Si vous pensez qu'il s'agit d'une erreur ou si vous avez des questions, "
                + "veuillez contacter l'administrateur système.\n\n"
                + "Cordialement,\n"
                + "L'équipe de gestion des incidents municipaux");
        
        mailSender.send(message);
        log.info("Email de suppression d'admin envoyé à {}", toEmail);
    }
    
    /**
     * Notification de réinitialisation de mot de passe
     */
    public void sendPasswordResetEmail(String toEmail, String nomComplet, String nouveauMotDePasse) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Réinitialisation de votre mot de passe");
        message.setText("Bonjour " + nomComplet + ",\n\n"
                + "Votre mot de passe a été réinitialisé par l'administrateur.\n\n"
                + "**Nouveau mot de passe :** " + nouveauMotDePasse + "\n\n"
                + "**Instructions :**\n"
                + "1. Connectez-vous avec ce mot de passe\n"
                + "2. Changez-le immédiatement depuis votre profil\n"
                + "3. Utilisez un mot de passe fort et unique\n\n"
                + "**Sécurité :**\n"
                + "- Ne partagez jamais votre mot de passe\n"
                + "- Changez régulièrement votre mot de passe\n"
                + "- Signalez toute activité suspecte\n\n"
                + "Cordialement,\n"
                + "L'équipe de gestion des incidents municipaux");
        
        mailSender.send(message);
        log.info("Email de réinitialisation de mot de passe envoyé à {}", toEmail);
    }
    
    /**
     * Notification d'incident assigné à un agent
     */
    public void sendIncidentAssignedEmail(String toEmail, String nomComplet, 
                                         String incidentId, String incidentTitre,
                                         String localisation, String priorite) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Nouvel incident assigné - " + incidentTitre);
        message.setText("Bonjour " + nomComplet + ",\n\n"
                + "Un nouvel incident vous a été assigné.\n\n"
                + "**Détails de l'incident :**\n"
                + "- ID : " + incidentId + "\n"
                + "- Titre : " + incidentTitre + "\n"
                + "- Localisation : " + localisation + "\n"
                + "- Priorité : " + priorite + "\n\n"
                + "**Actions requises :**\n"
                + "1. Consultez les détails de l'incident\n"
                + "2. Traitez l'incident dans les délais\n"
                + "3. Mettez à jour le statut régulièrement\n\n"
                + "Connectez-vous à la plateforme pour plus de détails.\n\n"
                + "Cordialement,\n"
                + "L'équipe de gestion des incidents municipaux");
        
        mailSender.send(message);
        log.info("Email d'incident assigné envoyé à {}", toEmail);
    }
    
    /**
     * Alias pour compatibilité - Réaffectation d'admin
     */
    public void sendReassignmentEmail(String toEmail, String nomComplet, 
                                      String ancienneMunicipalite, 
                                      String nouvelleMunicipalite) {
        sendAdminReassignmentEmail(toEmail, nomComplet, ancienneMunicipalite, nouvelleMunicipalite);
    }
    
    /**
     * Alias pour compatibilité - Suppression de compte
     */
    public void sendAccountDeletionEmail(String toEmail, String nomComplet, String raison) {
        sendAdminDeletionEmail(toEmail, nomComplet, raison);
    }
}