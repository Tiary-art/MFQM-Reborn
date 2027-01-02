#!/bin/bash
# Only disposable isolated runs. Supply an installed Forge server directory and the fixture separately.
set -eu
root=$PWD/dev-014
: "${SERVER14:?}" "${FIXTURE14:?}" "${LAB14:?}"
id=$1
seed=$2
dir="$LAB14/$id"
mkdir -p "$dir/mods" "$dir/world/datapacks"
cd "$dir"
if ! test -f server.properties;then
  ln -s "$SERVER14/libraries" libraries
  cp "$SERVER14/eula.txt" .
  printf 'level-seed=%s\nserver-ip=127.0.0.1\nserver-port=0\nlevel-type=minecraft:normal\nview-distance=3\nsimulation-distance=3\nmax-tick-time=300000\n' "$seed" >server.properties
  if [ "$3" = on ];then
    cp -r "$root/pack" world/datapacks/dev014
    echo 'initial-enabled-packs=vanilla,file/dev014' >>server.properties
  fi
fi
cp "$root/mfqm-dev014-public.jar" "$FIXTURE14" mods/
java -XX:ActiveProcessorCount=2 -Xmx1500m -Dscout14=true -Ddev014.trace=true "-Dsample14=${4:-}" "-Dmark14=${5:-false}" @libraries/net/minecraftforge/forge/1.20.1-47.2.0/unix_args.txt nogui </dev/null
