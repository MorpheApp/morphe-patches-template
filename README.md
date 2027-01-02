# 👋🧩 Morphe Patches template

Template repository for Morphe Patches.

## ❓ About

Patches for apps I like.

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/xyz-user/xyz-patches

<a href="https://morphe.software/add-source?github=xyz-user/xyz-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->

<!-- Do not modify this section by hand. The patch list is generated when release.yml creates a new release.
     
     This section shows one row for each app. The details of each patch are in PATCHES.md,
     which is generated at the same time.

     If you wish to manually keep this list updated then remove the PATCHES_START and PATCHES_END 
     comment blocks entirely. -->

#### A list of your patches will automatically be shown here after your first patches release is created.

&nbsp;

## 🚀 Getting development started

To start using this template, follow these steps:

1. [Setup](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-development/README.md) your development environment.
2. [Create a new repository using this template](https://github.com/new?template_name=morphe-patches-template&template_owner=MorpheApp). Select create a new repository, and **enable 'Include all branches'** 
3. Enable "Allow GitHub Actions to create and approve pull requests" in your repo Settings > Actions > General > Workflow permissions
4. Update the [build.gradle.kts](patches/build.gradle.kts) file (Specifically, the 
   [group of the project](patches/build.gradle.kts#L1), and the [About](patches/build.gradle.kts#L6-L11))
5. Update the [README.md](README.md) file to be specific of your repo, and update the links in the [issue templates](.github/ISSUE_TEMPLATE).
6. Choose a name for your patches project. Keep in mind you must use a name that does not 
   imply authorship by the Morphe open source project. If unsure, then simply name these
   patches after yourself ("UserXYZ Morphe patches"). See the [NOTICE](NOTICE) for details. 
7. (Optional): Add `patches-bundle.png` to the project if you want a custom icon to show in
   Morphe Manager instead of your GitHub profile avatar.
8. (Optional): Set `INCLUDE_APP_ICONS = True` in [generate_patches_readme.py](.github/scripts/generate_patches_readme.py) to show app icons in the generated patches list.
9. (Optional): Sign your releases, so Morphe Manager refuses a release that was changed or swapped after you published it:
   1. Run `./gradlew generateSigningKey`. It creates `morphe-signing.pub` and `morphe-signing.key`.
   2. Commit `morphe-signing.pub`. Never commit `morphe-signing.key`, it is already ignored by git.
   3. Add the content of `morphe-signing.key` as the `MORPHE_SIGNING_KEY` secret in your repo
      Settings > Secrets and variables > Actions, then keep a backup of it somewhere safe and delete the file.

   Every release is signed from then on. If you lose the key or it leaks, create a new one the same way;
   users then have to confirm the new key in Morphe Manager before they get your next release.

10. Set up [AI issue triage](#-ai-issue-triage), or turn it off.
11. When you no longer need the [example patches](#-example-patches), delete:
    - `patches/src/main/kotlin/app/template/patches/neocalculator`
    - `extensions/extension/src/main/java/app/template/extension/neocalculator`
    - `patches/src/main/resources/neocalculator`
    - The classes in `extensions/extension/stub/src/main/java`

    Then change the app in [Constants.kt](patches/src/main/kotlin/app/template/patches/shared/Constants.kt).

🎉 You are now ready to start creating patches!

## 📖 Example patches

This template has working patches for [Neo calculator](https://github.com/MorpheApp/neo-calculator), an open source
app that is made to be patched. It is obfuscated like most real apps, and has ads, analytics, popups, locked features
and more things that need fixing.

Each patch shows a different way to find or change code, and the comments explain how it works, why it is done that way,
and what to look out for. Use them as a reference when you write your own patches, or point your AI agent to them.
The fingerprints of each patch are in `Fingerprints.kt` in the same folder.

| Patch | Shows |
|---|---|
| [Unlock Neo+](patches/src/main/kotlin/app/template/patches/neocalculator/plus/UnlockNeoPlusPatch.kt) | **Start here.** Exact class name, `returnEarly()` |
| [Hide ads](patches/src/main/kotlin/app/template/patches/neocalculator/ads/HideAdsPatch.kt) | Class name in any package, `superclass`, `resourceLiteral()`, extension code, stub classes, turning a patch on and off with a setting |
| [Disable analytics](patches/src/main/kotlin/app/template/patches/neocalculator/analytics/DisableAnalyticsPatch.kt) | Any class of a package, partial strings, inlined code, changing a result in the middle of a method |
| [Remove unneeded permissions](patches/src/main/kotlin/app/template/patches/neocalculator/permissions/RemovePermissionsPatch.kt) | Manifest changes, `availability` for root installs |
| [Remove calculator restrictions](patches/src/main/kotlin/app/template/patches/neocalculator/restrictions/RemoveRestrictionsPatch.kt) | Number and character literals, `anyInstruction()`, `MatchFirst()` |
| [Disable popups](patches/src/main/kotlin/app/template/patches/neocalculator/popups/DisablePopupsPatch.kt) | Unordered `strings`, `isStatic`, opcode patterns, `custom`, `matchAll()` |
| [Closable popups](patches/src/main/kotlin/app/template/patches/neocalculator/popups/ClosablePopupsPatch.kt) | Changing every call of a method in the app, `removeInstruction()` |
| [Allow screenshots](patches/src/main/kotlin/app/template/patches/neocalculator/screenshots/AllowScreenshotsPatch.kt) | Replacing every call of an Android method with extension code |
| [Skip splash screen](patches/src/main/kotlin/app/template/patches/neocalculator/splash/SkipSplashScreenPatch.kt) | `interfaces` and lambda classes, `replaceInstruction()` |
| [Clear history button](patches/src/main/kotlin/app/template/patches/neocalculator/flags/ClearHistoryPatch.kt) | Feature flags, `insertLiteralOverride()` |
| [Fix AI answers](patches/src/main/kotlin/app/template/patches/neocalculator/ai/FixAiAnswersPatch.kt) | Constructors, searching backwards, several changes in one method, changing a string resource |
| [Remove conversion fees](patches/src/main/kotlin/app/template/patches/neocalculator/converter/RemoveConversionFeesPatch.kt) | Decimal literals, changing every match |
| [More converter units](patches/src/main/kotlin/app/template/patches/neocalculator/converter/MoreConverterUnitsPatch.kt) | Creating obfuscated objects in extension code, `cloneParameters()`, temporary registers, methods with several returns |
| [More currencies](patches/src/main/kotlin/app/template/patches/neocalculator/converter/MoreCurrenciesPatch.kt) | Replacing an online service of the app, saving data in settings, finding calls of an obfuscated method |
| [Extend history](patches/src/main/kotlin/app/template/patches/neocalculator/history/ExtendHistoryPatch.kt) | `classFingerprint`, patch options |
| [Clean sharing](patches/src/main/kotlin/app/template/patches/neocalculator/share/CleanSharingPatch.kt) | Using one fingerprint in another, calling obfuscated methods, `replaceStrings()` |
| [Remove trial banner](patches/src/main/kotlin/app/template/patches/neocalculator/trial/RemoveTrialBannerPatch.kt) | Finding a method by the code that calls it, `getMethodCalled()` |
| [Remove display fatigue](patches/src/main/kotlin/app/template/patches/neocalculator/display/RemoveDisplayFatiguePatch.kt) | Finding what sets a value, by following its register with `findRegisterSource()` |
| [Theme](patches/src/main/kotlin/app/template/patches/neocalculator/theme/ThemePatch.kt) | Color options, Material You, `<clinit>` and enums, `registersUsed`, float literals |
| [Custom branding](patches/src/main/kotlin/app/template/patches/neocalculator/branding/CustomBrandingPatch.kt) | Adding files to the app, a file that the user selects, patches that are off by default |
| [Live result](patches/src/main/kotlin/app/template/patches/neocalculator/display/LiveResultPatch.kt) | New feature that uses code of the app, control flow labels |
| [Display gestures](patches/src/main/kotlin/app/template/patches/neocalculator/display/DisplayGesturesPatch.kt) | New feature that uses an obfuscated class of the app from extension code |
| [Keyboard support](patches/src/main/kotlin/app/template/patches/neocalculator/keyboard/KeyboardSupportPatch.kt) | New feature that overrides an Android method with `addMethod()` |
| [Pause history](patches/src/main/kotlin/app/template/patches/neocalculator/history/PauseHistoryPatch.kt) | New feature that skips a part of a method, `ExternalLabel` |
| [History time](patches/src/main/kotlin/app/template/patches/neocalculator/history/HistoryTimePatch.kt) | New feature with a new view, changing a class that has no fingerprint, `addInstructionsAtControlFlowLabel()` |
| [Copy from history](patches/src/main/kotlin/app/template/patches/neocalculator/history/CopyHistoryPatch.kt) | New feature that uses obfuscated fields, finding a field by the code that uses it, `getFieldAccessed()` |
| [Calculate selected text](patches/src/main/kotlin/app/template/patches/neocalculator/selection/CalculateSelectedTextPatch.kt) | New feature that adds an activity to the app |

These are not shown to the user, and are used by the patches above:

| Patch | Shows |
|---|---|
| [Signature check](patches/src/main/kotlin/app/template/patches/neocalculator/misc/signature/BypassSignatureCheckPatch.kt) | Patches that are not shown to the user |
| [Shared extension](patches/src/main/kotlin/app/template/patches/neocalculator/misc/extension/SharedExtensionPatch.kt) | Adding extension code to the app |
| [Crash log](patches/src/main/kotlin/app/template/patches/neocalculator/misc/crashlog/CrashLogPatch.kt) | Using a patch of the Morphe patches library, saving a file when the app crashes |
| [Calculator hook](patches/src/main/kotlin/app/template/patches/neocalculator/misc/calculator/CalculatorHookPatch.kt) | Finding obfuscated fields, `addPatchInterface()` |
| [Settings](patches/src/main/kotlin/app/template/patches/neocalculator/misc/settings/SettingsPatch.kt) | In-app settings, layout changes, `finalize`, changing extension code while patching |

The extension code is in [extensions/extension](extensions/extension/src/main/java/app/template/extension/neocalculator).
Files that patches add to the app are in [patches/src/main/resources](patches/src/main/resources).

To try the patches, build them with `./gradlew buildAndroid` and use [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop)
to patch the [Neo calculator APK](https://github.com/MorpheApp/neo-calculator/releases). When developing, also check
the fingerprints and the patched app:

```bash
java -jar morphe-desktop.jar patch --validate --verify-with-sdk=<Android SDK folder> -p <patches.mpp file> <apk file>
```

### Documentation

The comments of the example patches link to the part of the documentation that explains more. These are all of the pages:

| Documentation | What it explains |
|---|---|
| [Patches](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md) | Everything a patch can declare: options, dependencies, extensions and `finalize` |
| [Fingerprints](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md) | Finding methods: types, strings, instruction filters and locations, and using the match |
| [Advanced APIs](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md) | Changing code and resources: registers, labels, `returnEarly()`, `addMethod()`, `resourceXml()` and more |
| [Conventions](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/3_structure_and_conventions.md) | How to name patches and fingerprints, and how to keep them working after app updates |
| [Patcher changes](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/5_patcher_changes.md) | What is new in each version. Read this if older patches or tutorials use something that is deprecated |
| [Morphe patches library](https://github.com/MorpheApp/morphe-patches-library) | Functions and patches that work with many apps, and the `Logger`, `Utils` and settings of extension code |
| [Morphe patches](https://github.com/MorpheApp/morphe-patches) | Patches for large real apps, with many more fingerprints |

### Practice

Neo calculator has more to fix, and these have no example patch on purpose. Try them to learn how to write your own:

1. **Freeze the prices.** Settings > Neo+ plans raises all prices each time you tap one. Start with the text that is
   shown when it happens.
2. **Hide the AI button.** There are at least two ways to find it: the id of the button, or its feature flag.
3. **Turn off the vibration of the keys.** Look for the Android method that makes a device vibrate. If that works,
   add a setting for it.
4. **Remove a single result from the history** with a button next to it. This needs a new view, extension code,
   and a way to save the changed history. Start with the example patches that change the history.

## 🧑‍💻 Dev usage

To develop and release your Patches using this template:

- **Make all changes to the `dev` branch.**
- For local development work build your patches using the gradle task `./gradlew buildAndroid` to generate the mpp file found in `patches/build/libs/patches-*.mpp`. Apply your patches locally using Morphe Desktop tool like any other patch bundle.
- Always use [Semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index) messages for commits. To keep it simple use only 3 commit message types: 
  - `feat: Added a new feature`
  - `fix: Some problem now fixed`
  - `chore: Random change you do not want in the user facing changelog`
- Commits of `fix:` and `feat:` will automatically generate new pre-releases and `chore:` will not create a new release.
- Users can apply your dev branch releases by enabling `pre-release` in Morphe Manager patch sources.
- When your dev branch is ready, and you want a stable release, merge dev branch to main (do not squash, and only merge).
- **Always use semantic release (release.yml)**. Do not manually upload or create releases by hand
  because many files must be updated and release.yml handles everything.

## 🤓 Tips
- See the [patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md) for more examples of creating patches and fingerprints.
- Do not use AI to create new release scripts. The `release.yml` here already handles everything.
  If you need something custom with your releases then modify the existing `release.yml`
  and `.releaserc` instead of writing everything new from scratch.
- Do not manually edit or manually commit any generated files such as: `patches-list.json`,
  `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`.  These files will be automatically updated by `release.yml`.
- Do not force push any semantic release commits as that will break all future releases.
  If you need to fix a broken release, it's always easiest to create a new release instead of 
  fixing an existing release.


## 🤖 AI issue triage

The [Issue triage](.github/workflows/issue_triage.yml) GitHub Action uses a free [OpenRouter](https://openrouter.ai)
AI model to help with new issues:

- It rewrites titles that do not match the issue text, as `bug:`, `feat:` or `question:`.
- It closes issues without enough information to act on, and asks the author for the missing details.
  When the author then edits the issue or replies, it is checked again, and reopened if there is enough
  information. This happens at most 2 times (`MAX_RECHECKS` in [triage.js](.github/scripts/issue-triage/triage.js)).
  Issues with logs, screenshots or other attachments are never closed.

### Setup

1. Create an [OpenRouter](https://openrouter.ai) account, then create an [API key](https://openrouter.ai/settings/keys).
2. In your repo, open Settings > Secrets and variables > Actions, and add the key as a **secret** named `OPENROUTER_API_KEY`.
3. Check that issues are enabled in Settings > General > Features.

Without the key, no issue is changed and each run only logs a warning. If you do not want AI triage, turn the
action off in the Actions tab > Issue triage > "..." menu > Disable workflow.

### Options

All are optional repository **variables** (Settings > Secrets and variables > Actions > Variables):

| Variable | Description |
|---|---|
| `OPENROUTER_MODEL` | The [model](https://openrouter.ai/models?q=free) to use. To add fallbacks, separate multiple models with commas. The default models are listed in `DEFAULT_MODELS` of [triage.js](.github/scripts/issue-triage/triage.js). |
| `ISSUE_TRIAGE_MODE` | Set to `dry-run` to only show the planned changes in the summary of each run. The AI is still used. |
| `ISSUE_TRIAGE_INCLUDE_MAINTAINERS` | Set to `true` to also triage issues of the repo owner, members and collaborators, which are skipped by default. Useful for testing. |

To triage an issue again, such as after a failed run, use Actions > Issue triage > Run workflow.

### Limits and privacy

- OpenRouter [limits free models](https://openrouter.ai/docs/api/reference/limits) to 20 requests per minute and
  50 per day, or 1000 per day after buying at least $10 of credits. An issue normally uses one request,
  plus one for each time it is checked again. Failed requests are retried with the fallback models.
- Free models come and go. If runs start to fail, set `OPENROUTER_MODEL` to another model.
- The text of issues is sent to OpenRouter and to the provider of the model, which may log it or use it
  for training. Your OpenRouter [privacy settings](https://openrouter.ai/settings/privacy) must allow the
  providers of the free models.


<!-- The patches end tag is intentionally placed here so the first release will clean up 
     this readme of all developer instructions above. -->
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UserXYZ Patches are licensed under the [GNU General Public License v3.0](LICENSE)
