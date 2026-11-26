#!/bin/sh
# Run by daemontools as root: prepares what only root can, then runs the app
# manager as its own account, which makes no mounts itself.
#
# A read-only placeholder is mounted on /run/gx-apps first, so nothing
# written there lands in /run, and /data/gx-apps is bound on top of it.
# Missing mounts are added and nothing is detached, so a restart leaves a
# bind alone.
exec 2>&1

account=venus-app-manager
target=/run/gx-apps
source=/data/gx-apps
placeholder=gx-apps-unavailable
dir=$(dirname "$0")

# "<fstype> <source>" of each mount on the target, bottom first.
mounts() {
    awk -v path="$target" '
        { split($0, halves, " - "); split(halves[1], before, " "); split(halves[2], after, " ") }
        before[5] == path { print after[1], after[2] }
    ' /proc/self/mountinfo
}

if [ ! -d "$source" ]; then
    mkdir -p "$source"
    chown "$account:$account" "$source"
    chmod 0755 "$source"
fi

mkdir -p "$target"
if [ -z "$(mounts)" ]; then
    mount -t tmpfs -o ro,nosuid,nodev,noexec,size=4k,mode=0555 "$placeholder" "$target" ||
        echo "Mounting the placeholder on $target failed"
fi
if [ "$(mounts)" = "tmpfs $placeholder" ]; then
    mount --bind "$source" "$target" ||
        echo "Binding $source on $target failed: apps are unavailable"
fi
if [ -z "$(mounts)" ]; then
    echo "Nothing is mounted on $target: apps are unavailable" \
        "(in a container, mounting needs --cap-add=SYS_ADMIN)"
fi

# The installer information, kept in /data/conf, which the account can't
# write to.
mkdir -p /data/conf/installer-information
chown "$account:$account" /data/conf/installer-information
chmod 0755 /data/conf/installer-information

# The folder of the socket nginx connects to.
mkdir -p /run/venus-app-manager
chown "$account:www-data" /run/venus-app-manager
chmod 2770 /run/venus-app-manager

# The mode is read from localsettings, waiting until it answers, so the mode
# used is always the one stored. Only the reply's status says whether it
# answered: piped through awk, a failed call would look like a value.
# Localsettings answering with an error means there is no such setting.
mode=
while true; do
    if reply=$(dbus-send --print-reply=literal --system --type=method_call \
            --dest=com.victronenergy.settings /Settings/Services/GxApps \
            com.victronenergy.BusItem.GetValue 2>&1); then
        mode=$(echo "$reply" | awk '{ print $NF }')
        break
    fi
    case $reply in
        *ServiceUnknown*|*NameHasNoOwner*|*NoReply*) sleep 1 ;;
        *) break ;;
    esac
done

# Safe mode is the owner's choice, never a fallback.
case $mode in
    1|2|3) echo "Starting in mode $mode" ;;
    "") echo "No mode is stored in /Settings/Services/GxApps: starting in mode 1"; mode=1 ;;
    *) echo "Mode \"$mode\" isn't 1 to 3: starting in mode 1"; mode=1 ;;
esac

exec setuidgid "$account" python3 "$dir/venus_app_manager.py" --mode "$mode"
