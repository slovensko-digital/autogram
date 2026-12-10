# Autogram for Fedora, published to the COPR repository https://copr.fedorainfracloud.org/coprs/slovensko-digital/autogram/
# by the release workflow (.github/workflows/publish_copr.yaml), which sets Version and has COPR download the sources
# from the release. Like the AUR package in packaging/arch, it installs the application image from the release with
# the Java runtime jlink made for Autogram. To build it from this repository, put autogram-<version>-linux-x86_64.tar.gz
# from a release or a build on Arch Linux and autogram.desktop and autogram.xml from packaging/arch to
# ~/rpmbuild/SOURCES, set Version to that version and run `rpmbuild -ba packaging/fedora/autogram.spec`.

# The bundled runtime is already stripped, and its libraries are only for Autogram, so they neither provide nor
# require anything. Its JavaFX media plugins link to many ffmpeg versions, which are optional.
%global debug_package %{nil}
%global __os_install_post %{nil}
%global __provides_exclude_from ^/opt/autogram/.*$
%global __requires_exclude_from ^/opt/autogram/.*$

Name:           autogram
Version:        2.9.0
Release:        1%{?dist}
Summary:        Open-source application for signing digital documents compliant with the eIDAS Regulation
# Autogram, and the bundled Java runtime and JavaFX. The bundled Java libraries are under Apache-2.0, LGPL-2.1,
# MPL-2.0, MIT and other licenses, see /opt/autogram/lib/runtime/legal.
License:        EUPL-1.2 AND GPL-2.0-only WITH Classpath-exception-2.0
URL:            https://github.com/slovensko-digital/autogram
Source0:        https://github.com/slovensko-digital/autogram/releases/download/v%{version}/autogram-%{version}-linux-x86_64.tar.gz
# Shared with the AUR package in packaging/arch
Source1:        https://raw.githubusercontent.com/slovensko-digital/autogram/v%{version}/packaging/arch/autogram.desktop
Source2:        https://raw.githubusercontent.com/slovensko-digital/autogram/v%{version}/packaging/arch/autogram.xml
ExclusiveArch:  x86_64

BuildRequires:  desktop-file-utils

# Libraries the bundled Java runtime and JavaFX link to. Links open with xdg-open, as in the .rpm package.
Requires:       libasound.so.2()(64bit)
Requires:       libatk-1.0.so.0()(64bit)
Requires:       libcairo-gobject.so.2()(64bit)
Requires:       libcairo.so.2()(64bit)
Requires:       libfontconfig.so.1()(64bit)
Requires:       libfreetype.so.6()(64bit)
Requires:       libgdk-3.so.0()(64bit)
Requires:       libgdk_pixbuf-2.0.so.0()(64bit)
Requires:       libgio-2.0.so.0()(64bit)
Requires:       libglib-2.0.so.0()(64bit)
Requires:       libgmodule-2.0.so.0()(64bit)
Requires:       libgobject-2.0.so.0()(64bit)
Requires:       libgthread-2.0.so.0()(64bit)
Requires:       libgtk-3.so.0()(64bit)
Requires:       libGL.so.1()(64bit)
Requires:       libpango-1.0.so.0()(64bit)
Requires:       libpangocairo-1.0.so.0()(64bit)
Requires:       libpangoft2-1.0.so.0()(64bit)
Requires:       libX11.so.6()(64bit)
Requires:       libXext.so.6()(64bit)
Requires:       libXi.so.6()(64bit)
Requires:       libXrender.so.1()(64bit)
Requires:       libXtst.so.6()(64bit)
Requires:       libXxf86vm.so.1()(64bit)
Requires:       libz.so.1()(64bit)
Requires:       hicolor-icon-theme
Requires:       xdg-utils
# Smart card readers, the software for the cards themselves, e.g. eID klient, is installed separately
Recommends:     pcsc-lite

%description
Autogram signs and validates documents in accordance with the European eIDAS regulation. It signs files
directly, from the command line, or for websites and information systems through its HTTP API.

%prep
%setup -q -n autogram

%build

%install
# The launcher of the application image finds the application and the Java runtime next to itself
install -d %{buildroot}/opt/autogram
cp -a . %{buildroot}/opt/autogram/
# The update window then tells to update with the other packages
sed -i '/^\[JavaOptions\]$/a java-options=-Dautogram.updateChannel=copr' %{buildroot}/opt/autogram/lib/app/autogram.cfg

install -d %{buildroot}%{_bindir}
ln -s /opt/autogram/bin/autogram %{buildroot}%{_bindir}/autogram

install -Dm644 %{SOURCE1} %{buildroot}%{_datadir}/applications/autogram.desktop
install -Dm644 %{SOURCE2} %{buildroot}%{_datadir}/mime/packages/autogram.xml
install -Dm644 lib/autogram.png %{buildroot}%{_datadir}/icons/hicolor/512x512/apps/autogram.png

%check
desktop-file-validate %{buildroot}%{_datadir}/applications/autogram.desktop
grep -qx 'java-options=-Dautogram.updateChannel=copr' %{buildroot}/opt/autogram/lib/app/autogram.cfg

%files
%license lib/app/LICENSE
/opt/autogram
%{_bindir}/autogram
%{_datadir}/applications/autogram.desktop
%{_datadir}/mime/packages/autogram.xml
%{_datadir}/icons/hicolor/512x512/apps/autogram.png
