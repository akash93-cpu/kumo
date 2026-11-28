FROM node:20-alpine

WORKDIR /kumo-react

COPY package*.json ./
RUN npm install

EXPOSE 5173

CMD ["npm", "start"]