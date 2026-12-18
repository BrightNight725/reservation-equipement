<?php
/** F6 : toutes les réservations, filtrées par équipement ou par date (admin). */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

// Page réservée à l'admin
exigerRole('ADMIN');

// Filtres facultatifs ; (int) transforme tout ce qui n'est pas un nombre en 0
$equipementId = (int) champ($_GET, 'equipement');
$date = champ($_GET, 'date');
if ($date !== '' && DateTimeImmutable::createFromFormat('!Y-m-d', $date) === false) {
    $date = '';
}

// On construit la "query string" proprement avec http_build_query (encode les caractères spéciaux)
$filtres = array_filter(['equipement' => $equipementId ?: null, 'date' => $date ?: null]);
$rep = api('GET', '/api/reservations' . ($filtres ? '?' . http_build_query($filtres) : ''));
$erreur = $rep['statut'] === 200 ? null : messageErreur($rep);
$reservations = $erreur === null ? $rep['donnees'] : [];

$eqRep = api('GET', '/api/equipements?tous=true');
$equipements = $eqRep['statut'] === 200 ? $eqRep['donnees'] : [];

entete('Toutes les réservations', 'reservations');
titrePage('Toutes les réservations', 'Vue d’ensemble des réservations de tous les clubs.', false);
?>
<?php if ($erreur !== null): ?>
    <p class="alerte alerte-erreur"><?= e($erreur) ?></p>
<?php endif; ?>

<section class="carte">
    <div class="entete-carte">
        <h2><?= count($reservations) ?> réservation<?= count($reservations) > 1 ? 's' : '' ?></h2>
        <form method="get" action="/admin-reservations.php">
            <div>
                <label for="equipement">Équipement</label>
                <select id="equipement" name="equipement">
                    <option value="">Tous</option>
                    <?php foreach ($equipements as $eq): ?>
                        <option value="<?= (int) $eq['id'] ?>"<?= (int) $eq['id'] === $equipementId ? ' selected' : '' ?>><?= e($eq['nom']) ?></option>
                    <?php endforeach; ?>
                </select>
            </div>
            <div>
                <label for="date">Date</label>
                <input id="date" type="date" name="date" value="<?= e($date) ?>">
            </div>
            <button type="submit" class="bouton-secondaire">Filtrer</button>
            <?php if ($filtres): ?><a href="/admin-reservations.php" class="bouton-secondaire">Tout voir</a><?php endif; ?>
        </form>
    </div>
    <div class="tableau">
        <table>
            <thead><tr><th>Date</th><th>Créneau</th><th>Équipement</th><th>Club</th></tr></thead>
            <tbody>
            <?php foreach ($reservations as $r): ?>
                <tr>
                    <td><?= e(dateFr($r['date'])) ?></td>
                    <td><?= e(heureFr($r['heureDebut']) . ' – ' . heureFr($r['heureFin'])) ?></td>
                    <td><?= e($r['equipementNom']) ?></td>
                    <td><?= e($r['clubNom'] ?? 'Club n° ' . $r['clubId']) ?></td>
                </tr>
            <?php endforeach; ?>
            <?php if ($reservations === []): ?>
                <tr><td colspan="4" class="vide">Aucune réservation pour ces filtres.</td></tr>
            <?php endif; ?>
            </tbody>
        </table>
    </div>
</section>
<?php pied();
