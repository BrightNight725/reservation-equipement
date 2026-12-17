<?php
/** F3 : ajouter, modifier, désactiver/réactiver un équipement (admin). */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

// Page réservée à l'admin
exigerRole('ADMIN');

/** Lit les champs du formulaire équipement et prépare le JSON pour l'API. */
function donneesFormulaire(): array
{
    return [
        'nom'      => champ($_POST, 'nom'),
        'type'     => champ($_POST, 'type'),
        'lieu'     => champ($_POST, 'lieu'),
        'capacite' => (int) champ($_POST, 'capacite'),
    ];
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verifierCsrf();
    // Un champ caché du formulaire dit quel bouton a été utilisé
    $action = champ($_POST, 'action');
    $id = (int) champ($_POST, 'id');

    if ($action === 'ajouter') {
        $r = api('POST', '/api/equipements', donneesFormulaire());
        $ok = $r['statut'] === 201;
        $message = 'Équipement ajouté.';
    } elseif ($action === 'modifier') {
        $r = api('PUT', '/api/equipements/' . $id, donneesFormulaire());
        $ok = $r['statut'] === 200;
        $message = 'Équipement modifié.';
    } else { // activer / désactiver : on renvoie l'équipement avec actif = true/false (RG5)
        $actuel = api('GET', '/api/equipements/' . $id)['donnees'];
        $actuel['actif'] = $action === 'activer';
        $r = api('PUT', '/api/equipements/' . $id, $actuel);
        $ok = $r['statut'] === 200;
        $message = $action === 'activer' ? 'Équipement réactivé.' : 'Équipement désactivé : il n’apparaît plus dans le catalogue.';
    }
    flash($ok ? 'succes' : 'erreur', $ok ? $message : messageErreur($r));
    rediriger('/admin-equipements.php');
}

// tous=true : l'admin voit aussi les équipements désactivés
$rep = api('GET', '/api/equipements?tous=true');
$erreur = $rep['statut'] === 200 ? null : messageErreur($rep);
$equipements = $erreur === null ? $rep['donnees'] : [];

// Mode "modifier" : ?modifier=3 pré-remplit le formulaire
$enCours = ['id' => 0, 'nom' => '', 'type' => 'SALLE', 'lieu' => '', 'capacite' => ''];
$idModif = (int) champ($_GET, 'modifier');
foreach ($equipements as $eq) {
    if ((int) $eq['id'] === $idModif) {
        $enCours = $eq;
    }
}

entete('Gérer les équipements', 'equipements');
titrePage('Gérer les équipements', 'Ajoutez, modifiez ou désactivez les équipements de la ligue.', false);
?>
<?php if ($erreur !== null): ?>
    <p class="alerte alerte-erreur"><?= e($erreur) ?></p>
<?php endif; ?>

<form method="post" action="/admin-equipements.php" class="carte">
    <h2><?= $enCours['id'] ? 'Modifier « ' . e($enCours['nom']) . ' »' : 'Ajouter un équipement' ?></h2>
    <?= champCsrf() ?>
    <input type="hidden" name="action" value="<?= $enCours['id'] ? 'modifier' : 'ajouter' ?>">
    <input type="hidden" name="id" value="<?= (int) $enCours['id'] ?>">
    <div class="champs mt-16">
        <div>
            <label for="nom">Nom</label>
            <input id="nom" name="nom" value="<?= e($enCours['nom']) ?>" required maxlength="100">
        </div>
        <div>
            <label for="type">Type</label>
            <select id="type" name="type">
                <?php foreach (TYPES as $code => $libelle): ?>
                    <option value="<?= e($code) ?>"<?= $code === $enCours['type'] ? ' selected' : '' ?>><?= e($libelle) ?></option>
                <?php endforeach; ?>
            </select>
        </div>
        <div>
            <label for="lieu">Lieu</label>
            <input id="lieu" name="lieu" value="<?= e($enCours['lieu']) ?>" required maxlength="100">
        </div>
        <div>
            <label for="capacite">Capacité</label>
            <input id="capacite" name="capacite" type="number" min="0" max="100000" value="<?= e($enCours['capacite']) ?>" required>
        </div>
    </div>
    <button type="submit" class="bouton"><?= icone($enCours['id'] ? 'cle' : 'plus') ?><?= $enCours['id'] ? 'Enregistrer' : 'Ajouter' ?></button>
    <?php if ($enCours['id']): ?><a href="/admin-equipements.php" class="bouton-secondaire">Annuler</a><?php endif; ?>
</form>

<section class="carte">
    <h2>Tous les équipements</h2>
    <div class="tableau mt-16">
        <table>
            <thead><tr><th>Nom</th><th>Type</th><th>Lieu</th><th>Capacité</th><th>Statut</th><th>Actions</th></tr></thead>
            <tbody>
            <?php foreach ($equipements as $eq): ?>
                <tr>
                    <td><?= e($eq['nom']) ?></td>
                    <td><?= e(libelleType($eq['type'])) ?></td>
                    <td><?= e($eq['lieu']) ?></td>
                    <td><?= e(capaciteFr($eq)) ?></td>
                    <td><span class="etiquette<?= $eq['actif'] ? '' : ' grise' ?>"><?= $eq['actif'] ? 'Actif' : 'Désactivé' ?></span></td>
                    <td>
                        <a href="/admin-equipements.php?modifier=<?= (int) $eq['id'] ?>" class="bouton-secondaire">Modifier</a>
                        <form method="post" action="/admin-equipements.php" class="en-ligne">
                            <?= champCsrf() ?>
                            <input type="hidden" name="id" value="<?= (int) $eq['id'] ?>">
                            <input type="hidden" name="action" value="<?= $eq['actif'] ? 'desactiver' : 'activer' ?>">
                            <button type="submit" class="bouton-secondaire<?= $eq['actif'] ? ' bouton-danger' : '' ?>"><?= $eq['actif'] ? 'Désactiver' : 'Réactiver' ?></button>
                        </form>
                    </td>
                </tr>
            <?php endforeach; ?>
            </tbody>
        </table>
    </div>
</section>
<?php pied();
