FROM node:18-alpine3.19

# set working directory
WORKDIR /app

ENV PATH /app/node_modules/.bin:$PATH

# install app dependencies
COPY ./SMSWeb /app/SMSWeb
COPY ./SMSService /app/SMSService
WORKDIR /app/SMSWeb
RUN yarn

EXPOSE 3000
# start app
CMD ["yarn", "start"]
