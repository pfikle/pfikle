# Privacy Policy

**Last Updated:** December 31, 2026

This policy is adapted from Urik's privacy policy (effective October 18, 2025; last updated March 18, 2026). pfikle is a modified version of Urik. Compared with Urik, pfikle keeps less: clipboard history is off until you turn it on and is short-lived, clips marked sensitive are never saved, nothing is learned in private and incognito fields, and pfikle does not ask Google Play Services for an emoji font. [CHANGELOG.md](CHANGELOG.md) lists each change.

A developer-only `diagnostic` build can record typing locally for debugging. It is never published, and its recorder is absent from release builds; the README explains exactly what it records.

## Introduction

pfikle is a privacy-first keyboard for Android. This privacy policy explains what data we collect, how we use it, and your rights regarding your personal information.

**Core Privacy Principles:**
- All processing happens on your device
- No data is transmitted over the network
- No analytics or telemetry
- No third-party tracking
- You own and control your data

## Who We Are

pfikle is an independently maintained open-source project: https://github.com/pfikle/pfikle. It is not affiliated with or endorsed by the Urik developers.

The pfikle project does not receive any of your data. Everything described below stays on your device, under your control.

pfikle installs as its own app (`org.pfikle.keyboard`), separate from Urik. It cannot read Urik's data, and Urik cannot read pfikle's.

## Data We Collect

### 1. Learned Words (Encrypted)

**What:** Words you type or swipe while using the keyboard.

**Purpose:** To provide personalized autocorrect, suggestions, and word completion.

**Storage:** Encrypted local SQLCipher database on your device using hardware-backed encryption (Android Keystore).

**Details Stored:**
- The word itself (lowercase, normalized)
- Language code
- Frequency of use (count)
- Input method (typed, swiped, selected from suggestions, auto-corrected, imported, or system default)
- Timestamps (when created, last used)
- Character count

**What We Don't Store:**
- Context or sentences
- Which app you typed the word in
- Your location when typing
- Device identifiers
- User identifiers

**Encryption:** Your learned words are encrypted using AES-256 encryption. The encryption key is stored in the Android Keystore, a hardware-backed secure storage system. If your device has a lock screen (PIN, pattern, or biometric), the encryption key is protected by this lock screen. Without your device unlock, your learned words cannot be decrypted.

**Fallback:** If your device does not have a lock screen configured, pfikle's database is stored without encryption. That database holds everything this policy describes as encrypted: learned words, word frequencies, word pairs, Japanese conversion choices, clipboard history and custom key mappings. Settings → Privacy & Data shows a warning when this is the case.

**Viewing Learned Words:** You can view all learned words in Settings → Privacy & Data → Manage Learned Words. If your device has a lock screen configured, you will be prompted to authenticate (PIN, pattern, password, or biometric) before the list is shown. This prevents unauthorized access to your personal vocabulary.

### 1A. Word Frequency Tracking (Encrypted)

**What:** Per-word usage frequency counters stored separately from learned words.

**Purpose:** To rank suggestions by your actual typing patterns and boost frequently used words.

**Storage:** Encrypted local SQLCipher database on your device using hardware-backed encryption (Android Keystore).

**Details Stored:**
- Word (normalized)
- Language code
- Frequency counter (incremented on each use)
- Timestamp (last used)

**What We Don't Store:**
- Typed sentences or context
- Which app you used the word in
- Any identifying information

**Data Persistence:** Word frequency data is NOT included in dictionary exports. It remains local-only and is deleted on app uninstall.

**Encryption:** Same AES-256 encryption as learned words. Protected by Android Keystore and device lock screen.

### 1B. Next-Word Prediction Bigrams (Encrypted)

**What:** Word pairs (bigrams) that track which words you commonly type after other words.

**Purpose:** To provide context-aware next-word predictions. For example, if you frequently type "thank you," the keyboard learns this pattern and suggests "you" after "thank."

**Storage:** Encrypted local SQLCipher database on your device using hardware-backed encryption (Android Keystore).

**Details Stored:**
- First word (normalized)
- Second word (normalized)
- Language code
- Frequency counter (how often this pair occurs)
- Timestamp (last used)

**What We Don't Store:**
- Full sentences or paragraphs
- Word triplets or longer sequences
- Which app you typed the words in
- Any identifying information

**Technical Implementation:** The bigram model is local-only with no external queries. Predictions are generated using indexed database lookups ordered by frequency. Debounced batch writes (300ms) minimize database operations.

**Data Isolation:** Bigram data is NOT included in dictionary exports. It remains strictly local and is deleted on app uninstall.

**Scope:** Frequency and bigram tracking applies to all words you commit, including words that already exist in the built-in dictionary. Only the learned words table (section 1) is limited to non-dictionary words.

**Encryption:** Same AES-256 encryption as learned words. Protected by Android Keystore and device lock screen.

### 1C. Japanese Conversion Choices (Encrypted)

**What:** When you type Japanese, the kanji you choose for each reading.

**Purpose:** To offer your usual choice first next time.

**Storage:** The same encrypted local database as learned words.

**Details Stored:**
- Reading (kana) and the kanji you chose
- How often you chose it
- Timestamp (last used)

**Data Persistence:** Not included in dictionary exports. Deleted by Settings → Privacy & Data → Clear Learned Words, and on uninstall. Not recorded in private and incognito fields.

### 2. Clipboard History (Encrypted)

**What:** Text content copied to your device's system clipboard from any app.

**Purpose:** To provide quick access to your recent clipboard history for convenient re-use.

**Storage:** Encrypted local SQLCipher database on your device using hardware-backed encryption (Android Keystore).

**Details Stored:**
- Text content of clipboard items (truncated to first 100,000 characters if longer)
- Content hash (used only for duplicate detection)
- Timestamp when copied
- Pin status (if you manually pin items)

**What We Don't Store:**
- Clips the copying app marked sensitive. Password managers mark copied passwords and one-time codes this way (supported on Android 13 and later); pfikle skips those clips entirely
- Which app copied the text
- Context or surrounding content
- Your location when copying
- Device identifiers
- User identifiers

**Encryption:** Same AES-256 encryption as learned words. The encryption key is stored in the Android Keystore and protected by your device lock screen.

**Opt-in:**
- **Off until you turn it on.** pfikle does not read the clipboard until you choose **Turn on**, either on the screen shown when you first long-press the symbols key or after switching on Settings → Privacy & Data → Clipboard History. That screen explains what is kept, for how long, and who can see it.
- Choosing **Not now** leaves it off and hides the clipboard shortcut; you can turn it on later in Settings.
- Importing a settings file never turns clipboard history on. The opt-in is always your choice on the device.
- Once on, it records text copied in any app (web browser, messaging, etc.), not only text typed with pfikle, except clips marked sensitive.

**Automatic deletion:**
- Unpinned items are deleted when they reach the age you choose in Settings → Privacy & Data → Delete unpinned clipboard items: **after 1 hour (the default)**, after 24 hours, after 7 days, or only when the phone restarts. An unpinned item's clock restarts when you unpin it.
- Unpinned items are also deleted **whenever the phone restarts**, whatever that setting is.
- Expired items are never shown. If the phone is asleep when an item expires, it is deleted the next time the keyboard runs.
- Turning clipboard history off deletes the whole history, pinned items included.
- Deleted items are removed from the database; until that space is reused, the old content may remain on storage, but only in encrypted form.

**Limitations:**
- Text truncated to 100,000 characters (approximately 100KB)
- Maximum 100 unpinned items (oldest automatically deleted)
- Pinned items are kept until you unpin or delete them, or turn clipboard history off
- Only stores text content (ignores images, files, etc.)
- Duplicate detection prevents storing identical consecutive copies

**User Control:**
- **Access clipboard history:** Long-press symbols key on keyboard
- **Pin items:** Tap pin icon to prevent auto-deletion
- **Delete individual items:** Tap × button
- **Delete all unpinned items:** Tap "Delete All" button in Recent tab
- **Choose how long unpinned items are kept:** Settings → Privacy & Data → Delete unpinned clipboard items
- **Turn clipboard history off (deletes it all):** Settings → Privacy & Data → Clipboard History (toggle off)

**Important:** Once turned on, clipboard history keeps text you copy in any app, which can include credit card numbers, addresses or private messages. Passwords and codes that a password manager marks as sensitive are skipped on Android 13 and later; other apps and older Android versions may not mark them, and pfikle cannot recognise sensitive text on its own. Anyone using your unlocked phone can open the history from the keyboard.

### 3. Recent Emoji Selections (Not Encrypted)

**What:** Your recently selected emojis from the emoji picker.

**Purpose:** To provide quick access to frequently used emojis.

**Storage:** Local SharedPreferences on your device (Android Preferences API).

**Details Stored:**
- Up to 50 most recently selected emoji characters
- Ordered by recency (most recent first)

**What We Don't Store:**
- When you selected each emoji
- Which app you used the emoji in
- Context or surrounding text

**Encryption:** Not encrypted (stored as plain text preferences).

**User Control:**
- Data automatically limited to 50 emojis (oldest removed when exceeded)
- Cleared when you uninstall the app
- Cannot be manually cleared without uninstalling

### 4. Keyboard Settings (Not Encrypted)

**What:** Your keyboard preferences and configuration.

**Examples:**
- Theme selection
- Key size preferences
- Haptic feedback settings
- Enabled languages
- Suggestion display preferences

**Storage:** Local DataStore (Android Preferences API) on your device.

**Purpose:** To remember your keyboard customization choices.

### 5. Custom Key Mappings (Encrypted)

**What:** Your custom symbol assignments for long-press actions on keyboard keys.

**Purpose:** To provide personalized long-press character shortcuts.

**Storage:** Encrypted local SQLCipher database on your device using hardware-backed encryption (Android Keystore).

**Details Stored:**
- Base key identifier (e.g., "a", "b")
- Custom symbol you assigned
- Timestamp when created

**What We Don't Store:**
- How often you use each mapping
- Which apps you use the mapping in
- Context or surrounding text

**Encryption:** Same AES-256 encryption as learned words. The encryption key is stored in the Android Keystore and protected by your device lock screen.

**User Control:**
- **Edit mappings:** Settings → Layout & Input → Customize Keys
- **Remove individual mappings:** Tap key → Remove
- **Reset all mappings:** Settings → Layout & Input → Customize Keys → Reset All
- Uninstall app: Automatically deletes all mappings

### 6. Error Logs (Local Only)

**What:** Technical error information when the keyboard encounters critical failures.

**Details Logged:**
- Component name where error occurred
- Exception type and message
- Failure point (top stack frame: class, method, and line number)
- Timestamp
- Severity level (critical or high)
- Sanitized context metadata (no user data, values truncated to 200 characters)

**What We Don't Log:**
- User input or typed text: pfikle's own error messages never include it, and context fields that could hold text (such as the word or input) are removed before saving
- Personal information

Error messages that come from Android or from libraries are saved as they are. They are not expected to contain typed text, but you can read the file before sharing it.

**Storage:** Local JSON file on your device (`error_log.json`), maximum 100 entries or 500KB.

**Purpose:** To help debug issues if you choose to share logs when reporting problems.

**Sharing:** Error logs are never transmitted automatically. You can manually export and share them via the settings menu if you choose to report a bug.

### 7. Temporary In-Memory Data

**What:** Recent words and processing data held briefly in RAM for performance.

**Details:**
- Spell check results cache (LRU cache, max 500 entries)
- Dictionary lookup cache (LRU cache, max 1000 entries)
- User word frequency cache (LRU cache, max 2000 entries)
- Bigram prediction cache (LRU cache, max 100 entries)
- Learned words cache (LRU cache, max 100 entries)
- Learned word frequency buffer (max 1000 entries)
- Preloaded top bigrams (in-memory map, cleared on language switch)

**Lifecycle:** Automatically cleared when:
- Cache size limits exceeded (LRU eviction)
- You switch languages (language-specific caches)
- The keyboard service stops

**Secure Fields:** When you type in password fields or other secure inputs, all processing is bypassed. No text is cached, spell-checked, or learned. Bigram predictions are not recorded.

## How We Use Your Data

All data processing occurs locally on your device:

- **Learned Words:** Generate personalized suggestions and autocorrect
- **Word Frequency Tracking:** Rank suggestions by your actual usage patterns
- **Next-Word Prediction Bigrams:** Provide context-aware predictions based on word pairs
- **Clipboard History:** Quick access to recently copied text for re-use
- **Recent Emoji Selections:** Display frequently used emojis first in emoji picker
- **Custom Key Mappings:** Insert your assigned symbols on long-press
- **Settings:** Apply your keyboard preferences
- **Error Logs:** Debug issues (only if you share them)
- **Temporary Caches:** Improve typing performance and responsiveness

**We do not:**
- Transmit any data to external servers
- Use your data for advertising or marketing
- Sell or share your data with third parties
- Build user profiles or track behavior
- Use analytics or telemetry services
- Store typed sentences, conversations, or which app you typed in

## Data Storage and Security

### Encryption

Your learned words are protected by:

1. **AES-256 encryption** using SQLCipher
2. **Hardware-backed key storage** in Android Keystore (Trusted Execution Environment or StrongBox)
3. **Device lock screen protection** - encryption key accessible only when device unlocked

### Network Isolation

The keyboard has **no INTERNET permission**, so Android does not let it open network connections. This removes the most direct way data could leave your device. It is not on its own a complete guarantee, which is why the source code is public for anyone to audit.

pfikle also does not ask other apps to fetch anything for it. Android's emoji library normally asks the Google Play Services font provider for a newer emoji font when an app starts; pfikle switches that off, so emoji are drawn with the fonts already on your device.

### Backups

pfikle opts out of Android's cloud backup and device-to-device transfer: none of its data is included in either. To move learned words or settings to a new phone, use Export and Import in Settings → Privacy & Data; exported files are not encrypted.

### Secure Field Detection

The keyboard automatically detects password fields, PIN inputs, and email address fields. In these fields:
- No text is processed or cached
- No suggestions are displayed
- No words are learned
- No frequency or bigram data is recorded
- All processing is bypassed

Number-only fields (e.g., OTP codes, calculators) use a direct-commit mode that also bypasses learning and suggestions.

### Private and Incognito Fields

Apps can ask keyboards not to learn from a field (Android's `IME_FLAG_NO_PERSONALIZED_LEARNING`). Private browser tabs and "incognito keyboard" options in messaging apps do this. In these fields, suggestions and autocorrect still work, but nothing you type is added to learned words, word frequencies, next-word predictions or Japanese conversion history, and emoji you pick there are not added to your recent emoji. Whether a field carries this flag is up to the app.

## Data Retention

### Learned Words, Word Frequencies, and Bigram Predictions
- **Retention:** Word frequency and bigram entries that were used only once and not again for 30 days are automatically pruned, and maximum limits are enforced (10,000 frequency entries and 50,000 bigram entries). Learned words are kept until you delete them or uninstall the app; the only exception is when the phone's storage is full, when words used only once and not in 30 days may be removed to make room.
- **Management Options:**
    - View and manage individual learned words: Settings → Privacy & Data → Manage Learned Words (authentication required if device lock screen is set)
    - Delete individual learned words: Settings → Privacy & Data → Manage Learned Words → tap delete icon (removes the word from all tables: learned words, word frequencies, and bigram predictions)
    - Delete all learned words: Settings → Privacy & Data → Manage Learned Words → Delete All (removes all learned words, word frequencies, and bigram predictions)
    - Export dictionary: Settings → Privacy & Data → Export Dictionary (exports `learned_words` table only; word frequencies and bigrams remain local)
    - Import dictionary: Settings → Privacy & Data → Import Dictionary
    - Clear all learned words: Settings → Privacy & Data → Clear Learned Words (also clears word frequencies and Japanese conversion choices; word pairs too from version 0.1.1. In 0.1.0-alpha, use Manage Learned Words → Delete All to remove word pairs)
    - Reset settings to defaults: Settings → Privacy & Data → Reset to Defaults
    - Uninstall app: Automatically deletes all data (learned words, frequencies, and bigrams)

### Clipboard History
- **Retention:** Unpinned items: deleted after 1 hour by default (24 hours, 7 days, or restart only, if you choose), at every phone restart, and once 100 newer items exist. Pinned items: kept until you unpin or delete them. Everything is deleted when you turn clipboard history off
- **Deletion Options:**
    - Delete individual items: Long-press symbols key → tap × button
    - Delete all unpinned items: Long-press symbols key → Recent tab → Delete All
    - Turn off clipboard history (deletes it all): Settings → Privacy & Data → Clipboard History (toggle off)
    - Uninstall app: Automatically deletes all data

### Recent Emoji Selections
- **Retention:** Indefinite, until you uninstall the app (automatically limited to 50 most recent)
- **Deletion Options:**
    - Uninstall app: Automatically deletes all data
    - No in-app option to clear recent emoji selections

### Settings
- **Retention:** Until you reset to defaults or uninstall the app

### Custom Key Mappings
- **Retention:** Indefinite, until you manually reset or uninstall the app
- **Deletion Options:**
    - Remove individual mappings: Settings → Layout & Input → Customize Keys → tap key → Remove
    - Reset all mappings: Settings → Layout & Input → Customize Keys → Reset All
    - Uninstall app: Automatically deletes all data

### Error Logs
- **Retention:** Maximum 100 entries or 500KB, automatically rotated
- **Export Only:** Settings → Privacy & Data → Export Error Log

### Temporary Caches
- **Retention:** Caches are subject to LRU eviction when size limits are reached and are fully cleared when the keyboard service stops.

### On Uninstall
When you uninstall pfikle, Android automatically deletes:
- All learned words (encrypted database)
- All word frequency data (encrypted database)
- All bigram prediction data (encrypted database)
- All Japanese conversion choices (encrypted database)
- All clipboard history (encrypted database)
- All custom key mappings (encrypted database)
- All recent emoji selections
- All settings
- All error logs
- All cached data
- Encryption keys from Android Keystore

## Your Privacy Rights

### Rights Under GDPR (EU) and PIPEDA (Canada)

You have the right to:

1. **Access Your Data**
    - View learned words: Settings → Privacy & Data → Manage Learned Words (authentication required if device lock screen is set)
    - View clipboard history: Long-press symbols key on keyboard
    - View custom key mappings: Settings → Layout & Input → Customize Keys
    - View error logs: Settings → Privacy & Data → Export Error Log
    - Export learned words: Settings → Privacy & Data → Export Dictionary
    - Your learned words, word frequencies, bigram predictions, clipboard history, and custom key mappings are stored locally on your device in an encrypted database
    - **Note:** Word frequency counters and bigram prediction data are used internally for suggestion ranking and cannot be viewed directly through the UI

2. **Delete Your Data**
    - Delete individual learned words: Settings → Privacy & Data → Manage Learned Words → tap delete icon (completely removes the word from learned words, word frequencies, and bigram predictions)
    - Delete all learned words: Settings → Privacy & Data → Manage Learned Words → Delete All
    - Clear specific learned words: Long-press suggestions to remove
    - Clear specific clipboard items: Long-press symbols key → tap × button
    - Clear all clipboard unpinned items: Long-press symbols key → Recent tab → Delete All
    - Reset custom key mappings: Settings → Layout & Input → Customize Keys → Reset All
    - Clear all learned words: Settings → Privacy & Data → Clear Learned Words (also clears word frequencies and Japanese conversion choices, and word pairs from version 0.1.1)
    - Turn off clipboard history to delete all of it, pinned items included: Settings → Privacy & Data → Clipboard History
    - Uninstall the app to delete everything

3. **Rectify Your Data**
    - Remove incorrect learned words and re-type correct versions
    - System will learn the corrected spelling

4. **Data Portability**
    - Export learned words: Settings → Privacy & Data → Export Dictionary
    - Import learned words: Settings → Privacy & Data → Import Dictionary
    - Export format: JSON file containing word, normalized form, language, frequency, input method source, character count, and timestamps
    - Import behavior: Merges with existing dictionary (sums frequencies for duplicates)
    - **Data Isolation:** Word frequency counters and bigram predictions are NOT exported and remain local-only.
    - **Note:** Exported files are not encrypted. Store securely if they contain sensitive words.

5. **Withdraw Consent**
    - Turn off clipboard history (also deletes it): Settings → Privacy & Data → Clipboard History (toggle off)
    - Disable word learning: Settings → Auto-Correct Settings → turn off "Learn New Words"
    - Disable spell check: Settings → Auto-Correct Settings → turn off "Spell Check"

6. **Lodge a Complaint**
    - EU residents: Contact your national data protection authority
    - Canadian residents: Contact the Office of the Privacy Commissioner of Canada
    - Contact us first: admin@pfikle.org

### Rights Under CCPA (California)

California residents have the right to:

1. **Know:** What personal information we collect and how we use it (see sections above)
2. **Delete:** Request deletion of your personal information (use in-app deletion options)
3. **Opt-Out:** We do not sell personal information
4. **Non-Discrimination:** We do not discriminate based on privacy rights exercise

### Exercising Your Rights

Most privacy rights can be exercised directly in the app via Settings → Privacy & Data. Because pfikle holds no data about you, there is nothing for the project to look up or delete on your behalf. For questions, email admin@pfikle.org.

## Third-Party Data and Services

### Dictionary Data

The keyboard uses word frequency lists derived from the **FrequencyWords** project for spell checking and suggestions.

- **Source:** [FrequencyWords by hermitdave](https://github.com/hermitdave/FrequencyWords)
- **License:** CC-BY-SA-4.0
- **Original Data:** OpenSubtitles corpus
- **Modifications:** Sorted by frequency, filtered for relevance
- **Privacy:** Dictionary data is bundled in the app. No external requests are made.

### Emoji Annotations

The keyboard uses multilingual emoji keyword annotations from the **Unicode CLDR** (Common Locale Data Repository) for emoji search functionality.

- **Source:** [Unicode CLDR](https://github.com/unicode-org/cldr-json)
- **License:** Unicode License V3
- **Original Data:** Multilingual Unicode Consortium emoji annotations
- **Modifications:** Extracted emoji annotations, converted to searchable JSON format
- **Privacy:** Emoji annotation data is bundled in the app. No external requests are made.

### Japanese Conversion Data

Kana-to-kanji conversion uses dictionary data from the open-source **Mozc** dictionary, which is based on IPAdic.

- **Source:** [Mozc](https://github.com/google/mozc)
- **License:** IPAdic/NAIST and ICOT terms; see NOTICE and `third_party/licenses/mozc-LICENSE.txt`
- **Privacy:** Bundled in the app. No external requests are made.

### No Other Third Parties

pfikle does not integrate with or share data with:
- Analytics services (e.g., Google Analytics, Firebase Analytics)
- Crash reporting services (e.g., Crashlytics)
- Advertising networks
- Social media platforms
- Cloud services
- Any other external services

All dependencies are open-source libraries for local processing only.

## Children's Privacy

pfikle does not knowingly collect personal information from children under 13 years of age. The keyboard is not specifically designed for children, but it is safe for all ages because:

- No data is transmitted off-device
- No account creation required
- No online interactions
- No advertising or tracking

Parents can view and delete individual or all learned words through Settings → Privacy & Data → Manage Learned Words.

## Changes to This Privacy Policy

We may update this privacy policy from time to time to reflect changes in:
- Legal requirements
- App functionality
- Privacy practices

**How We Notify You:**
- Updated "Last Updated" date at the top of this document
- A note in the release notes on GitHub for the release that includes the change

**Your Continued Use:** By continuing to use pfikle after changes take effect, you accept the updated privacy policy.

**Version History:** All versions of this privacy policy are available in the GitHub repository commit history.

## Data Processing Location

All data processing occurs locally on your device. No data is transmitted to external servers or processed in any other location.

## Open Source and Transparency

pfikle is open-source software. You can review the complete source code, including all data collection and processing logic, at:

**https://github.com/pfikle/pfikle**

We encourage security researchers and privacy advocates to audit the code and report any concerns.

## Legal Basis for Processing (GDPR)

Under GDPR Article 6, our legal bases for processing your personal data are:

1. **Consent (Article 6(1)(a)):**
    - Word learning: By using the keyboard with word learning enabled
    - Word frequency tracking: By using the keyboard with word learning enabled
    - Bigram prediction: By using the keyboard with word learning enabled
    - Clipboard history: Only after you explicitly choose **Turn on** (opt-in). It is off on a new install
2. **Legitimate Interest (Article 6(1)(f)):** We have a legitimate interest in processing error logs to maintain and improve the keyboard

You can withdraw consent at any time by turning off clipboard history, disabling word learning in settings, or uninstalling the app.

## Contact Us

For privacy questions, data requests, or concerns:

**Email:** admin@pfikle.org
**GitHub Issues:** https://github.com/pfikle/pfikle/issues
**Security problems:** report privately as described in [SECURITY.md](SECURITY.md)

pfikle is maintained by volunteers; we answer privacy questions as soon as we can.

---

Your privacy is our priority. If you have questions or concerns, please contact us.