"""Build, inspect, and sign the selected APK distribution channel."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
PACKAGE = "local.antenna.calculator"
TOOLS_VERSION = "36.0.0"
STORE_CHANNEL = "store"
DIRECT_CHANNEL = "github-direct"
RUSTORE_CHANNEL = "rustore"
CHANNELS = (STORE_CHANNEL, DIRECT_CHANNEL, RUSTORE_CHANNEL)
FLAVORS = {STORE_CHANNEL: "", DIRECT_CHANNEL: "githubDirect", RUSTORE_CHANNEL: "rustore"}
CHANNEL_METADATA = PACKAGE + ".UPDATE_CHANNEL"
DIRECT_PERMISSIONS = {"android.permission.INTERNET", "android.permission.REQUEST_INSTALL_PACKAGES"}
RUSTORE_PERMISSIONS = {
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.RECEIVE_BOOT_COMPLETED",
}


def run(command, *, cwd=None, capture=False, env=None):
    result = subprocess.run([str(x) for x in command], cwd=cwd, env=env,
                            text=True, encoding="utf-8", errors="replace",
                            stdout=subprocess.PIPE if capture else None,
                            stderr=subprocess.STDOUT if capture else None)
    if result.returncode:
        # Commands contain environment variable names, never password values.
        raise RuntimeError("Release command failed: " + str(command[0]) +
                           ("\n" + result.stdout[-6000:] if capture and result.stdout else ""))
    return result.stdout or ""


def sha256(path):
    digest = hashlib.sha256()
    with Path(path).open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def version(project, *, allow_prerelease=False):
    return parse_gradle_version((project / "app/build.gradle.kts").read_text(encoding="utf-8"),
                                allow_prerelease=allow_prerelease)


def parse_gradle_version(text, *, allow_prerelease=False):
    text = text.removeprefix("\ufeff")
    names = re.findall(r"^\s*versionName\s*=\s*(.+)$", text, re.M)
    codes = re.findall(r"^\s*versionCode\s*=\s*(.+)$", text, re.M)
    if len(names) != 1 or len(codes) != 1:
        raise ValueError("Expected one shared versionName and versionCode in Gradle")
    match = re.fullmatch(r'"((?:0|[1-9][0-9]*)(?:\.(?:0|[1-9][0-9]*)){2})(?:-([0-9A-Za-z.-]+))?"',
                         names[0].strip())
    code = codes[0].strip()
    if not match or not re.fullmatch(r"[1-9][0-9]*", code):
        raise ValueError("Release requires static SemVer and positive Android versionCode literals")
    suffix = match[2]
    if suffix and (not allow_prerelease or any(
        not part or part.isdigit() and len(part) > 1 and part.startswith("0") for part in suffix.split(".")
    )):
        raise ValueError("Use a stable version for publication or enable a valid local prerelease")
    return names[0].strip()[1:-1], int(code)


def sdk_tools(sdk):
    folder = sdk / "build-tools" / TOOLS_VERSION
    suffix = ".exe" if os.name == "nt" else ""
    aapt = folder / ("aapt" + suffix)
    signer = folder / "lib/apksigner.jar"
    java_home = os.environ.get("JAVA_HOME")
    if not java_home:
        raise ValueError("JAVA_HOME must point to JDK 21")
    java = Path(java_home) / "bin" / ("java" + suffix)
    for file in (java, aapt, signer):
        if not file.is_file():
            raise ValueError("Required release tool is missing: " + str(file))
    return java, aapt, signer


def signing_policy(project):
    policy = json.loads((project / "distribution/signing.json").read_text(encoding="utf-8"))
    if policy.get("schema") != 1 or not re.fullmatch(r"[a-f0-9]{64}", policy.get("certificate_sha256", "")):
        raise ValueError("Invalid production signing policy")
    return policy


def release_tag(version_name, channel):
    prefix = "" if channel == STORE_CHANNEL else f"{channel}-"
    return f"{prefix}v{version_name}"


def verify_channel(xml, permissions, channel):
    if channel not in CHANNELS:
        raise ValueError("Unsupported distribution channel")
    allowed = {PACKAGE + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"}
    if channel == DIRECT_CHANNEL:
        allowed |= DIRECT_PERMISSIONS | {"android.permission.ACCESS_NETWORK_STATE"}
        if not DIRECT_PERMISSIONS.issubset(permissions):
            raise ValueError("Missing direct update permissions")
    if channel == RUSTORE_CHANNEL:
        allowed |= RUSTORE_PERMISSIONS
    if set(permissions) - allowed:
        raise ValueError("Unexpected release permission")
    marker = f'"{CHANNEL_METADATA}"'
    if channel == STORE_CHANNEL:
        if marker in xml:
            raise ValueError("Update channel marker is forbidden in generic store APKs")
        return

    metadata = re.findall(r"(?m)^ +E: meta-data[^\n]*\n((?: +A:[^\n]*\n?)*)", xml)
    channel_entries = [entry for entry in metadata if f'="{CHANNEL_METADATA}"' in entry]
    if (len(channel_entries) != 1
            or not re.search(r'android:value(?:\([^)]*\))?="' + channel + '"', channel_entries[0])):
        raise ValueError(f"Missing or invalid {channel} update channel marker")


def verify_rustore_sdk(apk, channel):
    marker = b"Lru/rustore/sdk/appupdate/manager/RuStoreAppUpdateManager;"
    with zipfile.ZipFile(apk) as archive:
        present = any(marker in archive.read(name) for name in archive.namelist()
                      if re.fullmatch(r"classes\d*\.dex", name))
    if present != (channel == RUSTORE_CHANNEL):
        raise ValueError(f"Unexpected RuStore AppUpdate SDK presence in {channel} APK")


def inspect_apk(apk, project, sdk, *, signed, channel=STORE_CHANNEL, allow_prerelease=False):
    java, aapt, signer = sdk_tools(sdk)
    name, code = version(project, allow_prerelease=allow_prerelease)
    badging = run([aapt, "dump", "badging", apk], capture=True)
    package = re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging)
    if not package or (package[1], int(package[2]), package[3]) != (PACKAGE, code, name):
        raise ValueError("APK identity/version differs from source")
    xml = run([aapt, "dump", "xmltree", apk, "AndroidManifest.xml"], capture=True)
    if re.search(r"android:debuggable[^\n]*(?:0xffffffff|=\"true\")", xml):
        raise ValueError("A debuggable APK cannot be published")
    for attribute in ("allowBackup", "usesCleartextTraffic"):
        if not re.search(r"android:" + attribute + r"[^\n]*(?:0x0\b|=\"false\")", xml):
            raise ValueError("Required manifest protection missing: " + attribute)
    permissions = re.findall(r"^uses-permission(?:-sdk-\d+)?: name='([^']+)'", badging, re.M)
    verify_channel(xml, permissions, channel)
    verify_rustore_sdk(apk, channel)
    report = dict(package=PACKAGE, versionName=name, versionCode=code, sha256=sha256(apk),
                  bytes=Path(apk).stat().st_size, debuggable=False, allowBackup=False,
                  usesCleartextTraffic=False, permissions=permissions)
    if channel == RUSTORE_CHANNEL:
        report["channel"] = RUSTORE_CHANNEL
    if channel == DIRECT_CHANNEL:
        minimum = re.search(r"^sdkVersion:'([1-9][0-9]*)'$", badging, re.M)
        if not minimum:
            raise ValueError("Direct APK requires a numeric minimum Android SDK")
        report.update(channel=DIRECT_CHANNEL, minSdk=int(minimum[1]))
    if signed:
        output = run([java, "-jar", signer, "verify", "--verbose", "--print-certs", apk], capture=True)
        certificates = re.findall(r"certificate SHA-256 digest:\s*([a-fA-F0-9]{64})", output)
        expected = signing_policy(project)["certificate_sha256"]
        if certificates != [expected]:
            raise ValueError("APK is not signed by the approved production certificate")
        report["certificate_sha256"] = expected
        report["signature_verification"] = "passed"
    return report


def build(args, *, allow_prerelease=False):
    env = os.environ.copy()
    env.update(ANDROID_HOME=str(args.sdk), ANDROID_SDK_ROOT=str(args.sdk),
               GRADLE_OPTS="-Dorg.gradle.jvmargs=-Xmx2048m -Dorg.gradle.workers.max=1")
    wrapper = args.project / ("gradlew.bat" if os.name == "nt" else "gradlew")
    flavor = FLAVORS[args.channel]
    variant = flavor[:1].upper() + flavor[1:]
    command = [wrapper, "--stacktrace", "--no-daemon", "--no-build-cache", "--no-configuration-cache",
               f"-PdistributionChannel={args.channel}", "-Pkotlin.incremental=false", ":calculator-core:test",
               f":app:test{variant}DebugUnitTest", f":app:assemble{variant}Release", f":app:lint{variant}Release",
               ":app:writeReleaseDependencyInventory", "--console", "plain"]
    run(command, cwd=args.project, env=env)
    apk_folder = f"{flavor}/release" if flavor else "release"
    apk = args.project / "app/build/outputs/apk" / apk_folder / "antcalc.apk"
    report = inspect_apk(apk, args.project, args.sdk, signed=False, channel=args.channel,
                         allow_prerelease=allow_prerelease)
    source = subprocess.run(["git", "rev-parse", "HEAD"], cwd=args.project, capture_output=True, text=True)
    clean = source.returncode == 0 and not run(
        ["git", "status", "--porcelain"], cwd=args.project, capture=True,
    ).strip()
    report["source_commit"] = source.stdout.strip() if clean else None
    args.output.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(apk, args.output / "antcalc.apk")
    (args.output / "unsigned-manifest.json").write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")


def direct_update_manifest(report):
    if report["channel"] != DIRECT_CHANNEL or report["signature_verification"] != "passed":
        raise ValueError("Update metadata requires a verified signed direct APK")
    return dict(schemaVersion=1, channel=DIRECT_CHANNEL, tag=report["intended_tag"],
                packageName=report["package"], versionName=report["versionName"],
                versionCode=report["versionCode"], minSdk=report["minSdk"],
                apk=dict(name="antcalc.apk", size=report["bytes"], sha256=report["sha256"]))


def direct_update_notes(project, version_code):
    root = project / "fastlane/metadata/android"
    notes = {}
    for language, folder in (("ru", "ru"), ("en", "en-US")):
        path = root / folder / "changelogs" / f"{version_code}.txt"
        text = path.read_text(encoding="utf-8").strip()
        if not 1 <= len(text.encode("utf-16-le")) // 2 <= 4000:
            raise ValueError(f"Empty or oversized update notes: {path}")
        notes[language] = text
    return notes


def sign(args, *, allow_prerelease=False):
    policy = signing_policy(args.project)
    keystore = os.environ.get("ANTCALC_RELEASE_KEYSTORE")
    if not keystore or not Path(keystore).is_file() or not os.environ.get("ANTCALC_STORE_PASSWORD"):
        raise ValueError("Production keystore and ANTCALC_STORE_PASSWORD are required; debug signing is never a fallback")
    if run(["git", "status", "--porcelain"], cwd=args.project, capture=True).strip():
        raise ValueError("Sign only a clean source checkout")
    commit = run(["git", "rev-parse", "HEAD"], cwd=args.project, capture=True).strip()
    origin = json.loads((args.unsigned.parent / "unsigned-manifest.json").read_text(encoding="utf-8"))
    if origin.get("source_commit") != commit or origin.get("sha256") != sha256(args.unsigned):
        raise ValueError("Unsigned artifact is not bound to this clean source commit")
    if origin.get("channel", STORE_CHANNEL) != args.channel:
        raise ValueError("Unsigned APK channel differs from signing request")
    unsigned = inspect_apk(args.unsigned, args.project, args.sdk, signed=False, channel=args.channel,
                           allow_prerelease=allow_prerelease)
    notes = direct_update_notes(args.project, unsigned["versionCode"]) if args.channel == DIRECT_CHANNEL else None
    java, _, signer = sdk_tools(args.sdk)
    keytool = java.parent / ("keytool.exe" if os.name == "nt" else "keytool")
    certificate = subprocess.run([str(keytool), "-exportcert", "-keystore", keystore,
                                  "-alias", policy["alias"], "-storepass:env", "ANTCALC_STORE_PASSWORD"], capture_output=True)
    if certificate.returncode or hashlib.sha256(certificate.stdout).hexdigest() != policy["certificate_sha256"]:
        raise ValueError("Keystore does not contain the approved production certificate")
    unsigned_check = subprocess.run([str(java), "-jar", str(signer), "verify", str(args.unsigned)], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    if unsigned_check.returncode == 0:
        raise ValueError("Input must be unsigned, not a signed or debug APK")
    args.output.mkdir(parents=True, exist_ok=True)
    output = args.output / "antcalc.apk"
    if output.exists():
        raise ValueError("Signed artifacts are immutable; choose a fresh output directory")
    run([java, "-jar", signer, "sign", "--ks", keystore, "--ks-key-alias", policy["alias"],
         "--ks-pass", "env:ANTCALC_STORE_PASSWORD", "--key-pass", "env:ANTCALC_STORE_PASSWORD",
         "--alignment-preserved", "true",
         "--v1-signing-enabled", "true", "--v2-signing-enabled", "true", "--v3-signing-enabled", "true",
         "--v4-signing-enabled", "false", "--out", output, args.unsigned])
    report = inspect_apk(output, args.project, args.sdk, signed=True, channel=args.channel,
                         allow_prerelease=allow_prerelease)
    signing_model = {
        STORE_CHANNEL: "shared developer key; F-Droid requires reproducible verification",
        DIRECT_CHANNEL: "developer key; GitHub direct distribution",
        RUSTORE_CHANNEL: "developer key; RuStore distribution",
    }[args.channel]
    report.update(source_commit=commit, intended_tag=release_tag(report["versionName"], args.channel),
                  unsigned_sha256=sha256(args.unsigned), build_tools=TOOLS_VERSION,
                  signing_model=signing_model)
    (args.output / "release-manifest.json").write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    if args.channel == DIRECT_CHANNEL:
        update = direct_update_manifest(report)
        update["notes"] = notes
        (args.output / "update-manifest.json").write_text(json.dumps(update, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report))


def verify_signed_release(project, sdk, folder, channel, *, allow_prerelease=False):
    manifest_path = folder / "release-manifest.json"
    apk = folder / "antcalc.apk"
    if any(not entry.is_file() or entry.is_symlink() for entry in (manifest_path, apk)):
        raise ValueError(f"{channel} bundle is incomplete")
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    actual = inspect_apk(apk, project, sdk, signed=True, channel=channel, allow_prerelease=allow_prerelease)
    for field, value in actual.items():
        if manifest.get(field) != value or type(manifest[field]) is not type(value):
            raise ValueError(f"{channel} manifest does not match APK field {field}")
    if not re.fullmatch(r"[a-f0-9]{40}", manifest.get("source_commit") or ""):
        raise ValueError(f"Missing source commit in {channel} manifest")
    if manifest.get("intended_tag") != release_tag(actual["versionName"], channel):
        raise ValueError(f"Incorrect tag in {channel} manifest")
    return manifest


def verify_pair(project, sdk, direct_folder, rustore_folder, *, allow_prerelease=False):
    direct = verify_signed_release(project, sdk, direct_folder, DIRECT_CHANNEL, allow_prerelease=allow_prerelease)
    rustore = verify_signed_release(project, sdk, rustore_folder, RUSTORE_CHANNEL, allow_prerelease=allow_prerelease)
    for field in ("versionName", "versionCode", "package", "certificate_sha256", "source_commit"):
        if direct[field] != rustore[field]:
            raise ValueError(f"APK pair differs in {field}")
    source_commit = run(["git", "rev-parse", "HEAD"], cwd=project, capture=True).strip()
    if direct["source_commit"] != source_commit:
        raise ValueError("APK pair does not match this source checkout")
    if direct["sha256"] == rustore["sha256"]:
        raise ValueError("APK pair must contain two different APKs")
    return {DIRECT_CHANNEL: direct, RUSTORE_CHANNEL: rustore}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="command", required=True)
    for name in ("build", "sign", "verify", "verify-pair"):
        p = sub.add_parser(name)
        p.add_argument("--project", type=Path, default=ROOT)
        if name != "verify-pair":
            p.add_argument("--channel", choices=CHANNELS, default=STORE_CHANNEL)
        p.add_argument("--sdk", type=Path, default=Path(os.environ.get("ANDROID_HOME", "")))
        p.add_argument("--allow-prerelease", action="store_true", help="accept a local SemVer prerelease")
        if name == "build":
            p.add_argument("--output", type=Path, required=True)
        elif name == "sign":
            p.add_argument("--unsigned", type=Path, required=True)
            p.add_argument("--output", type=Path, required=True)
        elif name == "verify":
            p.add_argument("--apk", type=Path, required=True)
        else:
            p.add_argument("--direct-folder", type=Path, required=True)
            p.add_argument("--rustore-folder", type=Path, required=True)
    args = parser.parse_args()
    args.project = args.project.resolve(); args.sdk = args.sdk.resolve()
    if args.command == "build": build(args, allow_prerelease=args.allow_prerelease)
    elif args.command == "sign": sign(args, allow_prerelease=args.allow_prerelease)
    elif args.command == "verify-pair":
        pair = verify_pair(args.project, args.sdk, args.direct_folder, args.rustore_folder,
                           allow_prerelease=args.allow_prerelease)
        print(json.dumps(pair, indent=2))
    else:
        report = inspect_apk(args.apk, args.project, args.sdk, signed=True, channel=args.channel,
                             allow_prerelease=args.allow_prerelease)
        print(json.dumps(report, indent=2))


if __name__ == "__main__":
    try:
        main()
    except (ValueError, RuntimeError, OSError, zipfile.BadZipFile) as error:
        print(str(error), file=sys.stderr)
        sys.exit(1)
