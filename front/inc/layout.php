<?php
/**
 * Gabarit commun à toutes les pages (en-tête, menu, pied de page), d'après la maquette Figma.
 * Utilisation dans une page :
 *     entete('Catalogue des équipements', 'catalogue');
 *     ... contenu ...
 *     pied();
 */

declare(strict_types=1);

/** Petites icônes dessinées en SVG (du dessin, pas du JavaScript). */
function icone(string $nom): string
{
    // Chaque icône est une liste de traits à dessiner
    $traces = [
        'tableau'    => '<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>',
        'boite'      => '<path d="M21 8 12 3 3 8v8l9 5 9-5z"/><path d="m3 8 9 5 9-5M12 13v8"/>',
        'calendrier' => '<rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/>',
        'horloge'    => '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
        'lieu'       => '<path d="M12 21s-7-6.1-7-11a7 7 0 0 1 14 0c0 4.9-7 11-7 11z"/><circle cx="12" cy="10" r="2.5"/>',
        'personnes'  => '<circle cx="9" cy="8" r="3.5"/><path d="M2.5 20a6.5 6.5 0 0 1 13 0M16 4.5a3.5 3.5 0 0 1 0 7M18 14a6 6 0 0 1 3.5 6"/>',
        'plus'       => '<path d="M12 5v14M5 12h14"/>',
        'fleche'     => '<path d="M5 12h14M13 6l6 6-6 6"/>',
        'sortie'     => '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/>',
        'cle'        => '<circle cx="8" cy="15" r="4"/><path d="m11 12 9-9M17 6l3 3"/>',
        'liste'      => '<path d="M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01"/>',
        'feuille'    => '<path d="M11 20A7 7 0 0 1 4 13c0-6 7-10 16-10 0 9-4 16-10 16"/><path d="M4 21c3-5 6-8 10-10"/>',
    ];
    return '<svg class="icone" viewBox="0 0 24 24" aria-hidden="true">' . ($traces[$nom] ?? '') . '</svg>';
}

/** Dessin du terrain (comme sur les cartes de la maquette), en SVG. */
function illustrationTerrain(): string
{
    return '<svg class="terrain" viewBox="0 0 200 110" aria-hidden="true">'
        . '<rect x="10" y="8" width="180" height="94" rx="3"/>'
        . '<path d="M100 8v94"/><circle cx="100" cy="55" r="20"/>'
        . '<rect x="10" y="35" width="22" height="40"/><rect x="168" y="35" width="22" height="40"/>'
        . '</svg>';
}

// Le haut de page : barre avec le nom, la date et le bouton Déconnexion, puis le menu
function entete(string $titre, string $onglet): void
{
    $u = utilisateur();
    $role = role();

    // Onglets du menu selon le rôle
    if ($role === 'ADMIN') {
        $onglets = [
            'accueil'      => ['/index.php', 'Tableau de bord', 'tableau'],
            'catalogue'    => ['/catalogue.php', 'Catalogue des équipements', 'boite'],
            'equipements'  => ['/admin-equipements.php', 'Gérer les équipements', 'cle'],
            'reservations' => ['/admin-reservations.php', 'Toutes les réservations', 'liste'],
            'comptes'      => ['/admin-comptes.php', 'Comptes clubs', 'personnes'],
        ];
    } elseif ($role === 'CLUB') {
        $onglets = [
            'accueil'   => ['/index.php', 'Tableau de bord', 'tableau'],
            'catalogue' => ['/catalogue.php', 'Catalogue des équipements', 'boite'],
            'mes'       => ['/mes-reservations.php', 'Mes réservations', 'calendrier'],
            'planning'  => ['/planning.php', 'Planning', 'horloge'],
        ];
    } else {
        $onglets = [
            'catalogue' => ['/catalogue.php', 'Catalogue des équipements', 'boite'],
            'connexion' => ['/connexion.php', 'Se connecter', 'cle'],
        ];
    }
    $aujourdhui = new DateTimeImmutable();
    ?>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><?= e($titre) ?> — RéuniSport</title>
    <link rel="stylesheet" href="/assets/style.css">
</head>
<body>
<header class="barre">
    <div class="fil">
        <a href="/index.php" class="marque">RéuniSport</a>
        <span class="sep">/</span>
        <span><?= e($titre) ?></span>
    </div>
    <div class="barre-droite">
        <span class="date"><?= icone('calendrier') ?><?= e($aujourdhui->format('j') . ' ' . MOIS[(int) $aujourdhui->format('n') - 1] . ' ' . $aujourdhui->format('Y')) ?></span>
        <?php if ($u !== null): ?>
            <span class="qui"><?= e(nomAffiche()) ?></span>
            <form method="post" action="/deconnexion.php" class="en-ligne">
                <?= champCsrf() ?>
                <button type="submit" class="bouton-lien"><?= icone('sortie') ?>Déconnexion</button>
            </form>
        <?php endif; ?>
    </div>
</header>
<nav class="onglets" aria-label="Menu principal">
    <?php foreach ($onglets as $cle => [$lien, $libelle, $ico]): ?>
        <a href="<?= e($lien) ?>" class="onglet<?= $cle === $onglet ? ' actif' : '' ?>"<?= $cle === $onglet ? ' aria-current="page"' : '' ?>><?= icone($ico) ?><?= e($libelle) ?></a>
    <?php endforeach; ?>
</nav>
<main class="contenu">
    <?php $f = lireFlash(); if ($f !== null): ?>
        <p class="alerte alerte-<?= e($f['type']) ?>" role="status"><?= e($f['message']) ?></p>
    <?php endif; ?>
<?php
}

/** Titre de page avec le petit sur-titre "LE SPORT NOUS RASSEMBLE" et le bouton de la maquette. */
function titrePage(string $titre, string $sousTitre, bool $boutonReserver = true): void
{
    ?>
    <div class="titre-page">
        <div>
            <p class="surtitre">Le sport nous rassemble</p>
            <h1><?= e($titre) ?></h1>
            <p class="doux"><?= e($sousTitre) ?></p>
        </div>
        <?php if ($boutonReserver && role() === 'CLUB'): ?>
            <a href="/reserver.php" class="bouton"><?= icone('plus') ?>Nouvelle réservation</a>
        <?php endif; ?>
    </div>
<?php
}

// Le bas de page, à appeler à la fin de chaque page
function pied(): void
{
    ?>
</main>
<footer class="pied">
    <span>© 2026 RéuniSport · Le sport en commun.</span>
    <span class="point">Une ligue, des clubs, un même élan.</span>
</footer>
</body>
</html>
<?php
}
