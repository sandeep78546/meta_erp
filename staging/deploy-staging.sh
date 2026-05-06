#!/bin/bash

REMOTE_HOST="161.35.170.14"
REMOTE_USER="root"

echo "Deploying application"

ssh -i ~/.ssh/id_rsa-meta "${REMOTE_USER}@${REMOTE_HOST}" "./deploy.sh"

if [ $? -eq 0 ]; then
   echo "Application deployed"
else
   echo "Failed deploying application"
fi


