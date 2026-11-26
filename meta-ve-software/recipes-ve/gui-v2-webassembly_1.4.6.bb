include gui-v2.inc

# TEMP: the app manager and Container GX changes are not yet in an official
# GUIv2 release; the zip is the release of the tag on the fork.
SRC_URI = " \
	https://github.com/nmbath/gui-v2/releases/download/v1.4.6-app-manager1/venus-webassembly.zip;downloadfilename=venus-webassembly-v1.4.6-app-manager1.zip \
	file://calc-gui-v2-wasm-sha26.sh \
	file://localsettings \
"
SRC_URI[sha256sum] = "568d367fbee583b6267c2af086fa65824b0b39e7aec99840efd8545b6dce90e6"
S = "${UNPACKDIR}/wasm"

inherit localsettings www

do_install() {
    make DESTDIR="${D}" PREFIX="${WWW_ROOT}/gui-v2" install
    install -d ${D}${bindir}
    install -m 755 ${UNPACKDIR}/calc-gui-v2-wasm-sha26.sh ${D}${bindir}
}

RDEPENDS:${PN} += "bash"
