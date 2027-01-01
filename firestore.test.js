const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validSettingsPayload(uid, timestamp = new Date(Date.now() - 1000)) {
  return {
    userId: uid,
    displayName: "أحمد",
    cityId: "damascus",
    cityName: "دمشق",
    latitude: 33.5138,
    longitude: 36.2765,
    timezoneOffsetHours: 3.0,
    calculationMethod: "MWL",
    asrMethod: "STANDARD",
    offsetFajr: 0,
    offsetSunrise: 0,
    offsetDhuhr: 0,
    offsetAsr: 0,
    offsetMaghrib: 0,
    offsetIsha: 0,
    muazzinId: "adhan_makkah",
    alertMode: "SOUND",
    themeId: "ISLAMIC_GREEN",
    fontScale: 1.0,
    use24Hour: false,
    quranLastSurahId: 1,
    quranLastPage: 1,
    createdAt: timestamp,
    updatedAt: timestamp,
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

test("Unauthenticated user cannot read, list, or write user settings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validSettingsPayload(ALICE_UID))
  );
});

test("Authenticated owner can create, read, update, and delete own settings", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const createdAt = new Date(Date.now() - 10000);
  const payload = validSettingsPayload(ALICE_UID, createdAt);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(payload));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cityId: "makkah",
      cityName: "مكة المكرمة",
      latitude: 21.4225,
      longitude: 39.8262,
      themeId: "MIDNIGHT_DARK",
      offsetFajr: 2,
      quranLastPage: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Listing users collection must always fail
  await assertFails(aliceDb.collection("users").get());

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set(
      validSettingsPayload(BOB_UID, new Date(Date.now() - 10000))
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      themeId: "WARM_SAND",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).delete());
});

test("Schema guards reject invalid values, extra fields, future timestamps, and immutable field tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const createdAt = new Date(Date.now() - 10000);

  // Extra ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validSettingsPayload(ALICE_UID, createdAt),
      isAdmin: true,
    })
  );

  // Invalid theme enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validSettingsPayload(ALICE_UID, createdAt),
      themeId: "NEON_PURPLE",
    })
  );

  // Offset out of bounds
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validSettingsPayload(ALICE_UID, createdAt),
      offsetFajr: 120,
    })
  );

  // Future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validSettingsPayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // Valid create, then try mutating createdAt or userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validSettingsPayload(ALICE_UID, createdAt))
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
