# Сборка / Building

Нужны JDK 21, Android SDK platform 37 и Build Tools 36.0.0. Gradle 9.6.0
загружается wrapper с закреплённым SHA-256. Установите `JAVA_HOME` и `ANDROID_HOME`.
На Linux исходники и SDK должны находиться в Linux-файловой системе.

JDK 21, Android SDK platform 37 and Build Tools 36.0.0 are required. Set
`JAVA_HOME` and `ANDROID_HOME`. The wrapper pins Gradle 9.6.0 and its SHA-256.

Имя SDK-пакета для установки через sdkmanager — `platforms;android-37.0`
(не `platforms;android-37`). Настройка compileSdk в проекте остаётся 37.
The sdkmanager package is `platforms;android-37.0`; the project's compileSdk
remains 37.

Для OpenNEC установите пакеты Android SDK `ndk;28.2.13676358` и `cmake;3.22.1`.
Исходники ядра входят в репозиторий и собираются без загрузки библиотек во время сборки.

OpenNEC requires Android SDK packages `ndk;28.2.13676358` and `cmake;3.22.1`.
The engine source is included in the repository and builds without downloading native libraries.

## Маршруты сборки и выпуска / Build and release paths

| Цель / Goal | Команда и артефакты / Entry point and artifacts | Проверки / Checks |
| --- | --- | --- |
| Локальная установка / Local testing | `./build.ps1` → `artifacts/antcalc.apk` и / and `apk-metadata.json` | JVM, lint, debug signature. Android UI tests with `-ConnectedTests`. |
| Выпуск в GitHub / GitHub release | `gh workflow run release.yml` с / with `mode=prepare`, затем / then `mode=publish` → подписанный APK и материалы выпуска / signed APK and release evidence | CI для того же SHA, подпись, версия, контрольные суммы и отчёт независимой пересборки / CI for the same SHA, signature, version, hashes and independent rebuild report. |
| Поставка в магазины / Store delivery | RuStore — отдельный APK канала `rustore` для ручной загрузки. F-Droid использует исходники и APK канала `store`. / Upload the separate `rustore` APK manually. F-Droid uses source and the `store` APK. | Проверить подпись и канал APK. Для F-Droid отдельно подтвердить воспроизводимость. / Verify the APK signature and channel. Confirm reproducibility for F-Droid separately. |

Для выпуска, опубликованного из локальной production-сборки, фиксируйте
контрольную сумму, подпись и SHA исходников. Воспроизводимость указывайте
по отдельному отчёту независимой пересборки именно этого APK.

Кабельный каталог хранится в `app/src/main/res/raw/cable_catalog.json`.
Задача `:app:validateCableCatalog` выполняется при каждой сборке APK и проверяет
структуру, диапазоны, уникальность, допустимые символы и адреса источников.
Обновление каталога поставляется вместе с новой сборкой.

The offline cable catalog lives in `app/src/main/res/raw/cable_catalog.json`.
Every APK build runs `:app:validateCableCatalog` before packaging the resource.
The validator checks the schema, bounds, unique entries, plain text labels
and approved datasheet addresses.

For a release published from a local production build, record the hash,
signature and source SHA. Record reproducibility separately, based on an
independent rebuild report for that exact APK.

## CI / Непрерывная проверка

`.github/workflows/ci.yml` работает для push любой ветки и ручного запуска.
Он проверяет workflows и достижимую Git-историю на секреты, выполняет Python/JVM
тесты, проверяет fastlane-метаданные текущего versionCode, собирает unsigned
release и запускает Android Lint. Среда — Ubuntu 24.04, Python 3.13 и JDK 21;
SDK устанавливается явно. CI не использует локальные документы, production-ключ
или учётные данные магазинов и не публикует приложение.

The CI workflow handles branch pushes and manual runs. It checks workflow syntax
and reachable Git history for secrets, runs Python/JVM tests, validates fastlane
metadata for the source versionCode, builds an unsigned release and runs Android
Lint. It uses Ubuntu 24.04, Python 3.13 and JDK 21 with explicit SDK installation.
It needs no private documents, production signing key or store credentials.
CI does not publish the app.

Проверено 5 ноября 2026 года на commit `1c78984`:
[push CI, attempt 2](https://github.com/ssotnikov/antcalc/actions/runs/41968308986/attempts/2)
и [ручной CI](https://github.com/ssotnikov/antcalc/actions/runs/41968336525)
завершились успешно. Прошли 71 Python-тест и 172 JVM-теста; Android Lint:
0 ошибок, 12 предупреждений. Скачанные unsigned APK обоих запусков совпали
по SHA-256 с manifest и независимой локальной сборкой. Linux apksigcopier
подтвердил воспроизводимость опубликованного APK 0.14.0 из CI-сборки.
Это не подтверждение официальной сборки или включения в F-Droid.

Verified on 5 November 2026 at commit `1c78984`: both runs linked above passed,
including 71 Python tests and 172 JVM tests. Android Lint reported 0 errors and
12 warnings. Downloaded unsigned APKs matched their manifests and the independent
local build. Linux apksigcopier reproduced the published 0.14.0 APK from the CI
build. This does not establish an official F-Droid build or catalog inclusion.

Дополнительно 5 ноября 2026 года рецепт `v0.14.0` успешно выполнен локально
в файловой системе официального CI-образа F-Droid `buildserver-trixie`, digest
`sha256:1ea8bef1820bff06c2974e31b4fc4c79c364cd24231b86e71fa4b926797e0dac`.
Изолированный WSL-запуск `fdroid build --on-server` с очищенным окружением
прошёл source/APK scan, проверку воспроизводимости и разрешённого сертификата
без изменения исходников или рецепта. Production VM через `--server` и pipeline
сопровождающих ещё не проверены; включение в каталог и установка остаются открытыми.

On 5 November 2026, the v0.14.0 recipe also passed locally using the filesystem
of the official F-Droid `buildserver-trixie` CI image at the digest above.
The isolated WSL run used `fdroid build --on-server` with a clean environment.
Source/APK scanning, reproducibility and the allowed certificate check passed
without source or recipe changes. The production VM via `--server`, maintainer
pipeline, catalog inclusion and installation remain unverified.

Ручной запуск из default branch доступен через GitHub CLI:
Run it manually from the default branch with GitHub CLI:

```shell
gh workflow run ci.yml --repo ssotnikov/antcalc --ref main
gh run list --repo ssotnikov/antcalc --workflow ci.yml
```

Успешный запуск сохраняет `unsigned-<commit SHA>-<attempt>`: `antcalc.apk` и
`unsigned-manifest.json` с версией, SHA исходников и SHA-256 APK. Этот APK **не
подписан и не устанавливается**. Отдельный `reports-<commit SHA>-<attempt>`
содержит существующие отчёты тестов, lint и список runtime-зависимостей, в том
числе при ошибке сборки. Срок хранения — 14 дней. Имена артефактов и статусы
доступны на странице запуска. Подпись и доставка в магазины — отдельные этапы.

A successful run uploads `unsigned-<commit SHA>-<attempt>` with `antcalc.apk`
and `unsigned-manifest.json` (version, source SHA and APK SHA-256). This APK is
**unsigned and cannot be installed**. A separate `reports-<commit SHA>-<attempt>`
contains available test/lint reports and the runtime dependency inventory, also
after build failures. Artifacts expire after 14 days. Signing and store delivery
are separate steps.

Actions закреплены полными SHA, gitleaks/actionlint — версиями и SHA-256 архивов.
Gitleaks скрывает найденные значения; `.gitleaks.toml` допускает только точный
публичный fingerprint сертификата. При обновлении инструментов перепроверьте
официальные SHA/контрольные суммы и запустите actionlint. Значения секретов
нельзя добавлять в исключения ради прохождения проверки.
Проверку shell-команд выполняйте с доступным ShellCheck: actionlint в Windows
без этого инструмента не повторяет все проверки Linux CI.

Actions use full commit SHA pins; gitleaks/actionlint archives use version and
SHA-256 pins. Gitleaks redacts findings; its config permits only the exact public
certificate fingerprint. Check upstream pins and run actionlint when updating
tools. Do not allowlist actual secrets to make a scan pass.
Use actionlint with ShellCheck available. A Windows run without ShellCheck does
not cover every shell check performed by Linux CI.

## Подготовка выпуска / Release preparation

`.github/workflows/release.yml` готовит и публикует GitHub Direct по ручному запуску из `main`.
Входы: полный `source_sha`, уже записанная в исходниках `expected_version` и
`mode=prepare`. Команда не меняет версию. SHA должен принадлежать истории main;
версия и versionCode должны превышать все опубликованные production-выпуски.
История читается через gh вместе с `release-manifest.json`; отсутствие истории
или manifest блокирует операцию. Начальная точка — проверенный v0.14.0/code 16.

The GitHub Direct workflow runs on manual dispatch from `main`. Inputs are the
full `source_sha`, the `expected_version` already committed in that source, and
`mode=prepare`. It does not change versions. The commit must belong to main;
both version and versionCode must exceed every published production release.
It reads GitHub release manifests through gh and fails closed if history or a
manifest is unavailable. The verified baseline is v0.14.0/code 16.

Перед активацией владелец отдельно настраивает Environment `production-signing`
только для ветки `main`. В нём нужны два environment secrets:

- `ANTCALC_KEYSTORE_BASE64`: Base64 существующего production PKCS#12; это
  кодирование для передачи, не шифрование. Новый ключ создавать нельзя.
- `ANTCALC_STORE_PASSWORD`: пароль этого хранилища, отдельным секретом.

Before activation, the owner separately configures a `production-signing`
environment restricted to `main`, with the two secrets above. Use the existing
production PKCS#12 and its password. Base64 is transport encoding, not encryption.
Do not send either value in chat or commit it. A Windows DPAPI password file is
not portable to a Linux runner. Preserve the independent encrypted key backup.
Environment protection and real access restrictions must be verified during
activation; workflow files alone do not configure repository settings.

Окружение `production-signing` ранее настроено для ветки `main`.
Обычный CI не получает доступ к нему. Для новой схемы выпуска нужны облачные
прогоны `prepare` и `publish` на согласованной версии GitHub Direct.

The `production-signing` environment was previously configured for `main`.
Ordinary CI cannot access it. The revised workflow still requires cloud
`prepare` and `publish` runs for an agreed GitHub Direct version.

Сборка и подпись выполняются на разных временных runners. Сборка не получает
секретов. Подпись скачивает artifact по ID из задачи сборки текущего run,
сверяет SHA/version/hash, run ID/attempt и публичную политику сертификата.
Сценарии подписи берутся из commit доверенного workflow; код кандидата в задаче
подписи не запускается. Файл ключа создаётся временно, удаляется после операции
и не загружается в артефакты. При ошибке нет перехода на debug-подпись.

Build and signing use separate temporary runners. The build receives no secrets.
Signing downloads the exact artifact ID produced by this run and checks the
source SHA, version, APK hash, run ID/attempt and public certificate policy.
Signing tools come from the trusted workflow commit; candidate build code is not
executed in the signing job. The temporary key is deleted after signing and is
never uploaded. Missing or incorrect credentials fail without a debug fallback.

Промежуточный результат — `release-prepared-<run ID>-<attempt>` с подписанным APK
и `publication_ready=false`. Затем отдельный Linux runner делает чистую пересборку
без кэша, проверяет подпись и сравнивает APK через apksigcopier 1.1.1. Только после
успеха создаётся `release-ready-<run ID>-<attempt>`: `antcalc.apk`,
`release-manifest.json`, `update-manifest.json`, `reproducibility.json`,
`release-notes.md` и `SHA256SUMS`. Манифест автообновления содержит заметки RU/EN.
Его manifest содержит `publication_ready=true`; срок хранения — 14 дней.
Сравнение выполняется на Linux: результат не подменяет официальную сборку F-Droid.
В режиме prepare теги, GitHub Releases и записи магазинов не создаются.

The intermediate signed candidate has `publication_ready=false`. A separate
Linux runner performs a clean rebuild without caches and verifies signature
reproduction using apksigcopier 1.1.1. Only after success does it upload
`release-ready-<run ID>-<attempt>` with the APK, release manifest, reproduction
report, bilingual notes, update manifest and SHA256SUMS. This manifest has `publication_ready=true`;
artifacts expire after 14 days. Comparison runs on Linux and does not replace the
official F-Droid build. Prepare creates no tags, Releases or store entries.

После отправки workflow и отдельной настройки secrets можно запустить его:
After committing the workflow to main and configuring secrets separately:

```shell
gh workflow run release.yml --repo ssotnikov/antcalc --ref main -f source_sha=FULL_COMMIT_SHA -f expected_version=MAJOR.MINOR.PATCH -f mode=prepare
```

Это пример с заполнителями: замените SHA и версию на согласованный новый выпуск.
This example uses placeholders; supply the agreed new source SHA and version.

## Публикация GitHub Direct / GitHub Direct publication

После успешного prepare отдельно запускается `mode=publish` с теми же SHA/версией
и идентификатором/номером попытки подготовки:
After successful preparation, explicitly publish the same source and version:

```shell
gh workflow run release.yml --repo ssotnikov/antcalc --ref main -f source_sha=FULL_COMMIT_SHA -f expected_version=MAJOR.MINOR.PATCH -f mode=publish -f prepared_run_id=PREPARATION_RUN_ID -f prepared_run_attempt=1
```

Publish проверяет upstream/main, статус и workflow подготовки, выбирает точный
неистёкший `release-ready` artifact и проверяет все hash, подпись, версию и
происхождение. Для SHA исходников обязателен успешный запуск `ci.yml`.
Ключ подписи не используется; APK не пересобирается. Только publish job имеет
contents: write. Режим недоступен через push и не создаёт коммитов версии.

Publish validates the successful upstream main preparation run, downloads its
exact unexpired artifact and verifies all hashes, signature, version and provenance.
A successful ci.yml run for the exact source SHA is required. It never rebuilds
or resigns the APK and needs no signing secrets. Only the publish job has contents:
write. Push events cannot publish a release; versions are never auto-committed.

Порядок: создать/проверить тег `github-direct-vMAJOR.MINOR.PATCH` → создать/проверить черновик →
догрузить отсутствующие файлы → скачать и побайтно проверить все assets → открыть
Release как Latest. Существующий тег на другом SHA, отличающийся файл, описание или неполный
публичный Release блокируют операцию. `--clobber`, перезапись тегов и автоматическое
удаление черновиков запрещены. Повтор для полностью совпадающего публичного выпуска
завершается без изменений.

The workflow verifies or creates the `github-direct-vMAJOR.MINOR.PATCH` tag and draft,
uploads missing assets, verifies their bytes, then publishes the draft as Latest. A conflicting
tag, asset or description blocks publication. An incomplete public release is
never modified. There is no clobber, tag rewriting or automatic draft deletion.
Repeating publication of an identical public release makes no changes.

После сетевого сбоя повторите publish с прежними prepared_run_id/attempt: сначала
будет проверено состояние сервера. Не запускайте prepare повторно ради доставки.
Если artifact истёк или черновик конфликтует, операция остановится: сохраните
исходный bundle и разберите конфликт отдельно; автоматической замены не будет.
Исправление уже опубликованного APK требует нового выпуска и versionCode.

After a network failure, repeat publish with the original preparation run/attempt;
it first inspects server state. Do not rebuild merely to retry delivery. Expired
artifacts or conflicting drafts require explicit recovery using the original
bundle; they are never silently replaced. Fixing a public APK requires a new
release and versionCode. GitHub publication does not imply store publication.

Если после загрузки файлов publish остановился, запрос релиза через REST по тегу может вернуть 404 для черновика. Найдите точный тег в списке релизов под учетной записью владельца и проверьте черновик по его идентификатору. Сверьте тег с исходным SHA, описание и все шесть файлов с исходным комплектом prepare. Скачивайте закрытые файлы по идентификаторам. При полном совпадении откройте допущенный черновик как Latest, затем скачайте публичные файлы и проверьте манифест по адресу автообновления Latest. См. [выпуск 2.8.2](https://github.com/ssotnikov/antcalc/releases/tag/github-direct-v2.8.2).

The REST lookup by tag can return 404 for a draft after publish has uploaded the files. Find the exact tag in the release list while authenticated as the repository owner, then inspect the draft by ID. Verify the tag against the source SHA, the release body, and all six assets against the original prepare bundle. Download draft assets by ID. If every check passes and publication is authorized, publish the existing draft as Latest, then download its public assets and check the Latest update-manifest URL.

## Наблюдение F-Droid / F-Droid observation

Для опубликованного GitHub выпуска подготовлен отдельный read-only workflow:
A separate read-only workflow checks a published GitHub release:

```shell
gh workflow run fdroid-status.yml --repo ssotnikov/antcalc --ref main -f version_name=MAJOR.MINOR.PATCH
```

Он получает исходники выбранного тега, скачивает публичные APK и manifest через
gh с заголовком `Authorization: anonymous` без учётных данных, сверяет package/version/source SHA/hash и
production-сертификат. Затем отдельно читает metadata в официальном fdroiddata и
API каталога. Результат — `fdroid-observation-<run ID>-<attempt>/fdroid-status.json`,
срок хранения 14 дней, и краткий статус в summary. Производственный ключ не нужен.

It inspects the selected source tag, downloads the public APK and manifest through
gh with a credential-free `Authorization: anonymous` header, and checks package, version, source SHA,
hash and production certificate. It then separately observes official fdroiddata
metadata and the catalog API. A JSON report is retained for 14 days and the state
appears in the run summary. No production signing key is required.

| State | Значение / Meaning |
|---|---|
| `blocked-upstream` | Публичный APK недоступен или не прошёл проверку / Public upstream unavailable or invalid |
| `awaiting-inclusion` | Рецепт и запись каталога отсутствуют / Recipe and catalog entry not present |
| `awaiting-build-or-index` | Ожидается обработка версии / Waiting for build or index update |
| `catalog-available` | Точная версия видна в API каталога / Exact version advertised by the catalog API |
| `requested-version-not-listed` | Запрошенной версии нет, есть более новая / Requested version absent, newer version listed |
| `unknown` | Ошибка доступа, сети или формата / Access, network or response-format problem |

Успешный запуск проверки означает, что отчёт сформирован. Он не означает
успешную доставку: смотрите поле state. HTTP 401/403/429/5xx и HTML вместо данных
не считаются отсутствием приложения. Видимость версии в API не заменяет проверку
подписанного индекса, сертификата каталожного APK и установки на телефоне.

A successful observation run means that a report was produced, not that delivery
succeeded: inspect its state. Authentication errors, rate limits, server failures
and HTML responses are not treated as absence. API visibility does not replace
verification of the signed index, catalog APK certificate and installation.

Проверка не создаёт fork, ветки, MR/PR или комментарии F-Droid. Если сопровождающий
запросил изменение recipe, сначала исправьте и проверьте его локально. Временная
ошибка загрузки статуса не требует нового тега или замены ключа. Перед повторной
подачей получите отдельную авторизацию владельца и проверьте существующую заявку
4736, чтобы не создавать дубликат.

This workflow creates no fork, branch, MR/PR or F-Droid comment. Apply requested
recipe fixes locally and verify them first. A transient observation failure needs
neither a new tag nor a signing-key change. External submissions require separate
owner authorization; check existing RFP 4736 before creating anything new.

Для локального lint используйте актуальный список категорий из
`fdroiddata/config/categories.yml`; встроенный список fdroidserver может быть
устаревшим. `Calculator` присутствует в официальном списке. Рецепт сохраняет
`AutoUpdateMode: Version`, tag-based detection, версионированный Binaries URL и
`AllowedAPKSigningKeys` существующего production-сертификата.

Use the current official fdroiddata categories when running recipe lint locally;
the tool's fallback list may be outdated. Calculator is an official category.
Keep versioned Binaries, tag-based updates and the approved developer certificate.
F-Droid maintainers control recipe acceptance, builds and catalog publication.

## Ручная публикация в RuStore / Manual RuStore publication

Подготовьте оба подписанных APK из одного чистого коммита, используя общие
`versionName` и `versionCode` из `app/build.gradle.kts`. В режиме `prepare`
workflow выпуска сохраняет APK RuStore и его манифест в подпапке `rustore/`
проверенного комплекта. Для локальной подготовки используйте те же каналы
сборки и подписи. Проверка пары обязательна перед ручной загрузкой APK RuStore.

Prepare both signed APKs from a single clean commit with the shared
`versionName` and `versionCode` in `app/build.gradle.kts`. The release workflow
in `prepare` mode places the RuStore APK and its manifest in the verified
bundle's `rustore/` subdirectory. Use the same build and signing channels for
local preparation. Verify the pair before uploading the RuStore APK.

```powershell
python scripts/build_release.py build --channel rustore --output artifacts/unsigned-rustore
.\scripts\sign_release.ps1 -Channel rustore -UnsignedApk artifacts\unsigned-rustore\antcalc.apk -OutputDirectory "android/releases/$version/rustore"
python scripts/build_release.py verify-pair --direct-folder "android/releases/$version" --rustore-folder "android/releases/$version/rustore"
```

Для локальной пары переменная `$version` содержит общий `versionName`, а
прямой APK и его манифест лежат в `android/releases/$version/`. В RuStore
загружайте только `rustore/antcalc.apk` с проверенным SHA-256. Указывайте отдельно
этапы модерации и доступности каждого канала. При повторе продолжайте доставку
с тем же файлом и хешем.

For a local pair, set `$version` to the shared `versionName` and place the
direct APK and its manifest in `android/releases/$version/`. Upload
`rustore/antcalc.apk` with its verified SHA-256 to RuStore. Track approval and
availability for each channel separately. Reuse the same file and hash when resuming.

Для локальной приемки пары с предварительным SemVer используйте
`--allow-prerelease` в командах сборки и проверки и `-AllowPrerelease` в
скрипте подписи. CI проверяет предварительные версии неподписанных APK.
Публичный workflow проверяет стабильный SemVer.
For local verification of a prerelease pair, add `--allow-prerelease` to build
and verification commands and `-AllowPrerelease` to the signing script.
CI checks unsigned prereleases. The public workflow validates stable SemVer.

## Unsigned release

```shell
python3 scripts/build_release.py build --output artifacts/fdroid/unsigned
```

Команда выполняет численные/JVM-тесты, сборку release, lint и сохраняет
реестр разрешённых runtime-зависимостей. Unsigned APK не предназначен для установки.
The command runs core/JVM tests, assembles release, runs lint and exports the
resolved runtime dependency inventory. An unsigned APK is not installable.

Эквивалентная Gradle-сборка без приватного ключа / equivalent unsigned Gradle build:

```shell
./gradlew --no-daemon --no-build-cache :calculator-core:test :app:testDebugUnitTest :app:assembleRelease :app:lintRelease :app:writeReleaseDependencyInventory
```

APK: `app/build/outputs/apk/release/antcalc.apk`. Release disables debugging,
code shrinking and embedded VCS metadata. Version literals are in `app/build.gradle.kts`.

## Каналы APK / APK distribution channels

По умолчанию Gradle и скрипты выпуска собирают магазинный APK для F-Droid.
Теги `v<versionName>` относятся к F-Droid. Прямой вариант
включается через `-PdistributionChannel=github-direct`. Его теги
`github-direct-v<versionName>` находятся вне фильтра F-Droid.

The default Gradle and release-script route builds the store APK for F-Droid.
F-Droid uses `v<versionName>` tags. The direct variant uses
`-PdistributionChannel=github-direct` and `github-direct-v<versionName>` tags.

Только `-PdistributionChannel=rustore` подключает AppUpdate 10.5.2. Для группы
`ru.rustore.sdk` Gradle сначала проверяет SHA-256 и использует копию шести
модулей из [официального Maven RuStore](https://nexus-external.rustore.ru/repository/maven-rustore-exposed/).
Она хранится в [app/src/rustore/maven](app/src/rustore/maven) с лицензией MIT.
За другими версиями Gradle обращается к тому же официальному репозиторию.
CI проверяет все три варианта и сохраняет раздельные APK и реестры зависимостей.

Only `-PdistributionChannel=rustore` enables AppUpdate 10.5.2. For the
`ru.rustore.sdk` group, Gradle verifies the SHA-256 inventory and uses the six
original Maven modules in [app/src/rustore/maven](app/src/rustore/maven).
The [official RuStore repository](https://nexus-external.rustore.ru/repository/maven-rustore-exposed/)
supplies other versions. On upgrade, refresh the original AAR and POM files,
their MIT notice and `SHA256SUMS` together. CI checks all three variants
and uploads separate unsigned APKs and dependency inventories.

Для разрешённой некоммерческой сборки AntCalc с двумя профилями DG7YBN
можно указать локальный каталог материалов в `ANTCALC_DG7YBN_DIR`.
Прямой вариант берёт из него `kotlin/` и `assets/`. Обычные сборки
из открытых исходников поставляются с остальными профилями. Соблюдайте
[условия DG7YBN](LICENSE.md#dg7ybn-design-materials) при работе с этим каталогом.

For a permitted non-commercial AntCalc build with the two DG7YBN profiles,
set `ANTCALC_DG7YBN_DIR` to the local materials directory. The direct variant
loads its `kotlin/` and `assets/` directories. Regular builds from public
sources contain the other profiles. The [DG7YBN terms](LICENSE.md#dg7ybn-design-materials)
apply to the local materials.

```powershell
python scripts/build_release.py build --channel github-direct --output artifacts/unsigned-github-direct
.\scripts\sign_release.ps1 -Channel github-direct -UnsignedApk artifacts\unsigned-github-direct\antcalc.apk -OutputDirectory artifacts\github-direct
python scripts/build_release.py verify --channel github-direct --apk artifacts/github-direct/antcalc.apk
```

Для прямого канала скрипт подписи создаёт `update-manifest.json` из
проверенного APK. Публикуйте его как вложение того же релиза
`github-direct-v<versionName>` вместе с `antcalc.apk` и `release-manifest.json`.
Поля схемы 1 включают `channel`, `tag`, `packageName`, `versionName`,
`versionCode`, `minSdk` и объект `apk` с именем, размером в байтах и SHA-256.
При подписи добавляются `notes.ru` и `notes.en` из changelog Fastlane
для того же `versionCode`. Android также принимает старые манифесты без этих полей.

For the direct channel, signing writes `update-manifest.json` from the
verified APK. Attach it to the same direct release as `antcalc.apk` and
`release-manifest.json`. Signing adds `notes.ru` and `notes.en` from the Fastlane
changelogs for the same `versionCode`. Android also accepts older manifests without these fields.

### Установка прямого APK / Installing the direct APK

Первый прямой выпуск установите вручную из его GitHub Release. Android
сохраняет проекты и настройки при обновлении поверх APK с тем же пакетом,
совместимой подписью и более высоким versionCode. Последующие выпуски
прямой сборки доступны через «Проверить обновления». После проверки файла
AntCalc открывает системный установщик. Если Android запросит разрешение
на установку из этого источника, откройте настройки по кнопке в диалоге.
При системном запрете можно открыть страницу релиза и использовать
доступный на устройстве способ ручной установки.

Install the first direct APK manually from its GitHub Release. Android
preserves projects and settings when the package and signing identity are
compatible and the new versionCode is higher. For later direct releases,
choose **Check for updates**. After verifying the APK, AntCalc opens the
Android installer. Use the in-app button to open Android settings if it
asks to allow installs from this source. The release page remains available
for manual installation.

## Production signature

Для обоих магазинов используется один ключ и один подписанный APK.
Приватный ключ и пароли не нужны сборщику F-Droid и не хранятся в Git.
`distribution/signing.json` содержит только публичный fingerprint.

Both channels use the same signed APK. F-Droid receives no private key.
On Windows, initialize the owner-controlled identity once, then make a portable
encrypted backup with a separately stored password:

```powershell
.\scripts\initialize_release_key.ps1
.\scripts\backup_release_key.ps1 -Destination D:\KeyBackup
```

The initializer refuses to replace existing keys. DPAPI protects the automated
signing password for the current Windows user. `restore_release_key.ps1` restores
the portable backup into a new directory and checks the expected certificate.

Подписывать можно только unsigned APK из чистого checkout того же commit:

```powershell
.\scripts\sign_release.ps1 -UnsignedApk artifacts\fdroid\unsigned\antcalc.apk -OutputDirectory artifacts\release
```

The signing command verifies package/version, provenance and the production
certificate. It never falls back to the debug key. Passwords are passed through
process environment variables, not command arguments or logs. Copy the same
signed `antcalc.apk` to both channel packages; do not sign separate channel builds.

## Verification

```shell
python3 scripts/build_release.py verify --apk artifacts/release/antcalc.apk
```

F-Droid reproduction additionally requires two clean Linux builds and successful
APK signature copying against the upstream signed APK. A successful Gradle build
alone does not establish reproducibility. Keep tags immutable and use one
`vMAJOR.MINOR.PATCH` tag format. Debug installations use a different certificate
and cannot be silently replaced by the production app.

The signer preserves existing ZIP alignment (`--alignment-preserved true`).
Build Tools 35+ otherwise change alignment padding, breaking signature copying
with apksigcopier. Verify every candidate with the actual independent build:

```shell
apksigcopier compare --unsigned signed/antcalc.apk independent/antcalc.apk
python3 scripts/validate_store_metadata.py --code 16
```

Use the candidate's versionCode in the metadata command. `apksigner` must be
available on PATH for apksigcopier. A failed comparison blocks the shared-signature
F-Droid route; do not switch certificates to bypass it.

## Debug

Windows: `build.ps1` keeps its existing `artifacts/antcalc.apk` output.
It is separate from production channel artifacts.
