# pfikle fork status

Engineering record of the move from Urik to pfikle. It's updated after each phase. It never contains secrets or private input.

## Current state

| | |
|---|---|
| **Last updated** | 2026-12-23 |
| **Phase** | 1, independent repository and provenance (done) |
| **Repository** | `github.com/pfikle/pfikle`, **private** until the rebranding, licensing, attribution and privacy reviews are done |
| **Next phase** | 2, license, attribution and documentation |

## Fork baseline

pfikle is an independent hard fork of **Urik** (<https://github.com/urikdev/Urik>), a privacy-focused Android keyboard. It isn't affiliated with or endorsed by the Urik developers. Urik's history, authorship and license are kept as they were.

| | |
|---|---|
| **Divergence commit** | `d096280` "Update readme (#858)", the last upstream Urik commit |
| **Baseline tag** | `urik-base` (annotated, points at `d096280`) |
| **Urik tags** | All 42 original Urik release tags are kept unchanged as history. They point at upstream commits. |
| **License at baseline** | GPL-3.0-only (`LICENSE`). Dictionaries: CC-BY-SA-4.0 (to be audited in Phase 2) |
| **Original application ID** | `com.urik.keyboard` (to be changed to `org.pfikle.keyboard` in Phase 3) |
| **Hash format** | SHA-1 (same as upstream) |

Everything on `main` after `d096280` is pfikle work.

## pfikle changes on top of the baseline

Before the first push to this repository, the author and committer metadata of these 11 commits was changed to the maintainer's GitHub no-reply address. Their file content, messages and dates are unchanged. Only the commit IDs changed. The **original ID** column lets them be matched to earlier copies, such as the pull requests submitted to Urik.

| pfikle | Original ID | Change |
|---|---|---|
| `27f6660` | `144bd38` | Fix inline autofill suggestions never rendering or tappable (submitted to Urik as PR #850, issue #849) |
| `baa56cc` | `79d931b` | Fix multi-second typing lag from suggestion pileup and redundant search (submitted to Urik as PR #854, issue #853) |
| `be7dad9` | `a0aac07` | Merge of the autofill fix |
| `1cd2486` | `3ba8fb7` | Merge of the typing-lag fix |
| `e209219` | `748dfb5` | Opt-in diagnostic typing recorder for development; compiled out of release builds and checked by `scripts/verify-no-recorder.sh` |
| `05172c5` | `db15a0b` | Fix crash re-adding suggestion-bar indicator views after a bar rebuild |
| `202e402` | `3942532` | Merge of the diagnostic recorder |
| `a76d306` | `89ad202` | Restore the password-manager autofill strip when a field is emptied again |
| `9853f97` | `cdaebf8` | Merge of the autofill-strip fix |
| `958e6be` | `bbf43ab` | Commit the release-build recorder stub that `.gitignore` had hidden |
| `57d793d` | `f2d681f` | Merge of the stub fix |

## Verification

| Date | What | Result |
|---|---|---|
| 2026-12-15 | Fresh clone: `./gradlew ktlintCheck detekt test assembleRelease` (JDK 21) | Passed |
| 2026-12-15 | Unit tests | 1,832 (debug) and 1,842 (diagnostic), 0 failures |
| 2026-12-15 | `scripts/verify-no-recorder.sh` on the release APK | No recorder code present |
| 2026-12-23 | Metadata change: file tree, messages and dates against the originals | Identical for all 11 commits |
| 2026-12-23 | History scan for keystores, private keys, tokens and passwords | None found |

The file tree of `main` is the same as the tree verified on 2026-12-15.

## Open items

- **Release tag naming:** Urik already used tags like `0.1.0-beta` and `v0.23.1-beta`. pfikle releases need their own prefix, e.g. `pfikle-v0.1.0-alpha`.
- **Inherited workflows:**
  - The `Release` workflow (runs on `v*` tags) is disabled on this repository until Phase 5.
  - CodeQL may not run while the repository is private.
- **Inherited project files** still name Urik and are left for Phase 3: README, `FUNDING.yml`, fastlane store text, issue templates, app labels and the application ID.
- **Before going public:** rebranding, licensing, attribution and privacy reviews (Phases 2–4).
