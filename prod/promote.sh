#!/bin/bash

PRODUCTION_HOST="67.207.68.56"
STAGING_HOST="161.35.170.14"
REMOTE_USER="root"
REMOTE_PATH="/opt/erp/stack/erp-api-0.0.1-SNAPSHOT.jar"
LOCAL_PATH="../target/erp-api-STAGING.jar"

TIMESTAMP=$(date +"%Y_%m_%d_%H_%M_%S")
DESTINATION_PATH="/opt/erp/stack/erp-api_${TIMESTAMP}.jar"

echo "Copying application from STAGING server to local"
scp "${REMOTE_USER}@${STAGING_HOST}:${REMOTE_PATH}" "${LOCAL_PATH}"

if [ $? -eq 0 ]; then

   echo "Jar file saved successfully to local"

   echo "Saving production .jar file"
   ssh -i ~/.ssh/id_rsa-meta "${REMOTE_USER}@${PRODUCTION_HOST}" "cp ${REMOTE_PATH} ${DESTINATION_PATH}"


   echo "Copying application from local to PRODUCTION host"
   scp "${LOCAL_PATH}" "${REMOTE_USER}@${PRODUCTION_HOST}:${REMOTE_PATH}"

   if [ $? -eq 0 ]; then
      echo "File copied successfully to PRODUCTION"
   else
      echo "Failed to copy file to PRODUCTION"
   fi
else
   echo "Failed to save jar file to local"
fi
