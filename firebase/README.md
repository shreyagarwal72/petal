# Petal Ratings & reviews — Firebase setup (free Spark plan, no card)

Reviews live in Cloud Firestore at `reviews/{uid}`. The website (`site/reviews.js`) and the app
(`feedback/PetalReviewsRepository.kt` + `PetalReviewsSheet.kt`) read and write the same collection. Each browser or install signs in
with Firebase **Anonymous Auth**, so nobody needs an account, and each can keep one review they can edit or delete.

## 1. Create the project (about 5 minutes)
1. Go to https://console.firebase.google.com → **Add project** → name it `petal-reviews`. Analytics: off.
2. **Build → Authentication → Get started → Sign-in method → Anonymous → Enable.**
3. **Build → Firestore Database → Create database** → pick a nearby location (e.g. `asia-south1`) → *Production mode*.
4. **Firestore → Rules**: paste `firestore.rules` from this folder → **Publish**.
   (or with the CLI: `npm i -g firebase-tools && firebase login && firebase deploy --only firestore --project <id>`)
5. **Project settings (gear) → General → Your apps → Web (`</>`)** → register the app, then copy `apiKey`, `authDomain`, `projectId`, `appId`.
6. **Authentication → Settings → Authorized domains**: add `my-petal-browser.vercel.app` (and any other domain the site runs on).

## 2. Plug in the values
- Website: put them in `site/reviews-config.js`.
- App: set these in `gradle.properties` (or as `-P` flags / CI secrets):
  ```
  PETAL_FIREBASE_API_KEY=AIza...
  PETAL_FIREBASE_PROJECT_ID=petal-reviews
  ```
These values are public by design. The security rules are what protect your data.

## 3. Optional: filtering by star on the website
The first time someone filters by star rating, the browser console shows a Firestore link to create a
composite index (`rating ==`, `updatedAt desc`). Click it once. The index is free.

## Free-tier limits (Spark)
Per day: 50k reads, 20k writes, 20k deletes. Storage: 1 GiB. That is far beyond what a review section needs.
If you go over a limit, Firestore pauses until the next day. You are never billed on Spark.

## Moderation
Delete abusive reviews in **Firestore → Data → reviews**. The rules cap text at 1000 characters, allow
one review per user and one edit every 30 seconds. For extra spam protection, enable **App Check** later.
