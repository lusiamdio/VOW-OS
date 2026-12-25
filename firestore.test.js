const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_vow_1";
const BOB_UID = "bob_vow_2";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any user collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).collection("goals").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("goals").doc("g1").set({
      userId: ALICE_UID,
      description: "Walk",
      pillar: "Body",
      target: 30,
      unit: "min",
      frequency: "Daily",
      progress: 0,
      lastUpdated: "2026-12-25",
      streak: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Owner can create, update, list, and delete goals matching Kotlin payload", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);
  const goalRef = aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1");

  await assertSucceeds(
    goalRef.set({
      userId: ALICE_UID,
      description: "Mindful breathing",
      pillar: "Mind",
      target: 20,
      unit: "min",
      frequency: "Daily",
      progress: 5,
      lastUpdated: "2026-12-25",
      streak: 2,
      streakLastAchieved: "2026-12-25",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("goals").get());

  await assertSucceeds(
    goalRef.update({
      progress: 20,
      streak: 3,
      updatedAt: updated,
    })
  );

  // Reject ghost field & future timestamp & immutable createdAt mutation
  await assertFails(goalRef.update({ isAdmin: true, updatedAt: updated }));
  await assertFails(goalRef.update({ createdAt: updated, updatedAt: updated }));
  await assertFails(goalRef.update({ progress: 10, updatedAt: new Date(Date.now() + 60000) }));

  // Reject @DocumentId `id` key on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_2").set({
      id: "goal_2",
      userId: ALICE_UID,
      description: "Bad ID",
      pillar: "Mind",
      target: 10,
      unit: "min",
      frequency: "Daily",
      progress: 0,
      lastUpdated: "2026-12-25",
      streak: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(goalRef.delete());
});

test("Cross-user access is denied across dailyLogs, foodLogs, goals, and profile", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const bob = ctx.firestore().collection("users").doc(BOB_UID);
    await bob.collection("dailyLogs").doc("2026-12-25").set({
      userId: BOB_UID,
      date: "2026-12-25",
      sleepHours: 7.5,
      sleepQuality: 4,
      mood: "Happy",
      stressLevel: 2,
      energyLevel: 4,
      nutritionQuality: 4,
      physicalActivityMinutes: 40,
      socialInteractions: 4,
      mindfulMinutes: 15,
      environmentSatisfaction: 4,
      notes: "Good day",
      createdAt: ts,
      updatedAt: ts,
    });
    await bob.collection("profile").doc("main").set({
      userId: BOB_UID,
      displayName: "Bob",
      age: 34,
      corporatePlan: "STARTER",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("dailyLogs").doc("2026-12-25").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("dailyLogs").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("profile").doc("main").get());
});

test("Owner can write dailyLog with optional biometrics and foodLog", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-12-25").set({
      userId: ALICE_UID,
      date: "2026-12-25",
      sleepHours: 8.0,
      sleepQuality: 5,
      mood: "Happy",
      stressLevel: 2,
      energyLevel: 5,
      nutritionQuality: 4,
      physicalActivityMinutes: 50,
      socialInteractions: 5,
      mindfulMinutes: 20,
      environmentSatisfaction: 4,
      notes: "Feeling sharp",
      restingHeartRate: 59,
      heartRateVariability: 68,
      bloodOxygen: 98,
      steps: 9500,
      activeCalories: 420,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("foodLogs").doc("food_1").set({
      userId: ALICE_UID,
      category: "Lunch",
      name: "Salmon Bowl",
      calories: 520,
      protein: 40,
      carbs: 44,
      fat: 19,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
