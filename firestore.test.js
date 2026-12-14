const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

function validEventPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    title: "جلسه هفتگی تیم",
    description: "بررسی برنامه ماه فروردین",
    dateKey: "2026-12-14",
    allDay: false,
    startMinute: 540,
    endMinute: 600,
    category: "WORK",
    colorTag: "TURQUOISE",
    completed: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user cannot list, read, or write events", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("events").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("events")
      .doc("evt_1")
      .set(validEventPayload(ALICE_UID))
  );
});

test("Authenticated owner can create, list, toggle completed, edit, and delete events", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const eventsCol = aliceDb.collection("users").doc(ALICE_UID).collection("events");

  // Empty collection list query succeeds (must not touch existing() on allow list)
  await assertSucceeds(eventsCol.get());

  // Create with optional description
  await assertSucceeds(eventsCol.doc("evt_1").set(validEventPayload(ALICE_UID)));

  // Create without optional description (mirrors .filterValues { it != null })
  const noDesc = validEventPayload(ALICE_UID);
  delete noDesc.description;
  await assertSucceeds(eventsCol.doc("evt_2").set(noDesc));

  // Partial update: toggle completed
  await assertSucceeds(
    eventsCol.doc("evt_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Partial update: edit event fields
  await assertSucceeds(
    eventsCol.doc("evt_1").update({
      title: "جلسه بازنگری",
      description: "تغییر ساعت به ۱۱",
      dateKey: "2026-12-15",
      allDay: true,
      startMinute: 0,
      endMinute: 1439,
      category: "PERSONAL",
      colorTag: "SAFFRON",
      completed: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // List populated collection
  await assertSucceeds(eventsCol.get());

  // Delete event
  await assertSucceeds(eventsCol.doc("evt_2").delete());
});

test("Cross-user isolation: Bob cannot read, create, update, or delete Alice's events", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("events")
      .doc("alice_evt")
      .set(validEventPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceEvents = bobDb.collection("users").doc(ALICE_UID).collection("events");

  await assertFails(aliceEvents.get());
  await assertFails(aliceEvents.doc("alice_evt").get());
  await assertFails(aliceEvents.doc("alice_evt").update({ completed: true, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceEvents.doc("alice_evt").delete());
  await assertFails(aliceEvents.doc("bob_inject").set(validEventPayload(BOB_UID)));
});

test("Validation & Red Team guards reject malformed payloads, shadow fields, future timestamps, and immutable field tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const eventsCol = aliceDb.collection("users").doc(ALICE_UID).collection("events");

  // Shadow field (`id` or `isAdmin`)
  await assertFails(
    eventsCol.doc("evt_shadow").set(validEventPayload(ALICE_UID, { id: "evt_shadow" }))
  );
  await assertFails(
    eventsCol.doc("evt_ghost").set(validEventPayload(ALICE_UID, { isAdmin: true }))
  );

  // Identity spoofing inside body
  await assertFails(
    eventsCol.doc("evt_spoof").set(validEventPayload(ALICE_UID, { userId: BOB_UID }))
  );

  // Empty title or oversized title
  await assertFails(
    eventsCol.doc("evt_empty").set(validEventPayload(ALICE_UID, { title: "" }))
  );
  await assertFails(
    eventsCol.doc("evt_long").set(validEventPayload(ALICE_UID, { title: "a".repeat(121) }))
  );

  // Invalid dateKey / time range / category
  await assertFails(
    eventsCol.doc("evt_bad_date").set(validEventPayload(ALICE_UID, { dateKey: "1405-09-24" }))
  );
  await assertFails(
    eventsCol.doc("evt_bad_time").set(validEventPayload(ALICE_UID, { startMinute: 700, endMinute: 600 }))
  );
  await assertFails(
    eventsCol.doc("evt_bad_cat").set(validEventPayload(ALICE_UID, { category: "ADMIN" }))
  );

  // Future timestamp rejected
  await assertFails(
    eventsCol.doc("evt_future").set(
      validEventPayload(ALICE_UID, {
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
    )
  );

  // Immutable createdAt cannot be modified on update
  await assertSucceeds(eventsCol.doc("evt_imm").set(validEventPayload(ALICE_UID)));
  await assertFails(
    eventsCol.doc("evt_imm").update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
