const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_saao_01";
const BOB_UID = "bob_saao_02";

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

test("Unauthenticated users cannot access farmers, visits, or tasks", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("farmers").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("visits").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("farmers")
      .doc("farmer_1")
      .set({
        userId: ALICE_UID,
        name: "Unauthorized Farmer",
        village: "Rampur",
        primaryCrop: "Boro Rice",
        landAreaDecimals: 33,
        soilType: "Loamy",
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Owner can list empty subcollections and perform valid CRUD on farmers", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);
  const farmersRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("farmers");

  // Empty subcollection list must succeed
  await assertSucceeds(farmersRef.get());

  // Valid create (no @DocumentId `id` field)
  await assertSucceeds(
    farmersRef.doc("farmer_1").set({
      userId: ALICE_UID,
      name: "Karim Uddin",
      phone: "01711000000",
      village: "Shibganj",
      blockName: "North Block",
      primaryCrop: "Boro Rice",
      landAreaDecimals: 66.5,
      soilType: "Loamy",
      notes: "Irrigated lowland plot",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserving createdAt and userId
  await assertSucceeds(
    farmersRef.doc("farmer_1").update({
      landAreaDecimals: 75,
      primaryCrop: "Potato",
      updatedAt: updated,
    })
  );

  // Reject ghost field / @DocumentId `id` key on create
  await assertFails(
    farmersRef.doc("farmer_2").set({
      id: "farmer_2",
      userId: ALICE_UID,
      name: "Bad ID Farmer",
      village: "Shibganj",
      primaryCrop: "Wheat",
      landAreaDecimals: 40,
      soilType: "Clay",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid soilType & immutable createdAt update
  await assertFails(
    farmersRef.doc("farmer_1").update({
      soilType: "Volcanic",
      updatedAt: updated,
    })
  );
  await assertFails(
    farmersRef.doc("farmer_1").update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  await assertSucceeds(farmersRef.doc("farmer_1").delete());
});

test("Cross-user access to farmers, visits, and tasks is denied", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const bobBase = ctx.firestore().collection("users").doc(BOB_UID);
    await bobBase.collection("farmers").doc("f1").set({
      userId: BOB_UID,
      name: "Bob Farmer",
      village: "Bogra",
      primaryCrop: "Maize",
      landAreaDecimals: 50,
      soilType: "Silt",
      createdAt: created,
      updatedAt: created,
    });
    await bobBase.collection("visits").doc("v1").set({
      userId: BOB_UID,
      farmerName: "Bob Farmer",
      crop: "Maize",
      issueCategory: "Pest",
      severity: "High",
      status: "Follow-Up",
      visitDateLabel: "2026-12-30",
      createdAt: created,
      updatedAt: created,
    });
    await bobBase.collection("tasks").doc("t1").set({
      userId: BOB_UID,
      title: "Submit report",
      category: "Report",
      priority: "High",
      completed: false,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobBase = aliceDb.collection("users").doc(BOB_UID);

  await assertFails(bobBase.collection("farmers").get());
  await assertFails(bobBase.collection("farmers").doc("f1").get());
  await assertFails(
    bobBase.collection("farmers").doc("f1").update({ name: "Hijacked" })
  );
  await assertFails(bobBase.collection("visits").get());
  await assertFails(bobBase.collection("visits").doc("v1").delete());
  await assertFails(bobBase.collection("tasks").doc("t1").get());
});

test("Owner can create/update field visits and reject future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);
  const visitsRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("visits");

  await assertSucceeds(
    visitsRef.doc("visit_1").set({
      userId: ALICE_UID,
      farmerId: "farmer_1",
      farmerName: "Karim Uddin",
      village: "Shibganj",
      crop: "Boro Rice",
      cropStage: "Tillering",
      issueCategory: "Pest",
      severity: "Medium",
      status: "Follow-Up",
      observations: "Brown planthopper spotted on lower stems",
      recommendation: "Drain standing water for 3 days and monitor ETL",
      visitDateLabel: "2026-12-30",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    visitsRef.doc("visit_1").update({
      status: "Completed",
      updatedAt: updated,
    })
  );

  // Tampered future timestamp must fail
  await assertFails(
    visitsRef.doc("visit_future").set({
      userId: ALICE_UID,
      farmerName: "Future Farmer",
      crop: "Wheat",
      issueCategory: "Healthy",
      severity: "Low",
      status: "Completed",
      visitDateLabel: "2026-12-30",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );
});

test("Owner can create and toggle field tasks with strict keysets", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);
  const tasksRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("tasks");

  await assertSucceeds(
    tasksRef.doc("task_1").set({
      userId: ALICE_UID,
      title: "Inspect Ward 3 demonstration plot",
      category: "Field Visit",
      dueDateLabel: "Today",
      priority: "High",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    tasksRef.doc("task_1").update({
      completed: true,
      updatedAt: updated,
    })
  );

  // Reject unexpected key `isCompleted`
  await assertFails(
    tasksRef.doc("task_1").update({
      isCompleted: true,
      updatedAt: updated,
    })
  );
});
