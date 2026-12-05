const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_himjodi_001";
const BOB_UID = "bob_himjodi_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Sagarmatha Player",
    highestUnlockedStage: 1,
    totalStars: 0,
    totalScore: 0,
    stagesCompleted: 0,
    bestCombo: 0,
    preferredViewMode: "3D_ISO",
    preferredLanguage: "NE",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validStageRecordPayload(uid, stageNumber = 1, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    stageNumber,
    stars: 3,
    bestScore: 2450,
    bestTimeSeconds: 48,
    playsCount: 1,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validGlobalRecordPayload(uid, name, stageNumber = 1, fastestTimeSeconds = 22, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    stageNumber,
    recordHolderUid: uid,
    recordHolderName: name,
    fastestTimeSeconds,
    bestScore: 3200,
    speedPairsPerMin: 24,
    previousHolderName: "",
    previousFastestSeconds: 0,
    recordBreakCount: 1,
    totalClearCount: 1,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated users cannot read or write profiles, stage records, or global speed records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("stageRecords").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stageRecords")
      .doc("stage_001")
      .set(validStageRecordPayload(ALICE_UID, 1))
  );
  await assertFails(unauthDb.collection("globalStageRecords").get());
  await assertFails(unauthDb.collection("globalStageRecords").doc("stage_001").get());
  await assertFails(
    unauthDb
      .collection("globalStageRecords")
      .doc("stage_001")
      .set(validGlobalRecordPayload(ALICE_UID, "Alice", 1, 20))
  );
});

test("Authenticated owner can create, read, and partially update own PlayerProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(profileRef.get());

  await assertSucceeds(
    profileRef.update({
      highestUnlockedStage: 2,
      totalStars: 3,
      totalScore: 2450,
      stagesCompleted: 1,
      bestCombo: 6,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    profileRef.update({
      preferredViewMode: "CLASSIC_2D",
      preferredLanguage: "EN",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("PlayerProfile blocks ghost fields, immutable mutation, invalid bounds, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertFails(
    profileRef.set(validProfilePayload(ALICE_UID, { id: ALICE_UID }))
  );
  await assertFails(
    profileRef.set(
      validProfilePayload(ALICE_UID, {
        createdAt: new Date(Date.now() + 60000),
      })
    )
  );
  await assertFails(
    profileRef.set(validProfilePayload(ALICE_UID, { highestUnlockedStage: 101 }))
  );

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));

  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    profileRef.update({
      preferredViewMode: "WIREFRAME",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner can create, list, and update own StageRecords", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const recordsCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("stageRecords");

  await assertSucceeds(recordsCol.get());
  await assertSucceeds(
    recordsCol.doc("stage_001").set(validStageRecordPayload(ALICE_UID, 1))
  );
  await assertSucceeds(recordsCol.get());

  await assertSucceeds(
    recordsCol.doc("stage_001").update({
      stars: 3,
      bestScore: 3100,
      bestTimeSeconds: 39,
      playsCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    recordsCol.doc("stage_001").update({
      stageNumber: 2,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  await assertFails(
    recordsCol.doc("stage_001").update({
      stars: 5,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Cross-user access to profiles and stageRecords is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("stageRecords")
      .doc("stage_001")
      .set(validStageRecordPayload(BOB_UID, 1));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      totalScore: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("stageRecords").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("stageRecords")
      .doc("stage_001")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("stageRecords")
      .doc("stage_002")
      .set(validStageRecordPayload(ALICE_UID, 2))
  );
});

test("GlobalStageRecords: authenticated players can read, create first record, break faster record, and increment clear count", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDoc = aliceDb.collection("globalStageRecords").doc("stage_001");
  const bobDoc = bobDb.collection("globalStageRecords").doc("stage_001");

  // Listing empty collection succeeds for signed-in player
  await assertSucceeds(aliceDb.collection("globalStageRecords").get());

  // Alice establishes first global record (22s)
  await assertSucceeds(
    aliceDoc.set(validGlobalRecordPayload(ALICE_UID, "Alice", 1, 22))
  );

  // Bob can read and list global records
  await assertSucceeds(bobDoc.get());
  await assertSucceeds(bobDb.collection("globalStageRecords").get());

  // Bob breaks Alice's record with 14s!
  await assertSucceeds(
    bobDoc.update({
      recordHolderUid: BOB_UID,
      recordHolderName: "Bob",
      fastestTimeSeconds: 14,
      bestScore: 3650,
      speedPairsPerMin: 34,
      previousHolderName: "Alice",
      previousFastestSeconds: 22,
      recordBreakCount: 2,
      totalClearCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice clears slower (18s) -> increments totalClearCount only
  await assertSucceeds(
    aliceDoc.update({
      totalClearCount: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("GlobalStageRecords: blocks slower record hijack, impersonation, tampered counters, and deletion", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDoc = aliceDb.collection("globalStageRecords").doc("stage_001");
  const bobDoc = bobDb.collection("globalStageRecords").doc("stage_001");

  // Reject impersonating another UID on create
  await assertFails(
    aliceDoc.set(validGlobalRecordPayload(BOB_UID, "Bob", 1, 20))
  );

  // Seed valid initial record by Alice (15s)
  await assertSucceeds(
    aliceDoc.set(validGlobalRecordPayload(ALICE_UID, "Alice", 1, 15))
  );

  // Reject Bob trying to claim record with SLOWER time (18s >= 15s)
  await assertFails(
    bobDoc.update({
      recordHolderUid: BOB_UID,
      recordHolderName: "Bob",
      fastestTimeSeconds: 18,
      bestScore: 3500,
      speedPairsPerMin: 28,
      previousHolderName: "Alice",
      previousFastestSeconds: 15,
      recordBreakCount: 2,
      totalClearCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject tampered previousFastestSeconds when breaking record
  await assertFails(
    bobDoc.update({
      recordHolderUid: BOB_UID,
      recordHolderName: "Bob",
      fastestTimeSeconds: 10,
      bestScore: 3900,
      speedPairsPerMin: 40,
      previousHolderName: "Alice",
      previousFastestSeconds: 99, // Wrong previous record!
      recordBreakCount: 2,
      totalClearCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject deleting global community record
  await assertFails(aliceDoc.delete());
  await assertFails(bobDoc.delete());
});
