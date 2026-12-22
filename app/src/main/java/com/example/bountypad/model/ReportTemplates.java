package com.example.bountypad.model;

/**
 * Modeles de rapport pre-remplis selon le type de vulnerabilite.
 * Ce sont des squelettes de redaction (structure d'un bon rapport), sans charge utile.
 */
public class ReportTemplates {

    public static String steps(String vulnType) {
        String t = vulnType == null ? "" : vulnType;
        switch (t) {
            case "XSS":
                return "1. Ouvrir la page concernée : <URL>\n2. Renseigner le paramètre vulnérable : <nom du paramètre> avec la valeur de test\n3. Observer que la valeur est restituée sans encodage et interprétée par le navigateur\n4. Joindre la capture d'écran ou la vidéo de preuve";
            case "IDOR":
                return "1. Se connecter avec le compte A et noter l'identifiant de sa ressource : <id A>\n2. Intercepter la requête : <méthode et URL>\n3. Remplacer l'identifiant par celui du compte B : <id B>\n4. Observer que la réponse contient les données du compte B";
            case "Injection SQL":
                return "1. Ouvrir le point d'entrée concerné : <URL>\n2. Envoyer une valeur de test dans le paramètre : <nom du paramètre>\n3. Observer l'erreur ou la différence de comportement de la réponse\n4. Décrire la donnée atteignable (sans extraire de données réelles)";
            case "SSRF":
                return "1. Repérer la fonctionnalité qui récupère une URL : <fonctionnalité>\n2. Fournir une adresse que vous contrôlez : <URL de test>\n3. Observer la requête reçue côté serveur (adresse source, en-têtes)\n4. Indiquer les ressources internes potentiellement atteignables";
            case "CSRF":
                return "1. Se connecter à l'application avec un compte de test\n2. Identifier l'action sensible sans jeton anti-CSRF : <action>\n3. Construire une page de test qui déclenche cette action depuis un autre site\n4. Observer que l'action est exécutée avec la session de la victime";
            case "Contournement d'authentification":
                return "1. Accéder à la ressource protégée : <URL>\n2. Décrire la manipulation qui contourne le contrôle : <détail>\n3. Observer l'accès obtenu sans identifiants valides\n4. Préciser les comptes ou données concernés";
            case "Divulgation d'informations":
                return "1. Accéder à la ressource : <URL>\n2. Observer l'information exposée : <nature de l'information>\n3. Expliquer pourquoi elle ne devrait pas être publique\n4. Joindre une capture d'écran en masquant les données sensibles";
            case "Mauvaise configuration":
                return "1. Identifier le service ou le réglage concerné : <service>\n2. Décrire la configuration observée : <détail>\n3. Montrer comment elle expose l'actif\n4. Proposer la configuration recommandée";
            case "RCE":
                return "1. Identifier le composant vulnérable : <composant et version>\n2. Décrire la requête ou l'entrée qui mène à l'exécution de code\n3. Montrer une preuve minimale et inoffensive (par exemple un identifiant d'utilisateur système)\n4. S'arrêter là : ne pas accéder aux données ni aux autres systèmes";
            default:
                return "1. Décrire le point de départ : <URL ou fonctionnalité>\n2. Décrire l'action réalisée\n3. Décrire le résultat observé\n4. Joindre une preuve";
        }
    }

    public static String impact(String vulnType) {
        String t = vulnType == null ? "" : vulnType;
        switch (t) {
            case "XSS":
                return "Un attaquant peut exécuter du script dans le navigateur d'un utilisateur et agir en son nom (vol de session, actions non voulues).";
            case "IDOR":
                return "Un utilisateur authentifié peut lire ou modifier les données d'autres utilisateurs en changeant un identifiant.";
            case "Injection SQL":
                return "Un attaquant peut lire ou modifier des données de la base et, selon les droits, contourner l'authentification.";
            case "SSRF":
                return "Un attaquant peut faire émettre des requêtes par le serveur vers des services internes non exposés.";
            case "CSRF":
                return "Un attaquant peut faire exécuter une action sensible à un utilisateur connecté qui visite une page piégée.";
            case "Contournement d'authentification":
                return "Un attaquant peut accéder à des ressources ou comptes protégés sans identifiants valides.";
            case "Divulgation d'informations":
                return "Des informations internes ou personnelles sont accessibles à des personnes non autorisées.";
            case "Mauvaise configuration":
                return "La configuration affaiblit la sécurité et augmente la surface d'attaque de l'actif concerné.";
            case "RCE":
                return "Un attaquant peut exécuter du code sur le serveur, ce qui peut conduire à la compromission complète du système.";
            default:
                return "Décrire ce qu'un attaquant peut faire concrètement et quelles données ou fonctions sont touchées.";
        }
    }
}
