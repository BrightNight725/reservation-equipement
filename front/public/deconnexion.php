<?php
/**
 * F1 : déconnexion. En POST + jeton CSRF (un simple lien GET pourrait être
 * déclenché par un autre site). On vide la session : le jeton JWT est oublié.
 */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    rediriger('/index.php');
}
verifierCsrf();

$_SESSION = [];
session_regenerate_id(true);
flash('info', 'Vous êtes déconnecté.');
rediriger('/catalogue.php');
