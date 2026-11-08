FROM nginx:1.27-alpine

COPY SMSWeb/build/ /usr/share/nginx/html/
COPY docker/pi/web/nginx.conf /etc/nginx/conf.d/default.conf
COPY SMSWeb/set-env.sh /docker-entrypoint.d/40-set-env.sh

RUN chmod +x /docker-entrypoint.d/40-set-env.sh

EXPOSE 80
