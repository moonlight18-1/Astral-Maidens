const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_commander_01";
const BOB_UID = "bob_commander_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, now) {
  return {
    userId: uid,
    displayName: "Commander Alice",
    gold: 5000,
    gems: 1600,
    eventTokens: 120,
    expPotions: 25,
    arcaneTomes: 10,
    pityStandard: 0,
    pitySeasonal: 0,
    highestCampaignStage: 0,
    highestEventStage: 0,
    squadCardIds: ["valkyrie_seraphina", "moon_selene"],
    claimedMilestones: [],
    selectedEventId: "midnight_crescent_gala",
    createdAt: now,
    updatedAt: now,
  };
}

function validCardPayload(uid, heroineId, rarity, now) {
  return {
    userId: uid,
    heroineId,
    rarity,
    level: 1,
    stars: 1,
    shards: 0,
    skill1Level: 1,
    skill2Level: 1,
    ultimateLevel: 1,
    bondLevel: 1,
    weaponTier: 1,
    relicTier: 1,
    favorite: false,
    createdAt: now,
    updatedAt: now,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validProfilePayload(ALICE_UID, past))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cards").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("battleLogs").get()
  );
});

test("Authenticated owner: profile create, squad update, economy update, and security guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validProfilePayload(ALICE_UID, created))
  );

  // Squad partial update succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        squadCardIds: ["valkyrie_seraphina", "moon_selene", "frost_aurelia"],
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Economy & progression update succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        gold: 6400,
        gems: 0,
        pitySeasonal: 10,
        highestCampaignStage: 2,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Ghost / shadow field rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        isAdmin: true,
        updatedAt: new Date(Date.now() - 200),
      })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        createdAt: new Date(Date.now() - 100),
        updatedAt: new Date(Date.now() - 100),
      })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        gold: 9999,
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  // Negative gold rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        gold: -10,
        updatedAt: new Date(Date.now() - 100),
      })
  );
});

test("Authenticated owner: heroine card creation, upgrades, shards, favorite toggle, and immutable guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const cardRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("cards")
    .doc("valkyrie_seraphina");

  await assertSucceeds(
    cardRef.set(validCardPayload(ALICE_UID, "valkyrie_seraphina", "UR", created))
  );

  // Shard conversion from duplicate pull
  await assertSucceeds(
    cardRef.update({
      shards: 30,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Multi-tier upgrade (level, stars, skills, gear, bond)
  await assertSucceeds(
    cardRef.update({
      level: 12,
      stars: 2,
      shards: 0,
      skill1Level: 2,
      skill2Level: 3,
      ultimateLevel: 2,
      bondLevel: 2,
      weaponTier: 2,
      relicTier: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Favorite toggle
  await assertSucceeds(
    cardRef.update({
      favorite: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Subcollection list query succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").get()
  );

  // Reject rarity tampering
  await assertFails(
    cardRef.update({
      rarity: "SSR",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject adding @DocumentId `id` field inside document body
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cards")
      .doc("moon_selene")
      .set({
        id: "moon_selene",
        ...validCardPayload(ALICE_UID, "moon_selene", "SSR", created),
      })
  );
});

test("Authenticated owner: battleLogs are append-only and immutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const logRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("battleLogs")
    .doc("log_001");

  await assertSucceeds(
    logRef.set({
      userId: ALICE_UID,
      mode: "SEASONAL_EVENT",
      title: "Ải 1: Cổng Trăng Huyền",
      victory: true,
      goldDelta: 850,
      gemsDelta: 80,
      eventTokensDelta: 45,
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("battleLogs").get()
  );

  // Immutable logs cannot be updated or deleted
  await assertFails(logRef.update({ goldDelta: 999999 }));
  await assertFails(logRef.delete());
});

test("Cross-user isolation: Alice cannot read or modify Bob's data", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db
      .collection("users")
      .doc(BOB_UID)
      .set(validProfilePayload(BOB_UID, past));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("cards")
      .doc("valkyrie_seraphina")
      .set(validCardPayload(BOB_UID, "valkyrie_seraphina", "UR", past));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({ gems: 99999 })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("cards").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("cards")
      .doc("valkyrie_seraphina")
      .update({ level: 99 })
  );
});
