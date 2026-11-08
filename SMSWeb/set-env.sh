#!/bin/sh

cp -f /usr/share/nginx/html/index.html /tmp

if [ -n "$REACT_APP_TENANT_ID" ]; then
sed -i -e "s|REACT_APP_TENANT_ID|$REACT_APP_TENANT_ID|g" /tmp/index.html
fi
if [ -n "$REACT_APP_LOCAL_URL" ]; then
sed -i -e "s|REACT_APP_LOCAL_URL|$REACT_APP_LOCAL_URL|g" /tmp/index.html
fi
if [ -n "$REACT_APP_RAZOR_PAY_API_KEY" ]; then
sed -i -e "s|REACT_APP_RAZOR_PAY_API_KEY|$REACT_APP_RAZOR_PAY_API_KEY|g" /tmp/index.html
fi
cat /tmp/index.html > /usr/share/nginx/html/index.html
