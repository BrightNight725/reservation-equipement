<?php
/** Tableau de bord (page d'accueil d'après la maquette). Un visiteur est envoyé au catalogue. */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

// Le tableau de bord est réservé aux personnes connectées
if (!estConnecte()) {
    rediriger('/catalogue.php');
}

$equipements = api('GET', '/api/equipements')['donnees'];
$nbEquipements = isset($equipements['erreur']) ? '–' : count($equipements);

// Chiffres clés selon le rôle
if (role() === 'CLUB') {
    $rep = api('GET', '/api/reservations/mes');
    $mes = $rep['statut'] === 200 ? $rep['donnees'] : [];
    $maintenant = date('Y-m-d H:i:s');
    // On parcourt les réservations du club pour compter : à venir, terminées, minutes réservées
    $aVenir = 0;
    $terminees = 0;
    $minutes = 0;
    foreach ($mes as $r) {
        if ($r['date'] . ' ' . $r['heureDebut'] > $maintenant) {
            $aVenir++;
        } else {
            $terminees++;
        }
        $minutes += (strtotime($r['heureFin']) - strtotime($r['heureDebut'])) / 60;
    }
    $chiffres = [
        ['calendrier', $aVenir, 'Réservations à venir', 'Vos prochains rendez-vous'],
        ['boite', $nbEquipements, 'Équipements disponibles', 'À découvrir dans le catalogue'],
        ['horloge', round($minutes / 60, 1) . ' h', 'Heures de sport réservées', 'Sur l’ensemble de vos réservations'],
        ['feuille', $terminees, 'Réservations terminées', 'De beaux moments partagés'],
    ];
    $bonjour = 'Bonjour ' . nomAffiche() . ', prêt à jouer ?';
} else {
    // Côté admin : on compte à partir de toutes les réservations
    $toutes = api('GET', '/api/reservations');
    $liste = $toutes['statut'] === 200 ? $toutes['donnees'] : [];
    $aujourdhui = date('Y-m-d');
    $duJour = count(array_filter($liste, fn($r) => $r['date'] === $aujourdhui));
    // array_unique enlève les doublons : un club compte une seule fois
    $clubs = count(array_unique(array_column($liste, 'clubId')));
    $chiffres = [
        ['boite', $nbEquipements, 'Équipements actifs', 'Dans le catalogue'],
        ['liste', count($liste), 'Réservations', 'Toutes périodes confondues'],
        ['calendrier', $duJour, 'Réservations du jour', 'Aujourd’hui'],
        ['personnes', $clubs, 'Clubs actifs', 'Avec au moins une réservation'],
    ];
    $bonjour = 'Bonjour, bienvenue dans l’espace ligue';
}

// À partir d'ici : l'affichage de la page
entete('Tableau de bord', 'accueil');
?>
<p class="surtitre">Le sport nous rassemble</p>
<h1><?= e($bonjour) ?></h1>
<p class="doux">Vos équipements, vos créneaux, votre club. Tout commence ici.</p>
<?php if (role() === 'CLUB'): ?>
    <p class="mt-20"><a href="/reserver.php" class="bouton"><?= icone('plus') ?>Nouvelle réservation</a></p>
<?php endif; ?>

<section class="heros">
    <div>
        <span class="badge-heros"><?= icone('feuille') ?>Ensemble, faisons vivre le sport.</span>
        <h2>Le bon équipement.<br>Au bon moment.</h2>
        <p class="doux">Des terrains aux salles, réservez simplement les équipements de votre ligue.</p>
        <a href="/catalogue.php" class="lien-fleche">Explorer le catalogue <?= icone('fleche') ?></a>
    </div>
    <div>
        <?= illustrationTerrain() ?>
        <p class="doux centre">Notre terrain de jeu, La Réunion.</p>
    </div>
</section>

<section class="chiffres" aria-label="Chiffres clés">
    <?php /* Une boucle : le même bloc HTML pour chacun des 4 chiffres */ ?>
    <?php foreach ($chiffres as [$ico, $valeur, $titre, $detail]): ?>
        <div class="chiffre">
            <div class="haut"><span class="pastille"><?= icone($ico) ?></span><span class="valeur"><?= e($valeur) ?></span></div>
            <h3><?= e($titre) ?></h3>
            <p class="doux"><?= e($detail) ?></p>
        </div>
    <?php endforeach; ?>
</section>
<?php pied();
