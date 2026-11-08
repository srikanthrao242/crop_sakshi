#!/bin/bash

# Script to transfer Docker container and volumes from one machine to another
# Usage: ./docker_transfer.sh <container_name> <remote_user> <remote_host>

#!/bin/bash

# Script to transfer Docker container and volumes from one machine to another
# Usage: ./docker_transfer.sh <container_id_or_name> <remote_user> <remote_host>

# Check if required arguments are provided
if [ "$#" -ne 3 ]; then
    echo "Usage: $0 <container_id_or_name> <remote_user> <remote_host>"
    echo "Example: $0 myapp john 192.168.1.100"
    exit 1
fi

CONTAINER=$1
REMOTE_USER=$2
REMOTE_HOST=$3
VOLUMES_TAR="${CONTAINER}-volumes.tar"
CONTAINER_OPTIONS_FILE="${CONTAINER}-options.txt"

echo "=== Starting Docker container transfer process ==="
echo "Container ID or name: $CONTAINER"
echo "Remote destination: $REMOTE_USER@$REMOTE_HOST"

# Check if container exists with more flexible matching
#if ! docker container ls -a --format '{{.ID}} {{.Names}}' | grep -E "^ff12dabd9662|[ ]ff12dabd9662$|[ ]ff12dabd9662[ ]" &> /dev/null; then
 #   echo "Error: Container '$CONTAINER' not found! Please check the container ID or name."
  #  echo "Available containers are:"
   # docker container ls -a
    #exit 1
#fi

# Get exact container ID from the partial ID
FULL_CONTAINER_ID=$(docker ps -a --format '{{.ID}}' | grep "^$CONTAINER")
if [ -z "$FULL_CONTAINER_ID" ]; then
    echo "Error: Container with ID or name '$CONTAINER' not found!"
    echo "Available containers are:"
    docker container ls -a
    exit 1
fi
CONTAINER=$FULL_CONTAINER_ID

# Step 1: Save container options for recreation
echo "Saving container configuration..."
docker inspect "$CONTAINER" > "$CONTAINER_OPTIONS_FILE"

# Step 2: Stop the container
echo "Stopping container..."
docker stop "$CONTAINER"

# Step 3: Create a new image from container
echo "Creating image from container..."
docker commit "$CONTAINER" "$CONTAINER-image"

# Step 4: Save and transfer image to remote host
echo "Saving and transferring image to remote host..."
echo "This may take some time depending on image size..."
docker save "$CONTAINER-image" | ssh "$REMOTE_USER@$REMOTE_HOST" docker load

# Step 5: Extract volume information
echo "Identifying container volumes..."
VOLUMES=$(docker inspect -f '{{range .Mounts}}{{.Source}}:{{.Destination}} {{end}}' "$CONTAINER")
if [ -z "$VOLUMES" ]; then
    echo "No volumes found for this container."
else
    echo "Found volumes: $VOLUMES"

    # Step 6: Save volumes
    echo "Creating volumes archive..."

    # Create a temporary directory for volumes
    TEMP_DIR=$(mktemp -d)

    # Create directory structure and copy volume data
    for VOL in $VOLUMES; do
        SRC=$(echo $VOL | cut -d: -f1)
        DEST=$(echo $VOL | cut -d: -f2)

        mkdir -p "$TEMP_DIR/$(dirname "$DEST")"
        echo "Copying volume: $SRC to temp location..."
        sudo cp -a "$SRC/." "$TEMP_DIR/$DEST/"
    done

    # Create tar archive of volumes
    echo "Creating tar archive of volumes..."
    tar -cf "$VOLUMES_TAR" -C "$TEMP_DIR" .

    # Clean up temp directory
    rm -rf "$TEMP_DIR"

    # Step 7: Transfer volumes to remote host
    echo "Transferring volumes to remote host..."
    scp "$VOLUMES_TAR" "$CONTAINER_OPTIONS_FILE" "$REMOTE_USER@$REMOTE_HOST:"

    # Step 8: Prepare remote commands for volume restoration
    echo "Preparing remote commands for container and volume setup..."

    ssh "$REMOTE_USER@$REMOTE_HOST" << EOF
        # Create container with similar options
        echo "Creating container on remote host..."

        # Get container command and restart policy
        CMD=\$(cat $CONTAINER_OPTIONS_FILE | grep -o '"Cmd":\[[^]]*\]' | sed 's/"Cmd":\[//g' | sed 's/\]//g')
        RESTART_POLICY=\$(cat $CONTAINER_OPTIONS_FILE | grep -o '"RestartPolicy":{"Name":"[^"]*"' | sed 's/"RestartPolicy":{"Name":"//g' | sed 's/"//g')

        # Extract ports to publish
        PORTS=""
        PORTS_CONFIG=\$(cat $CONTAINER_OPTIONS_FILE | grep -A 50 '"Ports":' | grep -B 50 '"ShmSize"')
        PORT_BINDINGS=\$(echo "\$PORTS_CONFIG" | grep -o '"HostPort":"[0-9]*"')

        for PORT in \$PORT_BINDINGS; do
            PORT_NUM=\$(echo \$PORT | grep -o '[0-9]*')
            if [ ! -z "\$PORT_NUM" ]; then
                PORTS="\$PORTS -p \$PORT_NUM:\$PORT_NUM"
            fi
        done

        # Create and start the container with volumes
        echo "Creating container on remote host..."
        docker create --name "$CONTAINER" \$PORTS --restart=\$RESTART_POLICY "$CONTAINER-image"

        # Extract volume destinations
        echo "Setting up volumes on remote host..."
        if [ -f "$VOLUMES_TAR" ]; then
            # Create temporary directory for volume extraction
            TEMP_VOL_DIR=\$(mktemp -d)
            tar -xf "$VOLUMES_TAR" -C \$TEMP_VOL_DIR

            # For each container volume mount point
            for VOL in $VOLUMES; do
                DEST=\$(echo \$VOL | cut -d: -f2)

                # Get the volume name/path from docker
                REMOTE_VOL=\$(docker inspect -f '{{range .Mounts}}{{if eq .Destination "'\$DEST'"}}{{.Source}}{{end}}{{end}}' "$CONTAINER")

                if [ ! -z "\$REMOTE_VOL" ]; then
                    echo "Restoring data to volume mount point: \$DEST (source: \$REMOTE_VOL)"
                    # Copy data to the volume
                    sudo cp -a "\$TEMP_VOL_DIR\$DEST/." "\$REMOTE_VOL/"
                fi
            done

            # Clean up
            rm -rf \$TEMP_VOL_DIR
            rm "$VOLUMES_TAR"
        else
            echo "No volume archive found, skipping volume restoration."
        fi

        # Start the container on remote host
        echo "Starting container on remote host..."
        docker start "$CONTAINER"

        # Clean up
        rm "$CONTAINER_OPTIONS_FILE"

        echo "Container transfer completed successfully!"
EOF
fi

# Start the original container back if needed (uncomment if desired)
# echo "Starting original container..."
# docker start "$CONTAINER"

echo "=== Docker container transfer process completed ==="
echo "Please check the remote host to confirm the container is running correctly."