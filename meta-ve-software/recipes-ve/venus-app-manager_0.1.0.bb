SUMMARY = "Installs, updates and removes apps on Venus OS"
DESCRIPTION = "Publishes the installed apps as com.victronenergy.appmanager, and takes \
app files by hand (vam) or from a phone or browser through file exchange."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=876b44dded698736d08769eeb7c62258"

# TEMP: the repository is private, so it is fetched over ssh.
SRC_URI = " \
    gitsm://github.com/victronenergy/venus-app-manager.git;branch=master;protocol=ssh;user=git \
    file://start-venus-app-manager.sh \
"
SRCREV = "ade09df97763a3331e5377c643f1c7100b5de910"
S = "${WORKDIR}/git"

# A service template: venus-platform installs the service and restarts it
# when /Settings/Services/GxApps, the mode, changes.
inherit daemontools-template python-compile useradd ve_package

# Unpacking an app received from outside is untrusted work, so the app
# manager runs as its own account. The run script prepares, as root, what
# it can't: the bind mount and the socket folder.
USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "venus-app-manager"
USERADD_PARAM:${PN} = "--no-create-home --shell /bin/false -g venus-app-manager venus-app-manager"

DAEMONTOOLS_RUN = "${@softlimit(d, data=100000000, stack=1000000, all=100000000)} ${bindir}/start-venus-app-manager.sh"

do_install() {
    oe_runmake -C ${S} install DESTDIR=${D} bindir=${bindir}
    install -m 0755 ${UNPACKDIR}/start-venus-app-manager.sh ${D}${bindir}

    install -d ${D}${prefix}/bin
    ln -s ${bindir}/vam ${D}${prefix}/bin/vam

    # The socket and rate limit go in nginx's http context; the /exchange/
    # routes are included in the HTTP and HTTPS server blocks.
    install -d ${D}${sysconfdir}/nginx/conf.d ${D}${sysconfdir}/nginx/server.d
    install -m 0644 ${S}/nginx/venus-app-manager-http.conf ${D}${sysconfdir}/nginx/conf.d/
    install -m 0644 ${S}/nginx/venus-app-manager.conf ${D}${sysconfdir}/nginx/server.d/
}

FILES:${PN} += "${prefix}/bin/vam ${sysconfdir}/nginx"

RDEPENDS:${PN} = " \
    dbus-tools \
    localsettings \
    nginx \
    python3-compression \
    python3-core \
    python3-crypt \
    python3-dbus \
    python3-html \
    python3-json \
    python3-logging \
    python3-math \
    python3-netclient \
    python3-netserver \
    python3-pkgutil \
    python3-pygobject \
    python3-shell \
    python3-threading \
"
