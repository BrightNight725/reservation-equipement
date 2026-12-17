# Front en PHP, servi par Apache. Aucune ligne de JavaScript.
FROM php:8.3-apache

# Réglages de sécurité de PHP (cookies de session, pas d'affichage d'erreurs...)
COPY php.ini /usr/local/etc/php/conf.d/reunisport.ini

# Réglages de sécurité d'Apache (a2enmod headers = autorise l'ajout d'en-têtes HTTP)
RUN a2enmod headers
COPY apache.conf /etc/apache2/conf-enabled/reunisport.conf

# inc/ est HORS du dossier web (/var/www/html) : impossible de l'ouvrir depuis le navigateur
COPY inc/ /var/www/inc/
COPY public/ /var/www/html/

# Les fichiers appartiennent à root, Apache (www-data) peut seulement les LIRE
RUN chmod -R a+rX,go-w /var/www/inc /var/www/html
