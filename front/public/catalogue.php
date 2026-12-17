<?php
/** F2 : catalogue des équipements actifs, visible par tout le monde (même non connecté). */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

// $_GET = ce qui est écrit dans l'adresse après le "?"  (catalogue.php?q=salle&type=SALLE)
$recherche = champ($_GET, 'q');
$type = champ($_GET, 'type');
if (!array_key_exists($type, TYPES)) {
    $type = ''; // valeur inconnue -> on l'ignore (validation des entrées)
}

// On demande la liste à equipement-service, en passant par la gateway
$reponse = api('GET', '/api/equipements' . ($type !== '' ? '?type=' . urlencode($type) : ''));
$erreur = $reponse['statut'] === 200 ? null : messageErreur($reponse);
$equipements = $erreur === null ? $reponse['donnees'] : [];

// Recherche par nom ou par lieu (sans tenir compte des majuscules)
if ($recherche !== '') {
    $equipements = array_filter($equipements, fn($eq) =>
        mb_stripos($eq['nom'], $recherche) !== false || mb_stripos($eq['lieu'], $recherche) !== false);
}

entete('Catalogue des équipements', 'catalogue');
titrePage('Catalogue des équipements', 'Trouvez le bon équipement pour votre prochaine rencontre.');
?>
<h2>Tous les équipements</h2>
<p class="doux"><?= count($equipements) ?> équipement<?= count($equipements) > 1 ? 's' : '' ?> pour faire bouger votre club.</p>

<form method="get" action="/catalogue.php" class="filtres">
    <input type="search" name="q" value="<?= e($recherche) ?>" placeholder="Rechercher un équipement, un lieu…" maxlength="100" aria-label="Rechercher">
    <select name="type" aria-label="Type d'équipement">
        <option value="">Tous les équipements</option>
        <?php foreach (TYPES as $code => $libelle): ?>
            <option value="<?= e($code) ?>"<?= $code === $type ? ' selected' : '' ?>><?= e($libelle) ?></option>
        <?php endforeach; ?>
    </select>
    <button type="submit" class="bouton-secondaire">Filtrer</button>
</form>

<?php if ($erreur !== null): ?>
    <p class="alerte alerte-erreur"><?= e($erreur) ?></p>
<?php endif; ?>

<div class="grille">
    <?php /* Une carte par équipement. e() protège l'affichage contre les scripts (S6). */ ?>
    <?php foreach ($equipements as $eq): ?>
        <article class="equipement">
            <div class="visuel">
                <span class="tag"><?= e(libelleType($eq['type'])) ?></span>
                <span class="statut">Actif</span>
                <?= illustrationTerrain() ?>
            </div>
            <div class="corps">
                <h3><?= e($eq['nom']) ?></h3>
                <p class="ligne"><?= icone('lieu') ?><?= e($eq['lieu']) ?></p>
                <div class="bas">
                    <span class="ligne m-0"><?= icone('personnes') ?><?= e(capaciteFr($eq)) ?></span>
                    <?php /* Le lien change selon la personne : un club peut réserver, un visiteur doit se connecter */ ?>
                    <?php if (role() === 'CLUB'): ?>
                        <a href="/reserver.php?equipement=<?= (int) $eq['id'] ?>">Réserver <?= icone('fleche') ?></a>
                    <?php elseif (!estConnecte()): ?>
                        <a href="/connexion.php">Se connecter pour réserver <?= icone('fleche') ?></a>
                    <?php endif; ?>
                </div>
            </div>
        </article>
    <?php endforeach; ?>
</div>
<?php if ($equipements === [] && $erreur === null): ?>
    <p class="vide">Aucun équipement ne correspond à votre recherche.</p>
<?php endif; ?>
<?php pied();
