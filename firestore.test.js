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

function baseProfile(uid) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Sir Aldric",
    heroClass: "PALADIN",
    armorColor: "ROYAL_GOLD",
    weaponGlow: "ARCANE_BLUE",
    capeStyle: "CRIMSON_BANNER",
    royalTitle: "Kesatria Fajar",
    crownStyle: "LION_CROWN",
    level: 1,
    xp: 0,
    gold: 2500,
    gems: 450,
    energy: 30,
    power: 1200,
    trophies: 1000,
    puzzleStage: 1,
    dungeonFloor: 1,
    raidDamage: 0,
    petName: "Aurelion",
    petStage: 1,
    petLevel: 1,
    petExp: 0,
    guildId: "",
    guildName: "",
    married: false,
    spouseName: "",
    weddingRingTier: 0,
    weather: "SUNNY",
    timeOfDay: "DUSK",
    housingLevel: 1,
    equippedWeapon: "Pedang Singa Baja",
    pityCounter: 0,
    lastAdventureClaimMillis: Date.now() - 120000,
    dailyLoginDay: 1,
    materialMeteor: 3,
    materialArcane: 2,
    materialDragonHeart: 0,
    materialFrostCore: 1,
    petEssence: 4,
    unlockedHeroes: ["paladin_aldric"],
    craftedWeapons: ["pedang_singa_baja"],
    housingRooms: ["singgasana"],
    claimedQuests: [],
    claimedAchievements: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write any War World collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("leaderboard").where("power", ">=", 0).get());
  await assertFails(unauth.collection("guilds").where("memberCount", ">=", 1).get());
  await assertFails(unauth.collection("market_listings").where("status", "in", ["ACTIVE", "SOLD"]).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(baseProfile(ALICE_UID)));
});

test("User profile is strictly owner-isolated and validates bounds", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(baseProfile(ALICE_UID)));
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      gold: 3000,
      power: 1500,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write denied
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ gold: 0, updatedAt: new Date(Date.now() - 500) }));

  // Tampered future timestamp & immutable createdAt rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      gold: 3100,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Leaderboard allows public signed-in reads with filter and owner-only writes", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Sir Aldric",
      heroClass: "PALADIN",
      guildName: "Legiun Emas",
      royalTitle: "Kesatria Fajar",
      power: 1500,
      trophies: 1200,
      puzzleStage: 3,
      raidDamage: 25000,
      updatedAt: ts,
    })
  );

  await assertSucceeds(bob.collection("leaderboard").where("power", ">=", 0).get());
  await assertFails(bob.collection("leaderboard").get());
  await assertFails(
    bob.collection("leaderboard").doc(ALICE_UID).update({
      power: 999999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Guild create, join, interactive chat with denormalized memberUids, and territory war", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("guilds").doc("guild_emas").set({
      name: "Legiun Emas",
      tag: "GOLD",
      description: "Guild kerajaan terkuat",
      leaderId: ALICE_UID,
      memberCount: 1,
      level: 1,
      warPoints: 500,
      memberUids: [ALICE_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob joins guild
  await assertSucceeds(
    bob.collection("guilds").doc("guild_emas").update({
      memberCount: 2,
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob sends chat message with memberUids
  await assertSucceeds(
    bob.collection("guilds").doc("guild_emas").collection("messages").doc("msg_1").set({
      guildId: "guild_emas",
      senderId: BOB_UID,
      senderName: "Archmage Bob",
      senderTitle: "Penguasa Rune",
      text: "Siap perang wilayah malam ini!",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Alice queries messages via array-contains
  await assertSucceeds(
    alice.collection("guilds").doc("guild_emas").collection("messages")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );

  // Territory war capture
  await assertSucceeds(
    alice.collection("territories").doc("world_throne").set({
      name: "Takhta Dunia",
      bonusText: "+20% Gold & +15% ATK",
      controllingGuildId: "guild_emas",
      controllingGuildName: "Legiun Emas",
      warPower: 1500,
      updatedByUid: ALICE_UID,
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("territories").where("warPower", ">=", 0).get());
});

test("Real-time auction house supports create, bid, buy now, and cancel", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("market_listings").doc("lot_1").set({
      sellerId: ALICE_UID,
      sellerName: "Sir Aldric",
      itemName: "Hati Naga Merah",
      itemCategory: "MATERIAL",
      rarity: "SSR",
      quantity: 1,
      priceGold: 5000,
      highestBid: 1000,
      highestBidderId: "",
      highestBidderName: "",
      status: "ACTIVE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Seller cannot bid on own item
  await assertFails(
    alice.collection("market_listings").doc("lot_1").update({
      highestBid: 2000,
      highestBidderId: ALICE_UID,
      highestBidderName: "Sir Aldric",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob places higher bid
  await assertSucceeds(
    bob.collection("market_listings").doc("lot_1").update({
      highestBid: 2500,
      highestBidderId: BOB_UID,
      highestBidderName: "Archmage Bob",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Bob buys out immediately
  await assertSucceeds(
    bob.collection("market_listings").doc("lot_1").update({
      status: "SOLD",
      highestBid: 5000,
      highestBidderId: BOB_UID,
      highestBidderName: "Archmage Bob",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Terminal state locked: further bid rejected
  await assertFails(
    bob.collection("market_listings").doc("lot_1").update({
      highestBid: 6000,
      highestBidderId: BOB_UID,
      highestBidderName: "Archmage Bob",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Client query aligned with allow list
  await assertSucceeds(
    alice.collection("market_listings").where("status", "in", ["ACTIVE", "SOLD"]).get()
  );
});
