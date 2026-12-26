#!/bin/sh
# Installs OrangeHRM when it is not installed yet, then starts the web server
set -e
cd /var/www/html
if [ ! -f lib/confs/Conf.php ]; then
    # As the user of the web server, which must be able to write the files made here
    su -s /bin/sh www-data -c "php installer/cli_install.php"
fi
exec apache2-foreground
