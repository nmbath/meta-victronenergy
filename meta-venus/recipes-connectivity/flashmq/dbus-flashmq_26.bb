DESCRIPTION = "A plugin that turns FlashMQ into a dbus aware MQTT broker."

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=a5815abd99fd5defcd36000125b24f99"
DEPENDS = "dbus openssl"

inherit cmake pkgconfig

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\S+)"
# TEMP: mbath/venus-package-manager, on the fork, follows venus-app-manager.
SRC_URI = "git://github.com/nmbath/dbus-flashmq.git;branch=mbath/venus-package-manager;protocol=https"
SRCREV = "038e07e06a23373593c32b998d0addff1c902f3f"
S = "${WORKDIR}/git"
EXTRA_OECMAKE = "-DCMAKE_BUILD_TYPE=Release"

PACKAGES =+ "${PN}-test"

FILES:${PN}-test = "${bindir}/flashmq-dbus-plugin-tests"
