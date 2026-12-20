# Letter Trail

> **Archived standalone app.** This game is now maintained in [ALL (Amos Labs Learning)](https://github.com/edwinavalos/ALL). See the [current game source](https://github.com/edwinavalos/ALL/tree/main/src/letter-teacher) and use the ALL repository for issues and updates.

Offline handwriting practice for Android tablets. Use a pen or finger to trace colorful letters and digits, watch the strokes, and practice ten short English words.

<img src="docs/lowercase.png" width="310" alt="Lowercase a between the midline and baseline">

## Practice

- Choose **ABC** or **abc** to practice all 26 letters in either case. Each stroke earns a check at 72% coverage after a pen lift. Numbers mark the starts and arrows show direction. Tap **A – Z** or **a – z** to jump to a letter.
- Choose **123** for numbers. Select a digit with **0 – 9** or use **Next** and **Back**. Each prompt says “Draw the number…” and **Hear it** repeats it. A progress bar and a check on each completed stroke show what is left. Each stroke needs 72% coverage after lifting the pen. Multiple attempts count together, in any order.
- Check **Example** to hear the name and watch a finger trace each stroke. **Replay** repeats the demonstration. Start writing to take over immediately.
- Choose **Words** and tap **Pick** to select cat, sun, fish, dog, moon, bee, frog, star, pig, or cake. Trace the word to make its picture bounce. Use **Undo** to retry a stroke or **Clear** to start over.

In Words mode, after each pen lift, a check appears under any letter with at least 60% of its guide points within 24 canvas units of ink. The whole word earns a reward once every letter is checked. Stray marks do not subtract points. It does not grade stroke order or recognize freehand spelling. The app keeps practice marks in memory only. It requests no network permissions.

## Handwriting ruling

The app uses a manuscript print style with a headline, dotted midline and baseline. The outside of each colored stroke meets the height limits. Crossbars and joins are centered on the relevant line.

- Capitals span the full height. The A crossbar, K and Y joins, and M center meet the midline.
- Short lowercase bodies sit between the midline and baseline. The tall parts of b, d, f, h, k, l and t reach the headline. The f and t bars cross at the midline.
- The dots of i and j sit above the midline. Only the tails of g, j, p, q and y go below the baseline in lowercase practice.

These choices use the [school letter formation guide](https://resources.finalsite.net/images/v1749647906/greenvale/kivj1rh7ieuxukkxdwql/RisingKindergartenSummerWork_2025.pdf#page=12) as a reference. The app uses three lines and leaves open space for tails.

## Build locally

Use Bash, JDK 17, zip, Android SDK Platform 36.1 and Build Tools 37.0.0. Set ANDROID_HOME to the SDK directory if it differs from the default macOS location.

```sh
./build.sh
```

The script builds and verifies a development APK named LetterTrail.apk. It uses the standard Android debug keystore when available or creates a local development key under build/. Keep the same signing key for updates. Do not distribute debug keys.

The manifest supports Android 13 (API 33) and later and targets API 37. The app uses platform APIs only. The canvas scales to fit the window. E-ink refresh behavior, pen latency, and emoji appearance vary by device.

## Check a build

1. In an emulator, launch the app and trace A. Verify Undo removes the last stroke.
2. Switch to lowercase and check that g extends below the baseline and i includes a dot.
3. Enable Example and replay a multi-stroke letter. Check that tapping the writing area stops the demonstration.
4. Select cat. Trace only c and check that no reward appears. Finish a and t, and check for the bounce and stars.
5. Clear the canvas and verify that the reward resets.
6. In **123**, choose 5. Trace the downstroke and curve, then add the top bar. Check that the star message appears only after both strokes. Undo the bar and check that the prompt returns to stroke 2.

## Credits

The offline voice clips were synthesized with Kokoro Heart (af_heart) at 0.95× speed. Pictures use the device's emoji font.

[MITNC-1.0 license](LICENSE)
