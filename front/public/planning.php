<?php
/** F8 : voir les créneaux libres d'un équipement pour une journée. */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

// Page réservée aux clubs
exigerRole('CLUB');

$rep = api('GET', '/api/equipements');
$equipements = $rep['statut'] === 200 ? $rep['donnees'] : [];

$equipementId = (int) champ($_GET, 'equipement');
// Pas de date, ou date mal écrite : on prend aujourd'hui
$date = champ($_GET, 'date');
if (DateTimeImmutable::createFromFormat('!Y-m-d', $date) === false) {
    $date = date('Y-m-d');
}

$creneaux = null;
$erreur = $rep['statut'] === 200 ? null : messageErreur($rep);
if ($equipementId > 0) {
    // reservation-service calcule les créneaux libres et occupés de la journée
    $r = api('GET', '/api/reservations/creneaux?equipement=' . $equipementId . '&date=' . urlencode($date));
    if ($r['statut'] === 200) {
        $creneaux = $r['donnees'];
    } else {
        $erreur = messageErreur($r);
    }
}

entete('Planning', 'planning');
titrePage('Planning', 'Organisez votre semaine sportive en un coup d’œil.');
?>
<?php if ($erreur !== null): ?>
    <p class="alerte alerte-erreur"><?= e($erreur) ?></p>
<?php endif; ?>

<section class="carte">
    <div class="entete-carte">
        <h2>Créneaux d’un équipement</h2>
        <form method="get" action="/planning.php">
            <div>
                <label for="equipement">Équipement</label>
                <select id="equipement" name="equipement" required>
                    <option value="">— Choisir —</option>
                    <?php foreach ($equipements as $eq): ?>
                        <option value="<?= (int) $eq['id'] ?>"<?= (int) $eq['id'] === $equipementId ? ' selected' : '' ?>><?= e($eq['nom']) ?></option>
                    <?php endforeach; ?>
                </select>
            </div>
            <div>
                <label for="date">Date</label>
                <input id="date" type="date" name="date" value="<?= e($date) ?>">
            </div>
            <button type="submit" class="bouton-secondaire">Afficher</button>
        </form>
    </div>

    <?php if ($creneaux === null): ?>
        <p class="vide">Choisissez un équipement et une date pour voir les créneaux libres (7 h – 22 h).</p>
    <?php else: ?>
        <h3><?= e(dateFr($date)) ?></h3>
        <p class="doux">Cliquez sur un créneau libre pour le réserver.</p>
        <div class="creneaux">
            <?php foreach ($creneaux['libres'] as $c):
                // Lien pré-rempli, limité à 8 h (RG2) si le créneau libre est plus long
                $debutLien = substr($c['debut'], 0, 5);
                $finMax = date('H:i', strtotime($debutLien . ' +8 hours'));
                $finLien = min(substr($c['fin'], 0, 5), $finMax);
            ?>
                <a class="creneau libre" href="/reserver.php?<?= e(http_build_query(['equipement' => $equipementId, 'date' => $date, 'debut' => $debutLien, 'fin' => $finLien])) ?>">
                    Libre : <?= e(heureFr($c['debut']) . ' – ' . heureFr($c['fin'])) ?>
                </a>
            <?php endforeach; ?>
            <?php foreach ($creneaux['occupes'] as $c): ?>
                <span class="creneau occupe">Occupé : <?= e(heureFr($c['debut']) . ' – ' . heureFr($c['fin'])) ?></span>
            <?php endforeach; ?>
        </div>
    <?php endif; ?>
</section>
<?php pied();
