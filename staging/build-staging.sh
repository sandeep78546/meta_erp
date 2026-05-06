#!/bin/bash

REMOTE_HOST="161.35.170.14"
REMOTE_USER="root"
SOURCE_PATH="/opt/erp/stack/erp-api-0.0.1-SNAPSHOT.jar"
DESTINATION_PATH="/opt/erp/stack"

TIMESTAMP=$(date +"%Y_%m_%d_%H_%M_%S")
DESTINATION_PATH="${DESTINATION_PATH}/erp-api_${TIMESTAMP}.jar"


echo "Building application"
cd ..
mvn clean package -DskipTests

if [ $? -eq 0 ]; then

   echo "Saving original .jar file"

   ssh -i ~/.ssh/id_rsa-meta "${REMOTE_USER}@${REMOTE_HOST}" "cp ${SOURCE_PATH} ${DESTINATION_PATH}"

   if [ $? -eq 0 ]; then
       echo "Jar file saved successfully on ${REMOTE_HOST}."
    
       echo "Copying new .jar file to remote host"
       scp target/erp-api-0.0.1-SNAPSHOT.jar "${REMOTE_USER}@${REMOTE_HOST}:${SOURCE_PATH}"

       if [ $? -eq 0 ]; then
           echo "File copied successfully to ${REMOTE_HOST}."
       else
           echo "Failed to copy file to ${REMOTE_HOST}."
       fi
   else
       echo "Failed to save jar file on ${REMOTE_HOST}."
   fi
else 
   echo "Failed buildind application"
fi   


