<?php
/** F4 : réserver un équipement sur un créneau (club). */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

// Page réservée aux clubs : sinon, renvoi vers la connexion ou 403
exigerRole('CLUB');

// Les équipements à proposer dans la liste déroulante
$rep = api('GET', '/api/equipements');
$equipements = $rep['statut'] === 200 ? $rep['donnees'] : [];

// Valeurs du formulaire : envoyées (POST) ou pré-remplies depuis le planning / le catalogue (GET)
$source = $_SERVER['REQUEST_METHOD'] === 'POST' ? $_POST : $_GET;
$equipementId = (int) champ($source, 'equipement');
$date = champ($source, 'date');
$debut = champ($source, 'debut');
$fin = champ($source, 'fin');
$erreur = $rep['statut'] === 200 ? null : messageErreur($rep);

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verifierCsrf();
    // Le serveur (reservation-service) vérifie TOUTES les règles. Ici on envoie simplement la demande.
    $reponse = api('POST', '/api/reservations', [
        'equipementId' => $equipementId,
        'date'         => $date,
        'heureDebut'   => $debut,
        'heureFin'     => $fin,
    ]);
    // 201 = réservation créée
    if ($reponse['statut'] === 201) {
        flash('succes', 'Réservation enregistrée : ' . $reponse['donnees']['equipementNom'] . ', '
            . dateFr($date) . ' de ' . heureFr($debut) . ' à ' . heureFr($fin) . '.');
        rediriger('/mes-reservations.php'); // Post/Redirect/Get : pas de double envoi avec F5
    }
    $erreur = messageErreur($reponse); // ex : 409 "Créneau déjà réservé"
}

// Bornes de dates proposées par le navigateur (RG3). Le serveur revérifie quand même.
$min = date('Y-m-d');
$max = date('Y-m-d', strtotime('+60 days'));

entete('Nouvelle réservation', 'mes');
titrePage('Nouvelle réservation', 'Choisissez un équipement, une date et un créneau entre 7 h et 22 h (1 h à 8 h).', false);
?>
<?php if ($erreur !== null): ?>
    <p class="alerte alerte-erreur" role="alert"><?= e($erreur) ?></p>
<?php endif; ?>

<form method="post" action="/reserver.php" class="carte">
    <?php /* Jeton caché : prouve que le formulaire vient bien de notre site (CSRF) */ ?>
    <?= champCsrf() ?>
    <div class="champs">
        <div>
            <label for="equipement">Équipement</label>
            <select id="equipement" name="equipement" required>
                <option value="">— Choisir —</option>
                <?php foreach ($equipements as $eq): ?>
                    <option value="<?= (int) $eq['id'] ?>"<?= (int) $eq['id'] === $equipementId ? ' selected' : '' ?>>
                        <?= e($eq['nom'] . ' — ' . $eq['lieu']) ?>
                    </option>
                <?php endforeach; ?>
            </select>
        </div>
        <div>
            <label for="date">Date</label>
            <input id="date" name="date" type="date" value="<?= e($date) ?>" min="<?= e($min) ?>" max="<?= e($max) ?>" required>
        </div>
        <div>
            <label for="debut">Heure de début</label>
            <input id="debut" name="debut" type="time" value="<?= e($debut) ?>" min="07:00" max="21:00" step="900" required>
        </div>
        <div>
            <label for="fin">Heure de fin</label>
            <input id="fin" name="fin" type="time" value="<?= e($fin) ?>" min="08:00" max="22:00" step="900" required>
        </div>
    </div>
    <button type="submit" class="bouton"><?= icone('calendrier') ?>Réserver</button>
    <a href="/planning.php<?= $equipementId > 0 ? '?equipement=' . $equipementId . ($date !== '' ? '&amp;date=' . e(urlencode($date)) : '') : '' ?>" class="bouton-secondaire">Voir les créneaux libres</a>
</form>
<?php pied();
