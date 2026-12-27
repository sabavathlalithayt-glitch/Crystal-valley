const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function makeInitialProfile(uid, username, email, ts) {
  return {
    uid,
    username,
    usernameLowercase: username.toLowerCase(),
    email,
    avatar: "neel",
    preferredHero: 0,
    soundEnabled: true,
    autoDayEnabled: false,
    totalCrystals: 0,
    gamesPlayed: 0,
    totalPlayTimeSec: 0,
    bestTimeSec: 0,
    collectedIndices: [],
    currentRunTimeSec: 0,
    createdAt: ts,
    lastLoginAt: ts,
    updatedAt: ts,
  };
}

function makeInitialPublic(uid, username, avatar, ts) {
  return {
    uid,
    username,
    avatar,
    totalCrystals: 0,
    gamesPlayed: 0,
    bestTimeSec: 0,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("usernames").doc("alice_1").get());
  await assertFails(db.collection("publicPlayers").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).set(makeInitialProfile(ALICE_UID, "Alice_1", "a@example.com", now))
  );
});

test("Atomic signup transaction creates username lock, user profile, and public leaderboard doc", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("usernames").doc("crystal_alice"), {
    uid: ALICE_UID,
    username: "Crystal_Alice",
    createdAt: now,
  });
  batch.set(
    aliceDb.collection("users").doc(ALICE_UID),
    makeInitialProfile(ALICE_UID, "Crystal_Alice", "alice@example.com", now)
  );
  batch.set(
    aliceDb.collection("publicPlayers").doc(ALICE_UID),
    makeInitialPublic(ALICE_UID, "Crystal_Alice", "neel", now)
  );
  await assertSucceeds(batch.commit());

  // Duplicate case-insensitive username claim by Bob MUST fail
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("usernames").doc("crystal_alice").set({
      uid: BOB_UID,
      username: "CRYSTAL_ALICE",
      createdAt: now,
    })
  );

  // Listing /usernames collection MUST fail (anti-scraping)
  await assertFails(bobDb.collection("usernames").get());

  // Single-document availability check succeeds
  const checkDoc = await assertSucceeds(bobDb.collection("usernames").doc("crystal_alice").get());
  if (!checkDoc.exists) throw new Error("Expected username reservation doc to exist");
});

test("Private user profile rejects cross-user reads and updates", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("usernames").doc("alice_hero").set({
      uid: ALICE_UID,
      username: "Alice_Hero",
      createdAt: now,
    });
    await db.collection("users").doc(ALICE_UID).set(
      makeInitialProfile(ALICE_UID, "Alice_Hero", "alice@secret.com", now)
    );
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ avatar: "mira", updatedAt: new Date(Date.now() - 1000) })
  );
});

test("Profile rejects forged initial stats, ghost fields, immutable changes, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Forged starting crystals
  const forged = makeInitialProfile(ALICE_UID, "Alice_Hero", "alice@example.com", now);
  forged.totalCrystals = 999;
  const b1 = aliceDb.batch();
  b1.set(aliceDb.collection("usernames").doc("alice_hero"), { uid: ALICE_UID, username: "Alice_Hero", createdAt: now });
  b1.set(aliceDb.collection("users").doc(ALICE_UID), forged);
  await assertFails(b1.commit());

  // Valid creation first
  const b2 = aliceDb.batch();
  b2.set(aliceDb.collection("usernames").doc("alice_hero"), { uid: ALICE_UID, username: "Alice_Hero", createdAt: now });
  b2.set(aliceDb.collection("users").doc(ALICE_UID), makeInitialProfile(ALICE_UID, "Alice_Hero", "alice@example.com", now));
  b2.set(aliceDb.collection("publicPlayers").doc(ALICE_UID), makeInitialPublic(ALICE_UID, "Alice_Hero", "neel", now));
  await assertSucceeds(b2.commit());

  const later = new Date(Date.now() - 500);
  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ isAdmin: true, updatedAt: later })
  );
  // Immutable email change rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ email: "spoof@example.com", updatedAt: later })
  );
  // Immutable createdAt change rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ createdAt: later, updatedAt: later })
  );
  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      soundEnabled: false,
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Progress sync allows valid monotonic updates and rejects impossible stat jumps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const b = aliceDb.batch();
  b.set(aliceDb.collection("usernames").doc("speed_runner"), { uid: ALICE_UID, username: "Speed_Runner", createdAt: now });
  b.set(aliceDb.collection("users").doc(ALICE_UID), makeInitialProfile(ALICE_UID, "Speed_Runner", "s@example.com", now));
  b.set(aliceDb.collection("publicPlayers").doc(ALICE_UID), makeInitialPublic(ALICE_UID, "Speed_Runner", "neel", now));
  await assertSucceeds(b.commit());

  const t1 = new Date(Date.now() - 1000);
  const pBatch = aliceDb.batch();
  pBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    totalCrystals: 3,
    gamesPlayed: 0,
    totalPlayTimeSec: 120,
    bestTimeSec: 0,
    collectedIndices: [0, 2, 5],
    currentRunTimeSec: 120,
    updatedAt: t1,
  });
  pBatch.update(aliceDb.collection("publicPlayers").doc(ALICE_UID), {
    totalCrystals: 3,
    gamesPlayed: 0,
    bestTimeSec: 0,
    updatedAt: t1,
  });
  await assertSucceeds(pBatch.commit());

  // Huge fake crystal jump MUST fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalCrystals: 5000,
      gamesPlayed: 0,
      totalPlayTimeSec: 120,
      bestTimeSec: 0,
      collectedIndices: [0, 2, 5],
      currentRunTimeSec: 120,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Negative crystals MUST fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalCrystals: -1,
      gamesPlayed: 0,
      totalPlayTimeSec: 120,
      bestTimeSec: 0,
      collectedIndices: [],
      currentRunTimeSec: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Atomic username rename releases old reservation and updates publicPlayers", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const b1 = aliceDb.batch();
  b1.set(aliceDb.collection("usernames").doc("old_name"), { uid: ALICE_UID, username: "Old_Name", createdAt: now });
  b1.set(aliceDb.collection("users").doc(ALICE_UID), makeInitialProfile(ALICE_UID, "Old_Name", "o@example.com", now));
  b1.set(aliceDb.collection("publicPlayers").doc(ALICE_UID), makeInitialPublic(ALICE_UID, "Old_Name", "neel", now));
  await assertSucceeds(b1.commit());

  const t1 = new Date(Date.now() - 1000);
  const b2 = aliceDb.batch();
  b2.set(aliceDb.collection("usernames").doc("new_name"), { uid: ALICE_UID, username: "New_Name", createdAt: t1 });
  b2.update(aliceDb.collection("users").doc(ALICE_UID), {
    username: "New_Name",
    usernameLowercase: "new_name",
    avatar: "mira",
    updatedAt: t1,
  });
  b2.update(aliceDb.collection("publicPlayers").doc(ALICE_UID), {
    username: "New_Name",
    avatar: "mira",
    updatedAt: t1,
  });
  b2.delete(aliceDb.collection("usernames").doc("old_name"));
  await assertSucceeds(b2.commit());

  // Bob can now read leaderboard (zero PII) and cannot delete Alice's new username
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("publicPlayers").orderBy("totalCrystals", "desc").limit(50).get());
  await assertFails(bobDb.collection("usernames").doc("new_name").delete());
});
