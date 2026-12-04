Validar la configuracion:

./caddy_linux_amd64 validate --config "/home/labcom/Música/prog-distribuida/deployment/proxy-caddy/Caddyfile"


EJECUTAR SERVIDOR:

./caddy_linux_amd64 run --config "/home/labcom/Música/prog-distribuida/deployment/proxy-caddy/Caddyfile"


TRAEFIK EJECUTAR
sudo ./traefik -api.insecure=true
