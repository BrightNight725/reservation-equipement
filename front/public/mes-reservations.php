<?php
/** F5 : consulter et annuler ses propres réservations (club). */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

// Page réservée aux clubs
exigerRole('CLUB');

// --- Annulation (formulaire POST du bouton "Annuler")
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verifierCsrf();
    $id = (int) champ($_POST, 'id');
    $reponse = api('DELETE', '/api/reservations/' . $id);
    // 204 = annulée, rien à renvoyer
    if ($reponse['statut'] === 204) {
        flash('succes', 'Réservation annulée.');
    } else {
        flash('erreur', messageErreur($reponse)); // ex : moins de 48 h (RG4)
    }
    rediriger('/mes-reservations.php');
}

// Filtre facultatif par date ; une date mal écrite est ignorée
$filtreDate = champ($_GET, 'date');
if ($filtreDate !== '' && DateTimeImmutable::createFromFormat('!Y-m-d', $filtreDate) === false) {
    $filtreDate = '';
}

// RG6 : l'API ne renvoie que les réservations du club connecté
$rep = api('GET', '/api/reservations/mes');
$erreur = $rep['statut'] === 200 ? null : messageErreur($rep);
$reservations = $erreur === null ? $rep['donnees'] : [];
if ($filtreDate !== '') {
    $reservations = array_filter($reservations, fn($r) => $r['date'] === $filtreDate);
}

$maintenant = new DateTimeImmutable();
$limiteAnnulation = $maintenant->modify('+48 hours'); // RG4 (affichage seulement, le serveur décide)

entete('Mes réservations', 'mes');
titrePage('Mes réservations', 'Retrouvez et gérez tous les rendez-vous de votre club.');
?>
<?php if ($erreur !== null): ?>
    <p class="alerte alerte-erreur"><?= e($erreur) ?></p>
<?php endif; ?>

<section class="carte">
    <div class="entete-carte">
        <h2><?= count($reservations) ?> réservation<?= count($reservations) > 1 ? 's' : '' ?></h2>
        <form method="get" action="/mes-reservations.php">
            <div>
                <label for="date">Filtrer par date</label>
                <input id="date" type="date" name="date" value="<?= e($filtreDate) ?>">
            </div>
            <button type="submit" class="bouton-secondaire">Filtrer</button>
            <?php if ($filtreDate !== ''): ?><a href="/mes-reservations.php" class="bouton-secondaire">Tout voir</a><?php endif; ?>
        </form>
    </div>
    <div class="tableau">
        <table>
            <thead><tr><th>Équipement</th><th>Date</th><th>Créneau</th><th>Activité</th><th>Action</th></tr></thead>
            <tbody>
            <?php foreach ($reservations as $r):
                $debut = new DateTimeImmutable($r['date'] . ' ' . $r['heureDebut']);
                $aVenir = $debut > $maintenant;
                $annulable = $debut > $limiteAnnulation;
            ?>
                <tr>
                    <td><?= e($r['equipementNom']) ?></td>
                    <td><?= e(dateFr($r['date'])) ?></td>
                    <td><?= e(heureFr($r['heureDebut']) . ' – ' . heureFr($r['heureFin'])) ?></td>
                    <td><span class="etiquette<?= $aVenir ? '' : ' grise' ?>"><?= $aVenir ? 'À venir' : 'Terminée' ?></span></td>
                    <td>
                        <?php /* RG4 : le bouton Annuler n'apparaît que si la réservation commence dans plus de 48 h */ ?>
                        <?php if ($annulable): ?>
                            <form method="post" action="/mes-reservations.php" class="en-ligne">
                                <?= champCsrf() ?>
                                <input type="hidden" name="id" value="<?= (int) $r['id'] ?>">
                                <button type="submit" class="bouton-secondaire bouton-danger">Annuler</button>
                            </form>
                        <?php elseif ($aVenir): ?>
                            <span class="doux">Moins de 48 h : non annulable</span>
                        <?php endif; ?>
                    </td>
                </tr>
            <?php endforeach; ?>
            <?php if ($reservations === []): ?>
                <tr><td colspan="5" class="vide">Aucune réservation pour cette période. Préparez votre prochain entraînement !</td></tr>
            <?php endif; ?>
            </tbody>
        </table>
    </div>
</section>
<?php pied();
