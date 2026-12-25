const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";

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

function validWishPayload(overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    authorName: "Alice",
    message: "Merry Christmas Neema! Wishing you joy and warmth.",
    visibility: "public",
    likesCount: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validGiftPayload(overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    senderName: "Aljumahtz",
    title: "A Box Full of Warmth",
    message: "Neema, every single word in this gift carries a wish for laughter, bright mornings, and endless joy in 2027.",
    giftStyle: "gold",
    likesCount: 0,
    visibility: "public",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Guests can create, read, and +1 like wishes; content edit and delete fail", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(
    guestDb.collection("wishes").doc("wish_1").set(validWishPayload())
  );
  await assertSucceeds(
    guestDb.collection("wishes").where("visibility", "==", "public").get()
  );
  await assertSucceeds(
    guestDb.collection("wishes").doc("wish_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Jumping likesCount by >1 rejected
  await assertFails(
    guestDb.collection("wishes").doc("wish_1").update({
      likesCount: 10,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  // Editing message rejected
  await assertFails(
    guestDb.collection("wishes").doc("wish_1").update({
      message: "Edited!",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  // Deleting rejected
  await assertFails(guestDb.collection("wishes").doc("wish_1").delete());
  // Unfiltered query rejected
  await assertFails(guestDb.collection("wishes").get());
});

test("Legacy wishes without likesCount can receive their first +1 like", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const now = new Date(Date.now() - 5000);
    await ctx.firestore().collection("wishes").doc("wish_legacy").set({
      authorName: "Legacy Friend",
      message: "Old wish before likes!",
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    });
  });

  const guestDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(
    guestDb.collection("wishes").doc("wish_legacy").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Guests can create, read, and +1 like wrapped gifts; invalid gifts are rejected", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(
    guestDb.collection("gifts").doc("gift_1").set(validGiftPayload())
  );
  await assertSucceeds(
    guestDb.collection("gifts").where("visibility", "==", "public").get()
  );
  await assertSucceeds(
    guestDb.collection("gifts").doc("gift_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Unfiltered query denied
  await assertFails(guestDb.collection("gifts").get());
  // Starting likesCount != 0 denied
  await assertFails(
    guestDb.collection("gifts").doc("gift_bad_likes").set(validGiftPayload({ likesCount: 5 }))
  );
  // Invalid gift style denied
  await assertFails(
    guestDb.collection("gifts").doc("gift_bad_style").set(validGiftPayload({ giftStyle: "rainbow" }))
  );
  // Oversized message (> 1000 chars) denied
  await assertFails(
    guestDb.collection("gifts").doc("gift_too_long").set(validGiftPayload({ message: "W".repeat(1001) }))
  );
  // Content tampering denied
  await assertFails(
    guestDb.collection("gifts").doc("gift_1").update({
      title: "Hijacked Gift",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  // Delete denied
  await assertFails(guestDb.collection("gifts").doc("gift_1").delete());
  // Ghost field denied
  await assertFails(
    guestDb.collection("gifts").doc("gift_ghost").set(validGiftPayload({ isOfficial: true }))
  );
});
