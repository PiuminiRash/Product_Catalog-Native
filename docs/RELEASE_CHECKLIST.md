# Release Checklist

Follow this list for every new build of Product Catalog.

## 1. Before the build

- [ ] All pull requests for this release are reviewed and merged.
- [ ] Unit tests pass: `gradlew.bat testDebugUnitTest`
- [ ] UI tests pass on a device or emulator: `gradlew.bat connectedDebugAndroidTest`
- [ ] Lint shows no errors: `gradlew.bat lintDebug`
- [ ] `app/google-services.json` is in place, so Crashlytics is included.

## 2. Version

Change both values in `app/build.gradle.kts`:

- [ ] `versionCode` is higher than in every build uploaded before. Play Console rejects a used number.
- [ ] `versionName` is the version that users see.

| Build | versionCode | versionName |
|---|---|---|
| First | 1 | 1.0 |
| Second | 2 | 1.1 |

## 3. Signing

- [ ] The build is signed with the team's release key, not the debug key.
- [ ] The key file and passwords are stored outside the project, with a safe backup.
- [ ] `git status` shows no `.jks`, `.keystore`, `keystore.properties` or `google-services.json` file.

## 4. Test the release build

The release build is shrunk, so it can fail even when the debug build works.

- [ ] Install the release APK on a real device and open it.
- [ ] Check the product list, details, search, category filter and favorites.
- [ ] Turn on airplane mode and check that saved products are shown.
- [ ] Install it over the previous version and check that favorites are still there.

## 5. Firebase App Distribution

- [ ] Upload the signed APK.
- [ ] Write release notes: what is new, what is fixed, what to test.
- [ ] Choose the tester group and send the build.
- [ ] A tester confirms that the build, or the update, installs and opens.
- [ ] Crashlytics shows no new crashes for this version.

## 6. Play Console, internal testing

- [ ] Build the signed AAB: `gradlew.bat bundleRelease`
- [ ] Upload it to **Internal testing** only, never directly to Production.
- [ ] Add release notes and fix all errors that Play Console shows.
- [ ] App content is complete: privacy policy, data safety, content rating.
- [ ] A tester installs the app with the internal testing link.
- [ ] Read the pre-launch report, if Play Console created one, and fix serious problems.

## 7. After the release

- [ ] Check Crashlytics and Android vitals for crashes and freezes.
- [ ] Create a Git tag for the version, for example `v1.1`.
- [ ] Tell the team the version, the changes and any known problems.

## If something goes wrong

1. Stop sharing the build and tell the testers.
2. Fix the problem and test it again.
3. Upload a new build with a **higher** `versionCode`. An old build cannot be uploaded again.
