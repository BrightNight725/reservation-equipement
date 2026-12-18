<?php
/** F7 : créer le compte d'un responsable de club (admin). */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

// Page réservée à l'admin
exigerRole('ADMIN');

$erreur = null;
$saisie = ['email' => '', 'clubName' => ''];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verifierCsrf();
    $saisie = ['email' => champ($_POST, 'email'), 'clubName' => champ($_POST, 'clubName')];
    $motDePasse = champ($_POST, 'motDePasse');

    // Comme on ne voit pas ce qu'on tape, on le demande deux fois
    if ($motDePasse !== champ($_POST, 'confirmation')) {
        $erreur = 'Les deux mots de passe sont différents.';
    } else {
        // La longueur du mot de passe est vérifiée par auth-service (côté serveur)
        $r = api('POST', '/api/auth/users', $saisie + ['password' => $motDePasse]);
        // 201 = compte créé (409 = e-mail déjà utilisé, 400 = mot de passe trop court)
        if ($r['statut'] === 201) {
            flash('succes', 'Compte « ' . $r['donnees']['email'] . ' » créé. Le club peut se connecter.');
            rediriger('/admin-comptes.php');
        }
        $erreur = messageErreur($r);
    }
}

$rep = api('GET', '/api/auth/users');
$comptes = $rep['statut'] === 200 ? $rep['donnees'] : [];
if ($rep['statut'] !== 200 && $erreur === null) {
    $erreur = messageErreur($rep);
}

entete('Comptes clubs', 'comptes');
titrePage('Comptes clubs', 'Créez l’accès d’un responsable de club.', false);
?>
<?php if ($erreur !== null): ?>
    <p class="alerte alerte-erreur" role="alert"><?= e($erreur) ?></p>
<?php endif; ?>

<form method="post" action="/admin-comptes.php" class="carte">
    <h2>Nouveau compte club</h2>
    <p class="doux">RGPD : on ne demande que l’e-mail et le nom du club, rien de plus.</p>
    <?= champCsrf() ?>
    <div class="champs mt-16">
        <div>
            <label for="clubName">Nom du club</label>
            <input id="clubName" name="clubName" value="<?= e($saisie['clubName']) ?>" required maxlength="100" placeholder="ex : Club de volley">
        </div>
        <div>
            <label for="email">Adresse e-mail</label>
            <input id="email" name="email" type="email" value="<?= e($saisie['email']) ?>" required maxlength="255" autocomplete="off" placeholder="ex : club.volley@exemple.fr">
        </div>
        <div>
            <label for="motDePasse">Mot de passe</label>
            <input id="motDePasse" name="motDePasse" type="password" required minlength="12" maxlength="72" autocomplete="new-password" aria-describedby="conseil">
        </div>
        <div>
            <label for="confirmation">Confirmer le mot de passe</label>
            <input id="confirmation" name="confirmation" type="password" required minlength="12" maxlength="72" autocomplete="new-password">
        </div>
    </div>
    <p class="doux" id="conseil">Mot de passe : 12 caractères minimum. Conseil : mélangez majuscules, minuscules, chiffres et un caractère spécial.</p>
    <button type="submit" class="bouton mt-16"><?= icone('plus') ?>Créer le compte</button>
</form>

<section class="carte">
    <h2>Clubs inscrits</h2>
    <div class="tableau mt-16">
        <table>
            <thead><tr><th>Club</th><th>Adresse e-mail</th></tr></thead>
            <tbody>
            <?php foreach ($comptes as $c): ?>
                <tr><td><?= e($c['clubName']) ?></td><td><?= e($c['email']) ?></td></tr>
            <?php endforeach; ?>
            </tbody>
        </table>
    </div>
</section>
<?php pied();
