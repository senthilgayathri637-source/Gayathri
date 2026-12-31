const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_reachme_123";
const BOB_UID = "bob_reachme_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user cannot read or write ReachMe user data", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("contacts").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("checkins").doc("c1").set({
      userId: ALICE_UID,
      message: "Test",
      situationMode: "NORMAL",
      deliveryStatus: "DELIVERED",
      channel: "PUSH",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create, update, and delete ReachMe profile and rejects cross-user/future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Create valid profile matching ReachMeRepository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      situationMode: "NORMAL",
      heartbeatIntervalMinutes: 30,
      locationSharingEnabled: false,
      sosBackgroundConsent: false,
      privacyPolicyVersion: "1.0",
      termsAcceptedAt: now,
      blockedContactIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      situationMode: "TRAVEL",
      locationSharingEnabled: true,
      lastHeartbeatAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      situationMode: "QUIET",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Delete own account profile succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Trusted contacts CRUD, extra @DocumentId rejection, and list isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Valid create (no `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").doc("contact_1").set({
      userId: ALICE_UID,
      name: "Mom",
      phoneNumber: "+15550101",
      relationship: "Family",
      priorityOrder: 1,
      channels: ["PUSH", "SMS", "VOICE"],
      blocked: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Block toggle partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").doc("contact_1").update({
      blocked: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost/id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").doc("contact_2").set({
      id: "contact_2",
      userId: ALICE_UID,
      name: "Spoof",
      phoneNumber: "+15550102",
      priorityOrder: 2,
      channels: ["PUSH"],
      blocked: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject invalid channel
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("contacts").doc("contact_3").set({
      userId: ALICE_UID,
      name: "Bad",
      phoneNumber: "+15550103",
      priorityOrder: 2,
      channels: ["CARRIER_PIGEON"],
      blocked: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Empty or populated subcollection list allowed only for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("contacts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("contacts").get());
});

test("Check-in events and immutable safety reports enforce schema and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("checkins").doc("chk_1").set({
      userId: ALICE_UID,
      message: "Reached station safely",
      situationMode: "COMMUTE",
      deliveryStatus: "QUEUED_OFFLINE",
      channel: "MESH",
      locationLabel: "Downtown Transit Hub",
      encryptedPayload: "base64ciphertext==",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("checkins").doc("chk_1").update({
      deliveryStatus: "FALLBACK_SMS_REQUESTED",
      channel: "SMS",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Report creation succeeds, update denied (immutable)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rep_1").set({
      userId: ALICE_UID,
      targetContactId: "contact_1",
      targetName: "Spam Sender",
      reason: "SPAM",
      details: "Repeated unwanted alerts",
      status: "SUBMITTED",
      createdAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("rep_1").update({
      status: "RESOLVED",
    })
  );
});
