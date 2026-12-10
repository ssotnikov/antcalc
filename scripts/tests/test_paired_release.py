import json
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import build_release as release
import prepare_release as prepare


class PairedReleaseTest(unittest.TestCase):
    def setUp(self):
        self.addCleanup((temporary := tempfile.TemporaryDirectory()).cleanup)
        self.root = Path(temporary.name)
        self.source = "a" * 40
        self.direct = self.root / "direct"
        self.rustore = self.root / "rustore"
        shared = dict(versionName="2.16.0", versionCode=171, package=release.PACKAGE,
                      source_commit=self.source, certificate_sha256="b" * 64, signature_verification="passed")
        for folder, channel, data in (
            (self.direct, release.DIRECT_CHANNEL, b"direct"),
            (self.rustore, release.RUSTORE_CHANNEL, b"rustore"),
        ):
            folder.mkdir()
            apk = folder / "antcalc.apk"
            apk.write_bytes(data)
            self.write(folder, dict(shared, channel=channel, sha256=release.sha256(apk),
                                    intended_tag=release.release_tag(shared["versionName"], channel)))

    def write(self, folder, report):
        (folder / "release-manifest.json").write_text(json.dumps(report), encoding="utf-8")

    def verify(self):
        expected = {}
        for folder in (self.direct, self.rustore):
            manifest = json.loads((folder / "release-manifest.json").read_text(encoding="utf-8"))
            expected[folder] = {k: v for k, v in manifest.items() if k not in ("source_commit", "intended_tag")}
        def inspect(apk, project, sdk, *, signed, channel, allow_prerelease):
            actual = dict(expected[apk.parent], sha256=release.sha256(apk), channel=channel)
            return actual
        with patch.object(release, "inspect_apk", side_effect=inspect), patch.object(release, "run", return_value=self.source):
            return release.verify_pair(self.root, self.root, self.direct, self.rustore)

    def test_equal_pair_and_inconsistent_origin(self):
        pair = self.verify()
        original = pair[release.RUSTORE_CHANNEL]
        for field, invalid in (("source_commit", "d" * 40), ("versionCode", 172), ("package", "other"),
                               ("certificate_sha256", "c" * 64), ("channel", release.STORE_CHANNEL),
                               ("versionName", "2.16.1"), ("sha256", "0" * 64)):
            with self.subTest(field=field):
                self.write(self.rustore, dict(original, **{field: invalid}))
                with self.assertRaises(ValueError):
                    self.verify()

    def test_rustore_permissions_and_placement_of_sdk(self):
        xml = f'  E: meta-data\n    A: android:name="{release.CHANNEL_METADATA}"\n    A: android:value="rustore"\n'
        release.verify_channel(xml, release.RUSTORE_PERMISSIONS, release.RUSTORE_CHANNEL)
        with self.assertRaises(ValueError):
            release.verify_channel(xml, release.RUSTORE_PERMISSIONS | release.DIRECT_PERMISSIONS, release.RUSTORE_CHANNEL)
        with self.assertRaises(ValueError):
            release.verify_channel(xml, [], release.STORE_CHANNEL)
        with ZipFile(self.rustore / "antcalc.apk", "w") as archive:
            archive.writestr("classes2.dex", b"Lru/rustore/sdk/appupdate/manager/RuStoreAppUpdateManager;")
        release.verify_rustore_sdk(self.rustore / "antcalc.apk", release.RUSTORE_CHANNEL)
        with self.assertRaises(ValueError):
            release.verify_rustore_sdk(self.rustore / "antcalc.apk", release.DIRECT_CHANNEL)

    def test_only_same_rustore_source_can_share_the_direct_number(self):
        baseline = dict(package=release.PACKAGE, certificate_sha256="b" * 64, versionName="0.14.0",
                        versionCode=16, sha256=prepare.BASELINE_HASH, intended_tag=prepare.BASELINE_TAG)
        peer = self.verify()[release.RUSTORE_CHANNEL]
        prepare.validate_history("2.16.0", 171, [baseline, peer], "b" * 64, self.source)
        for different in (dict(peer, source_commit="d" * 40), dict(peer, versionCode=170)):
            with self.assertRaises(ValueError):
                prepare.validate_history("2.16.0", 171, [baseline, different], "b" * 64, self.source)

    def test_gradle_has_one_static_version(self):
        source = 'versionName = "2.16.0"\nversionCode = 171\n'
        self.assertEqual(("2.16.0", 171), release.parse_gradle_version(source))
        with self.assertRaises(ValueError):
            release.parse_gradle_version(source + "versionCode = 172\n")
        preview = source.replace("2.16.0", "2.16.0-alpha.1")
        self.assertEqual(("2.16.0-alpha.1", 171), release.parse_gradle_version(preview, allow_prerelease=True))
        with self.assertRaises(ValueError):
            release.parse_gradle_version(preview)
