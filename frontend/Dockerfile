# ----- EXPLANATION -----
# The reason why it is done in two stages:\
#   - in order for the angular app to be build it requires:
#       - Node.js (runtime needed to for Angular's bulding tools)
#       - npm (installs all the dependencies and RUNS the buils commands)
#       - source code
#       - dependencies from the package.json/pacjage-lock.json
#
#   - output from the build:
#       - HTML, CSS, JS files inside /dist/frontend/browser 
#
#   - in order for an app to run it only requires:
#       - the build HTML, CSS, JS files
#       - Ngix -> what actually hands these files to the browser
#
#
#
#  ----- HOW TO RUN IT -----
#   1. make sure you are in the root dir of the project 
#   2. build the Docker Image -> docker build -t frontend ./frontend
#   3. run the contaier -> docker run --rm -p 4200:80 frontend
#       NOTE: make sure to use --rm so it is deleted when finished
#
#   You know it is good when Ngix starts with no errors
#       NOTE: you can access it on http://localhost:4200 and you should see the angular welcome page
#
#
# The idea is that by having the two jobs separated, the first "BUILD"
# stage is discarded when the final image is created, hence we reduce
# the size of the final image.
#
#
# ----- FOR QUESTIONS -----
# If you have questions about that please ask me or read online


# BUILD
FROM node:22 AS build

WORKDIR /app

COPY package*.json ./

RUN npm ci

COPY . .

RUN npm run build


# PROD
FROM nginx:alpine

COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]