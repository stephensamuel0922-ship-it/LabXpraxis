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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user: cannot read or write profiles, lab_progress, or research_briefs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      email: "unauth@example.com",
      role: "student",
      safetySavvyBadge: false,
      totalCompletedCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("lab_progress").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("research_briefs").get()
  );
});

test("Authenticated owner: valid Kotlin UserProfile create and partial update succeed; role escalation & shadow fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Valid create matching CloudLabRepository.ensureUserProfile()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Researcher",
      email: "alice@example.com",
      role: "student",
      safetySavvyBadge: false,
      totalCompletedCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update matching CloudLabRepository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      safetySavvyBadge: true,
      totalCompletedCount: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject self-assigned role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "instructor",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost/shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalCompletedCount: 4,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Authenticated owner: lab_progress create, list, update, and @DocumentId exclusion", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const expId = "chem-01-strong-acid-base";

  // Empty subcollection list query succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lab_progress").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lab_progress").doc(expId).set({
      userId: ALICE_UID,
      experimentId: expId,
      title: "Strong Acid-Base Titration",
      departmentId: "chemistry",
      completed: true,
      score: 95,
      safetyChecklistCompleted: true,
      notes: "Endpoint at pH 8.4",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lab_progress").doc(expId).update({
      score: 100,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject redundant @DocumentId `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("lab_progress").doc("chem-02-weak-acid-base").set({
      id: "chem-02-weak-acid-base",
      userId: ALICE_UID,
      experimentId: "chem-02-weak-acid-base",
      title: "Weak Acid Titration",
      departmentId: "chemistry",
      completed: true,
      score: 90,
      safetyChecklistCompleted: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject out-of-bounds score
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("lab_progress").doc(expId).update({
      score: 150,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner: research_briefs create, list, and delete succeed; cross-user access fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const briefId = "brief_001";

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("research_briefs").doc(briefId).set({
      userId: ALICE_UID,
      query: "How does phenolphthalein behave near equivalence?",
      title: "Phenolphthalein Equilibrium in Acid-Base Titration",
      executiveSummary: "Phenolphthalein transitions from colorless lactone to pink quinoid dianion between pH 8.2 and 10.0.",
      methodology: "Compare strong acid-strong base equivalence slope against indicator pKa.",
      keyFindings: ["Color transition occurs around pH 8.2-10.0", "Sharp pH jump near equivalence"],
      safetyConsiderations: "Wear goggles and gloves when handling NaOH and HCl.",
      relatedLabIds: ["chem-01-strong-acid-base"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("research_briefs").get()
  );

  // Cross-user isolation checks
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("lab_progress").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("research_briefs").doc(briefId).get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("research_briefs").doc(briefId).delete()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("research_briefs").doc(briefId).delete()
  );
});
