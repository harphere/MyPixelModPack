from pathlib import Path
import re
import xml.etree.ElementTree as ET
import zipfile
import sys

root = Path(__file__).resolve().parents[1]
# Prevent partial uploads retaining older Gradle, manifest, resources or hook sources.
import hashlib, json
lock = json.loads((root / 'release-source-sha256.json').read_text())
for name, digest in lock.items():
    file = root / name
    assert file.is_file() and hashlib.sha256(file.read_bytes()).hexdigest() == digest, f'Mixed/incomplete 3.10.2 source: {name}; replace with the complete ZIP'
locked_main = {name for name in lock if name.startswith('app/src/main/')}
actual_main = {str(file.relative_to(root)) for file in (root / 'app/src/main').rglob('*') if file.is_file() and file.name != '.gitkeep'}
assert actual_main == locked_main, f'Obsolete/missing app files: {actual_main ^ locked_main}'
build = (root / 'app/build.gradle').read_text()
assert "versionName '3.10.2'" in build and 'versionCode 54;' in build
assert "implementation 'org.apache.commons:commons-lang3:3.4'" in build
assert 'android.nonFinalResIds=false' in (root / 'gradle.properties').read_text()
src = root / 'app/src/main'
java = src / 'java'
entry = (src / 'assets/xposed_init').read_text().splitlines()
assert entry == ['dev.chet.mypixelmodpack.PackDispatcher'], entry
assert not (src / 'resources/META-INF/xposed/java_init.list').exists()
for file in java.rglob('*.java'):
    text = file.read_text()
    assert 'XSharedPreferences' not in text, file
    assert 'FeatureGate.' not in text, file
    assert 'io.github.libxposed' not in text, file
    assert 'invokeOriginalMethod' not in text, file
    package = re.search(r'^package ([\w.]+);', text, re.M)
    assert package and package.group(1).replace('.', '/') == str(file.parent.relative_to(java)), file

components = {
    'battery': 'dev.chet.batterygradient.BatteryModule',
    'cursor': 'dev.chet.gboardcursorkeys.CursorModule',
    'mobile': 'dev.chet.mobiletypeframe.MobileTypeFrame',
    'vo': 'com.chet.voserviceframe.VoServiceFrameModule',
    'opa': 'com.chet.pixelopahome.OpaModule',
    'dots': 'com.chet.navdotstyle.NavDotModule',
    'match': 'com.chet.navbarmatch.NavBarModule',
    'network': 'com.chet.networkactivity.NetworkActivityModule',
    'wake': 'com.pixeldt2w.module.DoubleTapWakeHook',
    'speaker': 'dev.chet.speakercontrol.SpeakerHook',
    'pie': 'dev.chet.chromepiestatusmatch.ChromePie',
    'notification_tap': 'dev.chet.mypixelmodpack.NotificationIconTapModule',
    'hide_roaming': 'dev.chet.mypixelmodpack.RoamingIconModule',
}
dispatcher = (java / 'dev/chet/mypixelmodpack/PackDispatcher.java').read_text()
home = (java / 'dev/chet/mypixelmodpack/HomeActivity.java').read_text()
for feature, cls in components.items():
    assert (java / (cls.replace('.', '/') + '.java')).is_file(), cls
    assert f'install("{feature}", switches' in dispatcher, feature
    assert f'{{"{feature}",' in home, feature
    assert f'new {cls}()' in dispatcher or (feature in ('notification_tap','hide_roaming') and f'new {cls.rsplit(".",1)[-1]}()' in dispatcher), cls

# Independent appearance stores, read by settings UI and hooks.
for package, store in [('navdotstyle', 'nav_icons_v2'), ('navbarmatch', 'nav_match_v2')]:
    for name in ['MainActivity.java', 'NavDotModule.java' if package == 'navdotstyle' else 'NavBarModule.java']:
        assert f'"{store}"' in (java / f'com/chet/{package}/{name}').read_text()
assert '"features_v2"' in dispatcher and '"features_v2"' in home
assert 'Application.class, "attach", Context.class' in dispatcher
assert 'Instrumentation.class, "callApplicationOnCreate", Application.class' in dispatcher
assert 'AndroidAppHelper.currentApplication()' in dispatcher
assert 'startup.run(key,' in dispatcher
assert 'catch (Throwable error)' in dispatcher

android = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(src / 'AndroidManifest.xml').getroot()
providers = [p.get(android + 'authorities') for p in manifest.iter('provider')]
assert len(providers) == len(set(providers)) == 4, providers
assert all(p.startswith('dev.chet.mypixelmodpack.') for p in providers)
activities = {p.get(android + 'name') for p in manifest.iter('activity')}
for name in re.findall(r'\{"\w+", "[^"]+", "([^"]+)"\}', home): assert name in activities, name
for file in (src / 'res').rglob('*.xml'): ET.parse(file)
assert (root / 'app/pack-development.jks').is_file()

if len(sys.argv) > 1:
    with zipfile.ZipFile(sys.argv[1]) as apk:
        assert apk.read('assets/xposed_init').decode().splitlines() == entry
        assert 'META-INF/xposed/java_init.list' not in apk.namelist()
assert manifest.find('application').get(android + 'name') == 'dev.chet.mypixelmodpack.UiApplication'
assert 'install("settings_entry", switches' in dispatcher
assert '"com.android.settings".equals(pkg)' in dispatcher
assert '"settings_entry"' in home
assert 'my_pixel_mod_pack_shortcut' in (java / 'dev/chet/mypixelmodpack/SettingsShortcutModule.java').read_text()
print('Verified single legacy dispatcher, thirteen components, optional Settings shortcut, UI, XML and independent providers')

pack_provider = next(p for p in manifest.iter('provider') if p.get(android + 'authorities') == 'dev.chet.mypixelmodpack.settings.v2')
assert pack_provider.get(android + 'grantUriPermissions') == 'true'
assert 'takePersistableUriPermission' in (java / 'dev/chet/mypixelmodpack/PackRuntime.java').read_text()
assert 'Refresh app access' in home and 'access_diagnostics_v2' in home
assert 'ProviderVisibility.refresh' in (java / 'dev/chet/mypixelmodpack/AccessRefresh.java').read_text()
assert 'module_enabled=' in home and 'blacklist=' in home
print('Verified preserved 2.0.2 provider-access fix and diagnostics in refreshed UI')

permissions = {p.get(android + 'name') for p in manifest.iter('uses-permission')}
assert {'android.permission.KILL_BACKGROUND_PROCESSES', 'android.permission.EXPAND_STATUS_BAR'} <= permissions
assert 'charging_animation' in (java / 'dev/chet/batterygradient/SettingsProvider.java').read_text()
assert 'new AnimatedBatteryView' in (java / 'dev/chet/batterygradient/BatteryModule.java').read_text()
assert 'chromepie_v1' in (java / 'dev/chet/mypixelmodpack/PackSettingsProvider.java').read_text()
print('Verified complete 3.10.2 sources, dependencies, permissions and charging animation')

assert "android.permission.RECEIVE_BOOT_COMPLETED" in permissions
receiver = next(p for p in manifest.iter("receiver") if p.get(android + "name") == "dev.chet.mypixelmodpack.AccessRefreshReceiver")
assert receiver.get(android + "exported") == "false"
assert "reportSettingsUnavailable(error)" in dispatcher
print("Verified automatic access-refresh receiver and unavailable-settings diagnostic path")

auto_receiver = next(p for p in manifest.iter("receiver") if p.get(android + "name") == "dev.chet.speakercontrol.AutoSpeakerReceiver")
assert auto_receiver.get(android + "exported") == "true"
assert "Protocol.TOKEN.equals" in (java / "dev/chet/speakercontrol/AutoSpeakerReceiver.java").read_text()
assert "Search Pack features" in home
print("Verified Auto speaker receiver and searchable category home UI")
