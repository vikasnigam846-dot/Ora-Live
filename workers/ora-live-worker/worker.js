import { DurableObject } from "cloudflare:workers";

const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, PUT, DELETE, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, Range, Authorization",
  "Access-Control-Expose-Headers": "Content-Length, Content-Range, Accept-Ranges",
};

function jsonRes(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      ...CORS_HEADERS,
    },
  });
}

function encodeMediaKey(key) {
  return key
    .split("/")
    .map((s) => encodeURIComponent(s))
    .join("/");
}

function detectMime(key) {
  const lower = key.toLowerCase();
  if (lower.endsWith(".png")) return "image/png";
  if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
  if (lower.endsWith(".webp")) return "image/webp";
  if (lower.endsWith(".gif")) return "image/gif";
  if (lower.endsWith(".svg")) return "image/svg+xml";
  if (lower.endsWith(".mp4")) return "video/mp4";
  if (lower.endsWith(".webm")) return "video/webm";
  if (lower.endsWith(".svga")) return "application/x-svga";
  if (lower.endsWith(".json")) return "application/json";
  if (lower.endsWith(".mp3")) return "audio/mpeg";
  if (lower.endsWith(".m4a")) return "audio/mp4";
  if (lower.endsWith(".wav")) return "audio/wav";
  return "application/octet-stream";
}

function detectMediaType(key) {
  const lower = key.toLowerCase();
  if (lower.endsWith(".mp4")) return "mp4";
  if (lower.endsWith(".webm")) return "webm";
  if (lower.endsWith(".svga")) return "svga";
  if (lower.endsWith(".svg")) return "svg";
  if (lower.endsWith(".json")) return "lottie";
  return "image";
}

function prettifyName(key) {
  const file = key.split("/").pop() || key;
  const stem = file.replace(/\.[^.]+$/, "");
  const clean = stem.split("__")[0].replace(/[_-]+/g, " ").trim();
  return !clean ? file : clean.replace(/\b\w/g, (c) => c.toUpperCase());
}

function parseFilenameMeta(key) {
  const base = prettifyName(key);
  let price = 0;
  let tag = "CLOUD";
  const priceMatch = key.match(/__price_(\d+)/i);
  if (priceMatch) price = parseInt(priceMatch[1], 10) || 0;
  const tagMatch = key.match(/__tag_([A-Za-z0-9]+)/i);
  if (tagMatch) tag = tagMatch[1].toUpperCase();
  return { name: base || key, price, tag };
}

function sanitizeKey(raw) {
  const clean = String(raw || "")
    .replace(/^\/+/, "")
    .replace(/\\/g, "/");
  if (!clean || clean.includes("..")) return "";
  return clean;
}

// ============================================================================
// Agora AccessToken2 ("007") using WebCrypto HMAC-SHA256 + deflate
// ============================================================================
class ByteBuf {
  constructor(initial = 512) {
    this.buf = new Uint8Array(initial);
    this.view = new DataView(this.buf.buffer);
    this.pos = 0;
  }
  ensure(len) {
    if (this.pos + len <= this.buf.length) return;
    let cap = this.buf.length;
    while (cap < this.pos + len) cap *= 2;
    const next = new Uint8Array(cap);
    next.set(this.buf.subarray(0, this.pos));
    this.buf = next;
    this.view = new DataView(this.buf.buffer);
  }
  putUint16(v) {
    this.ensure(2);
    this.view.setUint16(this.pos, v >>> 0, true);
    this.pos += 2;
    return this;
  }
  putUint32(v) {
    this.ensure(4);
    this.view.setUint32(this.pos, v >>> 0, true);
    this.pos += 4;
    return this;
  }
  putBytes(bytes) {
    this.putUint16(bytes.length);
    this.ensure(bytes.length);
    this.buf.set(bytes, this.pos);
    this.pos += bytes.length;
    return this;
  }
  putString(str) {
    const enc = new TextEncoder().encode(String(str));
    return this.putBytes(enc);
  }
  putTreeMapUInt32(map) {
    const keys = Object.keys(map || {})
      .map(Number)
      .sort((a, b) => a - b);
    this.putUint16(keys.length);
    for (const k of keys) {
      this.putUint16(k);
      this.putUint32(map[k]);
    }
    return this;
  }
  pack() {
    return this.buf.slice(0, this.pos);
  }
}

async function hmacSha256(keyBytes, msgBytes) {
  const k = typeof keyBytes === "string" ? new TextEncoder().encode(keyBytes) : keyBytes;
  const cryptoKey = await crypto.subtle.importKey(
    "raw",
    k,
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["sign"]
  );
  const sig = await crypto.subtle.sign("HMAC", cryptoKey, msgBytes);
  return new Uint8Array(sig);
}

async function deflateZlib(bytes) {
  const cs = new CompressionStream("deflate");
  const writer = cs.writable.getWriter();
  writer.write(bytes);
  writer.close();
  const out = await new Response(cs.readable).arrayBuffer();
  return new Uint8Array(out);
}

function uint8ToBase64(bytes) {
  let bin = "";
  const chunk = 0x8000;
  for (let i = 0; i < bytes.length; i += chunk) {
    bin += String.fromCharCode(...bytes.subarray(i, i + chunk));
  }
  return btoa(bin);
}

async function buildRtcToken007({
  appId,
  appCertificate,
  channelName,
  uid,
  role = 1,
  tokenExpireSeconds = 3600,
  privilegeExpireSeconds = 3600,
}) {
  const hex32 = /^[0-9a-fA-F]{32}$/;
  if (!hex32.test(appId) || !hex32.test(appCertificate)) {
    throw new Error("Invalid Agora App ID or Certificate format");
  }
  const issueTs = Math.floor(Date.now() / 1000);
  const salt = Math.floor(Math.random() * 99999999) + 1;
  const privilegeExpireTs = issueTs + privilegeExpireSeconds;

  const privileges = { 1: privilegeExpireTs }; // kPrivilegeJoinChannel
  if (role === 1) {
    privileges[2] = privilegeExpireTs; // kPrivilegePublishAudioStream
    privileges[3] = privilegeExpireTs; // kPrivilegePublishVideoStream
    privileges[4] = privilegeExpireTs; // kPrivilegePublishDataStream
  }

  const uidStr = uid === 0 || uid === "0" || uid == null ? "" : String(uid);
  const svc = new ByteBuf()
    .putUint16(1) // kRtcServiceType
    .putTreeMapUInt32(privileges)
    .putString(channelName)
    .putString(uidStr)
    .pack();

  const signingInfoBuf = new ByteBuf()
    .putString(appId)
    .putUint32(issueTs)
    .putUint32(tokenExpireSeconds)
    .putUint32(salt)
    .putUint16(1);
  const infoHeader = signingInfoBuf.pack();
  const signingInfo = new Uint8Array(infoHeader.length + svc.length);
  signingInfo.set(infoHeader, 0);
  signingInfo.set(svc, infoHeader.length);

  const certBytes = new TextEncoder().encode(appCertificate);
  let signingKey = await hmacSha256(
    new ByteBuf().putUint32(issueTs).pack(),
    certBytes
  );
  signingKey = await hmacSha256(
    new ByteBuf().putUint32(salt).pack(),
    signingKey
  );
  const signature = await hmacSha256(signingKey, signingInfo);
  const sigPacked = new ByteBuf().putBytes(signature).pack();

  const content = new Uint8Array(sigPacked.length + signingInfo.length);
  content.set(sigPacked, 0);
  content.set(signingInfo, sigPacked.length);

  const compressed = await deflateZlib(content);
  return {
    token: `007${uint8ToBase64(compressed)}`,
    expiresAt: issueTs + tokenExpireSeconds,
  };
}

async function buildRtmToken007({
  appId,
  appCertificate,
  userId,
  tokenExpireSeconds = 86400,
}) {
  const hex32 = /^[0-9a-fA-F]{32}$/;
  if (!hex32.test(appId) || !hex32.test(appCertificate)) {
    throw new Error("Invalid Agora App ID or Certificate format");
  }
  const issueTs = Math.floor(Date.now() / 1000);
  const expire = issueTs + tokenExpireSeconds;
  const salt = Math.floor(Math.random() * 99999999) + 1;

  // ServiceRtm (type 2), privilege 1 (login)
  const svc = new ByteBuf()
    .putUint16(2)
    .putTreeMapUInt32({ 1: expire })
    .putString(String(userId))
    .pack();

  const signingInfoBuf = new ByteBuf()
    .putString(appId)
    .putUint32(issueTs)
    .putUint32(tokenExpireSeconds)
    .putUint32(salt)
    .putUint16(1);
  const infoHeader = signingInfoBuf.pack();
  const signingInfo = new Uint8Array(infoHeader.length + svc.length);
  signingInfo.set(infoHeader, 0);
  signingInfo.set(svc, infoHeader.length);

  const certBytes = new TextEncoder().encode(appCertificate);
  let signingKey = await hmacSha256(
    new ByteBuf().putUint32(issueTs).pack(),
    certBytes
  );
  signingKey = await hmacSha256(
    new ByteBuf().putUint32(salt).pack(),
    signingKey
  );
  const signature = await hmacSha256(signingKey, signingInfo);
  const sigPacked = new ByteBuf().putBytes(signature).pack();

  const content = new Uint8Array(sigPacked.length + signingInfo.length);
  content.set(sigPacked, 0);
  content.set(signingInfo, sigPacked.length);

  const compressed = await deflateZlib(content);
  return {
    token: `007${uint8ToBase64(compressed)}`,
    expiresAt: expire,
  };
}

// ============================================================================
// R2 Catalog Scanner
// ============================================================================
const CATALOG_PREFIXES = [
  { prefix: "frames/", category: "frame", hidden: false },
  { prefix: "entries/", category: "entry", hidden: false },
  { prefix: "Entry Effect/", category: "entry_effect", hidden: false },
  { prefix: "entry-effect/", category: "entry_effect", hidden: false },
  { prefix: "entry_effect/", category: "entry_effect", hidden: false },
  { prefix: "entry-patti/", category: "entry_effect", hidden: false },
  { prefix: "entry_patti/", category: "entry_effect", hidden: false },
  { prefix: "chat-bubbles/", category: "bubble", hidden: false },
  { prefix: "chat_bubble/", category: "bubble", hidden: false },
  { prefix: "gifts/", category: "gift", hidden: false },
  { prefix: "gift_lucky/", category: "lucky", hidden: false },
  { prefix: "gift_event/", category: "event", hidden: false },
  { prefix: "gift_cp/", category: "cp", hidden: false },
  { prefix: "gift_vip/", category: "vip", hidden: false },
  { prefix: "gift_country/", category: "country", hidden: false },
  { prefix: "gift_birthday/", category: "birthday", hidden: false },
  { prefix: "gift_party/", category: "party", hidden: false },
  { prefix: "gift_bag/", category: "bag", hidden: false },
  { prefix: "wallpapers/", category: "wallpaper", hidden: false },
  { prefix: "vip-badges/", category: "vip_badge", hidden: false },
  { prefix: "gift_patti/", category: "gift_patti", hidden: false },
  { prefix: "special_uid/", category: "special_uid", hidden: false },
  { prefix: "emojis/", category: "emoji", hidden: false },
  { prefix: "emoji/", category: "emoji", hidden: false },
  { prefix: "level/level icon/", category: "level_icon", hidden: false },
  { prefix: "level/level-icon/", category: "level_icon", hidden: false },
  { prefix: "level/level_icon/", category: "level_icon", hidden: false },
  { prefix: "level/entry show/", category: "level_entry_show", hidden: false },
  { prefix: "level/entry-show/", category: "level_entry_show", hidden: false },
  { prefix: "level/entry_show/", category: "level_entry_show", hidden: false },
  { prefix: "app icon/", category: "app_icon", hidden: false },
  { prefix: "app_icon/", category: "app_icon", hidden: false },
  { prefix: "app-icon/", category: "app_icon", hidden: false },
  { prefix: "vip/vip title/", category: "vip_title", hidden: false },
  { prefix: "vip/vip_title/", category: "vip_title", hidden: false },
  { prefix: "vip/vip-title/", category: "vip_title", hidden: false },
  { prefix: "vip/frame/", category: "vip_frame", hidden: false },
  { prefix: "vip/frames/", category: "vip_frame", hidden: false },
  { prefix: "vip/chat bubble/", category: "vip_bubble", hidden: false },
  { prefix: "vip/chat_bubble/", category: "vip_bubble", hidden: false },
  { prefix: "vip/chat-bubble/", category: "vip_bubble", hidden: false },
  { prefix: "vip/entry show/", category: "vip_entry_show", hidden: false },
  { prefix: "vip/entry_show/", category: "vip_entry_show", hidden: false },
  { prefix: "vip/entry-show/", category: "vip_entry_show", hidden: false },
  { prefix: "vip/gift animation/", category: "vip_gift_animation", hidden: false },
  { prefix: "vip/gift_animation/", category: "vip_gift_animation", hidden: false },
  { prefix: "vip/gift-animation/", category: "vip_gift_animation", hidden: false },
  { prefix: "vip/profile card/", category: "vip_profile_card", hidden: false },
  { prefix: "vip/profile_card/", category: "vip_profile_card", hidden: false },
  { prefix: "vip/profile-card/", category: "vip_profile_card", hidden: false },
  { prefix: "family/background/", category: "family_background", hidden: false },
  { prefix: "family/bg/", category: "family_background", hidden: false },
  { prefix: "family/frame/", category: "family_frame", hidden: false },
  { prefix: "family/frames/", category: "family_frame", hidden: false },
  { prefix: "family/logo/", category: "family_logo", hidden: false },
  { prefix: "family/badge/", category: "family_badge", hidden: false },
  { prefix: "family/profile card/", category: "family_profile_card", hidden: false },
  { prefix: "family/profile_card/", category: "family_profile_card", hidden: false },
  { prefix: "family/charm_star/", category: "family_charm_star", hidden: false },
  { prefix: "family/wealth_star/", category: "family_wealth_star", hidden: false },
  { prefix: "family/active_star/", category: "family_active_star", hidden: false },
  { prefix: "hidden/frames/", category: "frame", hidden: true },
  { prefix: "hidden_frames/", category: "frame", hidden: true },
  { prefix: "hidden/entries/", category: "entry", hidden: true },
  { prefix: "hidden_entry/", category: "entry", hidden: true },
  { prefix: "hidden/entry-effect/", category: "entry_effect", hidden: true },
  { prefix: "hidden_entry_effect/", category: "entry_effect", hidden: true },
  { prefix: "hidden/Entry Effect/", category: "entry_effect", hidden: true },
  { prefix: "hidden/chat-bubbles/", category: "bubble", hidden: true },
  { prefix: "hidden_chat_bubble/", category: "bubble", hidden: true },
  { prefix: "hidden/gifts/", category: "gift", hidden: true },
  { prefix: "hidden_gifts/", category: "gift", hidden: true },
  { prefix: "hidden/vip-badges/", category: "vip_badge", hidden: true },
  { prefix: "hidden_gift_patti/", category: "gift_patti", hidden: true },
  { prefix: "hidden/special_uid/", category: "special_uid", hidden: true },
  { prefix: "hidden_uid/", category: "special_uid", hidden: true },
];

async function listAllPrefix(bucket, prefix) {
  const objs = [];
  let cursor = undefined;
  do {
    const listed = await bucket.list({ prefix, cursor, limit: 500 });
    objs.push(...listed.objects);
    cursor = listed.truncated ? listed.cursor : undefined;
  } while (cursor);
  return objs;
}

async function scanCatalog(env, origin, { includeHidden = false, unlockIds = new Set() } = {}) {
  const items = [];
  const allowedExts = [".png", ".jpg", ".jpeg", ".webp", ".gif", ".svg", ".mp4", ".webm", ".svga", ".json"];

  for (const cfg of CATALOG_PREFIXES) {
    const objs = await listAllPrefix(env.MEDIA_BUCKET, cfg.prefix);
    const keySet = new Set(objs.map((o) => o.key));

    for (const o of objs) {
      const key = o.key;
      const lower = key.toLowerCase();
      const baseName = key.split("/").pop() || "";
      if (
        !baseName ||
        baseName.startsWith(".") ||
        lower.endsWith("/.keep") ||
        lower.endsWith(".9.json") ||
        lower.endsWith(".meta.json")
      ) {
        continue;
      }
      if (!allowedExts.some((ext) => lower.endsWith(ext))) continue;

      const id = key
        .replace(/\.[^.]+$/, "")
        .replace(/[^A-Za-z0-9_-]+/g, "_")
        .toLowerCase();

      if (cfg.hidden && !includeHidden && !unlockIds.has(id) && !unlockIds.has(key)) {
        continue;
      }

      const metaObj = parseFilenameMeta(key);
      let customMeta = {};
      const metaKey = `${key}.meta.json`;
      if (keySet.has(metaKey)) {
        try {
          const mFile = await env.MEDIA_BUCKET.get(metaKey);
          if (mFile) customMeta = await mFile.json();
        } catch {}
      }

      let nineSlice = null;
      const stem = key.replace(/\.[^.]+$/, "");
      const nsKey = `${stem}.9.json`;
      if (keySet.has(nsKey)) {
        try {
          const nsFile = await env.MEDIA_BUCKET.get(nsKey);
          if (nsFile) nineSlice = await nsFile.json();
        } catch {}
      } else if ((cfg.category === "bubble" || cfg.category === "vip_bubble") && detectMediaType(key) === "image") {
        // Smart default 9-slice insets (ratios from center box) when no sidecar JSON uploaded
        nineSlice = { left: 0.34, top: 0.34, right: 0.34, bottom: 0.34 };
      }

      let resolvedCategory = cfg.category;
      if (cfg.category === "gift") {
        const rel = key.startsWith(cfg.prefix) ? key.slice(cfg.prefix.length) : key;
        const slashIdx = rel.indexOf("/");
        if (slashIdx > 0) {
          const sub = rel.slice(0, slashIdx).trim().toLowerCase().replace(/[^a-z0-9_]/g, "");
          if (["gift", "lucky", "event", "cp", "vip", "country", "birthday", "party", "bag"].includes(sub)) {
            resolvedCategory = sub;
          }
        }
      }

      items.push({
        id,
        key,
        name: customMeta.name || metaObj.name,
        category: customMeta.category || resolvedCategory,
        hidden: cfg.hidden,
        mediaType: detectMediaType(key),
        url: `${origin}/media/${encodeMediaKey(key)}`,
        price: typeof customMeta.price === "number" ? customMeta.price : metaObj.price,
        tag: customMeta.tag || metaObj.tag,
        nineSlice,
        size: o.size,
        uploaded: o.uploaded,
      });
    }
  }
  return items;
}

// ============================================================================
// Durable Object: Authoritative Real-Time State for Rooms, Users, Moments, DMs
// ============================================================================
export class OraLiveHub extends DurableObject {
  constructor(ctx, env) {
    super(ctx, env);
    this.ctx = ctx;
    this.env = env;
    this.ctx.blockConcurrencyWhile(async () => {
      this.ctx.storage.sql.exec(`
        CREATE TABLE IF NOT EXISTS users (
          uid TEXT PRIMARY KEY,
          data TEXT NOT NULL,
          updated_at INTEGER NOT NULL
        );
        CREATE TABLE IF NOT EXISTS rooms (
          id TEXT PRIMARY KEY,
          data TEXT NOT NULL,
          updated_at INTEGER NOT NULL
        );
        CREATE TABLE IF NOT EXISTS moments (
          id TEXT PRIMARY KEY,
          data TEXT NOT NULL,
          created_at INTEGER NOT NULL
        );
        CREATE TABLE IF NOT EXISTS dms (
          pair_key TEXT PRIMARY KEY,
          data TEXT NOT NULL,
          updated_at INTEGER NOT NULL
        );
        CREATE TABLE IF NOT EXISTS counters (
          key TEXT PRIMARY KEY,
          val INTEGER NOT NULL
        );
        CREATE TABLE IF NOT EXISTS auth_map (
          auth_key TEXT PRIMARY KEY,
          uid TEXT NOT NULL
        );
      `);
      this.ctx.storage.sql.exec("INSERT OR IGNORE INTO counters (key, val) VALUES ('next_uid', 10000)");
      this.ctx.storage.sql.exec("INSERT OR IGNORE INTO counters (key, val) VALUES ('next_room_id', 100000)");
    });
  }

  _allocSeq(key, minVal) {
    const rows = this.ctx.storage.sql
      .exec("SELECT val FROM counters WHERE key = ?", key)
      .toArray();
    const current = rows.length ? Math.max(Number(rows[0].val), minVal) : minVal;
    this.ctx.storage.sql.exec(
      "INSERT OR REPLACE INTO counters (key, val) VALUES (?, ?)",
      key,
      current + 1
    );
    return String(current);
  }

  _getUser(uid) {
    const rows = this.ctx.storage.sql
      .exec("SELECT data FROM users WHERE uid = ?", uid)
      .toArray();
    return rows.length ? JSON.parse(rows[0].data) : null;
  }

  async _putUser(profile) {
    const now = Date.now();
    const row = { ...profile, updatedAt: now };
    this.ctx.storage.sql.exec(
      "INSERT OR REPLACE INTO users (uid, data, updated_at) VALUES (?, ?, ?)",
      row.uid,
      JSON.stringify(row),
      now
    );
    // Mirror to R2 under users/<uid>/profile/profile.json
    try {
      await this.env.MEDIA_BUCKET.put(
        `users/${row.uid}/profile/profile.json`,
        JSON.stringify(row, null, 2),
        { httpMetadata: { contentType: "application/json" } }
      );
    } catch {}
    return row;
  }

  _getRoom(id) {
    const rows = this.ctx.storage.sql
      .exec("SELECT data FROM rooms WHERE id = ?", id)
      .toArray();
    return rows.length ? JSON.parse(rows[0].data) : null;
  }

  async _putRoom(room) {
    const now = Date.now();
    const row = { ...room, updatedAt: now };
    this.ctx.storage.sql.exec(
      "INSERT OR REPLACE INTO rooms (id, data, updated_at) VALUES (?, ?, ?)",
      row.id,
      JSON.stringify(row),
      now
    );
    const ownerUid = row.hostUid || "system";
    try {
      await this.env.MEDIA_BUCKET.put(
        `users/${ownerUid}/rooms/${row.id}/room.json`,
        JSON.stringify(row, null, 2),
        { httpMetadata: { contentType: "application/json" } }
      );
    } catch {}
    this._broadcastRoom(row.id, { type: "room_state", room: this._hydrateRoom(row) });
    return row;
  }

  _hydrateRoom(room) {
    const memberProfiles = {};
    const namesOrUids = new Set([
      ...(room.memberUids || []),
      room.hostUid,
      ...(room.seats || []).map((s) => s.occupantUid).filter(Boolean),
    ]);
    for (const uid of namesOrUids) {
      if (!uid) continue;
      const u = this._getUser(uid);
      if (u) {
        memberProfiles[uid] = {
          uid: u.uid,
          name: u.name,
          bio: u.bio || "",
          gender: u.gender || "m",
          photoUrl: u.photoUrl || null,
          coverUrl: u.coverUrl || null,
          vipLevel: u.vipLevel ?? 0,
          noblePoints: u.noblePoints || 0,
          familyName: u.familyName || "",
          receivedGifts: u.receivedGifts || {},
          topGifters: u.topGifters || {},
          activeFrameId: u.activeFrameId || null,
          activeFrameUrl: u.activeFrameUrl || null,
          activeEntryId: u.activeEntryId || null,
          activeEntryUrl: u.activeEntryUrl || null,
          activeBubbleId: u.activeBubbleId || null,
          activeBubbleUrl: u.activeBubbleUrl || null,
          activeVipBadgeUrl: u.activeVipBadgeUrl || null,
          hideVipBadge: Boolean(u.hideVipBadge),
          followers: u.followers || 0,
          following: u.following || 0,
          friends: u.friends || 0,
        };
      }
    }
    return { ...room, memberProfiles };
  }

  _broadcastRoom(roomId, payload) {
    const msg = JSON.stringify(payload);
    for (const ws of this.ctx.getWebSockets(roomId)) {
      try {
        ws.send(msg);
      } catch {}
    }
  }

  async webSocketMessage(ws, message) {
    try {
      const data = JSON.parse(message);
      if (data.type === "ping") {
        ws.send(JSON.stringify({ type: "pong", ts: Date.now() }));
      }
    } catch {}
  }

  async webSocketClose(ws) {
    try {
      ws.close();
    } catch {}
  }

  async fetch(request) {
    const url = new URL(request.url);
    const path = url.pathname;

    if (request.headers.get("Upgrade") === "websocket" && path === "/ws") {
      const roomId = url.searchParams.get("roomId") || "lobby";
      const pair = new WebSocketPair();
      const [client, server] = Object.values(pair);
      this.ctx.acceptWebSocket(server, [roomId]);
      const room = this._getRoom(roomId);
      if (room) {
        server.send(JSON.stringify({ type: "room_state", room: this._hydrateRoom(room) }));
      }
      return new Response(null, { status: 101, webSocket: client });
    }

    if (path === "/users/resolve" && request.method === "POST") {
      const body = await request.json();
      const authKey = String(body.authKey || body.email || "").trim().toLowerCase();
      if (!authKey) return jsonRes({ ok: false, error: "authKey required" }, 400);

      const mapped = this.ctx.storage.sql
        .exec("SELECT uid FROM auth_map WHERE auth_key = ?", authKey)
        .toArray();
      let uid;
      if (mapped.length && Number(mapped[0].uid) >= 10000) {
        uid = mapped[0].uid;
      } else {
        uid = this._allocSeq("next_uid", 10000);
        this.ctx.storage.sql.exec(
          "INSERT OR REPLACE INTO auth_map (auth_key, uid) VALUES (?, ?)",
          authKey,
          uid
        );
      }

      let user = this._getUser(uid);
      if (!user) {
        user = await this._putUser({
          uid,
          name: body.name || "Ora User",
          email: body.email || "",
          photoUrl: body.photoUrl || null,
          coins: 500,
          diamonds: 0,
          vipLevel: 0,
          noblePoints: 0,
        });
      }
      return jsonRes({ ok: true, uid, user });
    }

    if (request.method === "GET" && path === "/users") {
      const q = (url.searchParams.get("q") || "").trim().toLowerCase();
      const rows = this.ctx.storage.sql
        .exec("SELECT data FROM users ORDER BY updated_at DESC LIMIT 100")
        .toArray();
      let users = rows.map((r) => JSON.parse(r.data));
      if (q) {
        users = users.filter(
          (u) =>
            (u.name || "").toLowerCase().includes(q) ||
            (u.uid || "").toLowerCase().includes(q)
        );
      }
      return jsonRes({ ok: true, users });
    }

    if (path.startsWith("/users/")) {
      const parts = path.split("/").filter(Boolean); // ["users", uid, "sync"?]
      const uid = decodeURIComponent(parts[1] || "");
      if (!uid) return jsonRes({ ok: false, error: "uid required" }, 400);

      if (request.method === "GET") {
        const u = this._getUser(uid);
        if (!u) return jsonRes({ ok: false, error: "User not found" }, 404);
        return jsonRes({ ok: true, user: u });
      }
      if (request.method === "POST") {
        const body = await request.json();
        const existing = this._getUser(uid) || {};
        const merged = { ...existing, ...body, uid };
        const saved = await this._putUser(merged);
        return jsonRes({ ok: true, user: saved });
      }
    }

    if (request.method === "GET" && path === "/rooms") {
      const rows = this.ctx.storage.sql
        .exec("SELECT data FROM rooms ORDER BY updated_at DESC LIMIT 60")
        .toArray();
      const rooms = rows.map((r) => this._hydrateRoom(JSON.parse(r.data)));
      return jsonRes({ ok: true, rooms });
    }

    if (request.method === "POST" && path === "/rooms") {
      const body = await request.json();
      const id = (!body.id || body.id === "auto")
        ? this._allocSeq("next_room_id", 100000)
        : String(body.id);
      const seatCount = Number(body.seatCount || 8) === 12 ? 12 : 8;
      const existing = this._getRoom(id);
      const room = existing
        ? { ...existing, ...body, id }
        : {
            id,
            title: body.title || "Ora Voice Room",
            hostUid: body.hostUid || "",
            hostName: body.hostName || "Host",
            category: body.category || "Mehfil",
            announcement:
              body.announcement || "Swagat hai! Izzat aur dosti banaye rakhein.",
            themeIndex: 0,
            wallpaperUrl: body.wallpaperUrl || null,
            wallpaperMediaType: body.wallpaperMediaType || null,
            photoUrl: body.photoUrl || null,
            seatCount,
            seats: Array.from({ length: seatCount + 1 }, (_, i) => ({
              index: i,
              occupantUid: i === 0 ? body.hostUid || null : null,
              occupantName: i === 0 ? body.hostName || null : null,
              occupantPhotoUrl: i === 0 ? body.hostPhotoUrl || null : null,
              frameId: i === 0 ? body.hostFrameId || null : null,
              frameUrl: i === 0 ? body.hostFrameUrl || null : null,
              isMuted: false,
              isLocked: false,
              isSpeaking: false,
            })),
            adminUids: body.hostUid ? [body.hostUid] : [],
            memberUids: body.hostUid ? [body.hostUid] : [],
            messages: [
              {
                id: `sys_${Date.now()}`,
                senderUid: "system",
                senderName: "System",
                text: `${body.hostName || "Host"} ne room shuru kiya`,
                isSystem: true,
                ts: Date.now(),
              },
            ],
            music: {
              title: "",
              isPlaying: false,
              djUid: "",
              djName: "",
              positionMs: 0,
              updatedAt: Date.now(),
            },
            latestEvent: null,
          };
      const saved = await this._putRoom(room);
      return jsonRes({ ok: true, room: this._hydrateRoom(saved) });
    }

    if (path.startsWith("/rooms/")) {
      const parts = path.split("/").filter(Boolean); // ["rooms", roomId, action?]
      const roomId = decodeURIComponent(parts[1] || "");
      const action = parts[2] || "";
      const room = this._getRoom(roomId);
      if (!room) return jsonRes({ ok: false, error: "Room not found" }, 404);

      if (request.method === "GET" && (!action || action === "state")) {
        return jsonRes({ ok: true, room: this._hydrateRoom(room) });
      }

      if (request.method === "POST") {
        const body = await request.json();

        if (action === "join") {
          const uid = String(body.uid || "");
          const name = String(body.name || "Guest");
          room.memberUids = Array.from(new Set([...(room.memberUids || []), uid].filter(Boolean)));
          room.messages = [
            ...(room.messages || []).slice(-79),
            {
              id: `join_${Date.now()}_${Math.random()}`,
              senderUid: uid,
              senderName: name,
              text: `${name} room mein aaye`,
              isSystem: true,
              ts: Date.now(),
            },
          ];
          if (body.entryUrl) {
            room.latestEvent = {
              type: "entry",
              id: `ent_${Date.now()}`,
              uid,
              name,
              mediaUrl: body.entryUrl,
              mediaType: body.entryMediaType || detectMediaType(body.entryUrl),
              ts: Date.now(),
            };
          }
          const saved = await this._putRoom(room);
          return jsonRes({ ok: true, room: this._hydrateRoom(saved) });
        }

        if (action === "leave") {
          const uid = String(body.uid || "");
          room.memberUids = (room.memberUids || []).filter((x) => x !== uid);
          room.seats = (room.seats || []).map((s) =>
            s.occupantUid === uid
              ? {
                  ...s,
                  occupantUid: null,
                  occupantName: null,
                  occupantPhotoUrl: null,
                  frameId: null,
                  frameUrl: null,
                  isMuted: false,
                  isSpeaking: false,
                }
              : s
          );
          const saved = await this._putRoom(room);
          return jsonRes({ ok: true, room: this._hydrateRoom(saved) });
        }

        if (action === "seat") {
          const op = body.op || "take"; // take | leave | mute | lock | kick | speaking
          const idx = Number(body.seatIndex ?? -1);
          const uid = String(body.uid || "");
          const seats = [...(room.seats || [])];
          const seat = seats.find((s) => s.index === idx);

          if (op === "take") {
            if (!seat) return jsonRes({ ok: false, error: "Invalid seat" }, 400);
            if (seat.isLocked) return jsonRes({ ok: false, error: "Seat locked hai" }, 400);
            if (seat.occupantUid && seat.occupantUid !== uid) {
              return jsonRes({ ok: false, error: "Seat pehle se bhari hai" }, 400);
            }
            for (const s of seats) {
              if (s.occupantUid === uid) {
                s.occupantUid = null;
                s.occupantName = null;
                s.occupantPhotoUrl = null;
                s.frameId = null;
                s.frameUrl = null;
                s.isMuted = false;
                s.isSpeaking = false;
              }
            }
            seat.occupantUid = uid;
            seat.occupantName = body.name || "User";
            seat.occupantPhotoUrl = body.photoUrl || null;
            seat.frameId = body.frameId || null;
            seat.frameUrl = body.frameUrl || null;
            seat.isMuted = false;
          } else if (op === "leave") {
            for (const s of seats) {
              if ((idx >= 0 && s.index === idx) || (uid && s.occupantUid === uid)) {
                s.occupantUid = null;
                s.occupantName = null;
                s.occupantPhotoUrl = null;
                s.frameId = null;
                s.frameUrl = null;
                s.isMuted = false;
                s.isSpeaking = false;
              }
            }
          } else if (op === "mute" && seat) {
            seat.isMuted = body.muted !== undefined ? Boolean(body.muted) : !seat.isMuted;
            if (seat.isMuted) seat.isSpeaking = false;
          } else if (op === "lock" && seat) {
            seat.isLocked = !seat.isLocked;
            if (seat.isLocked) {
              seat.occupantUid = null;
              seat.occupantName = null;
              seat.occupantPhotoUrl = null;
            }
          } else if (op === "kick" && seat) {
            seat.occupantUid = null;
            seat.occupantName = null;
            seat.occupantPhotoUrl = null;
            seat.frameId = null;
            seat.frameUrl = null;
            seat.isMuted = false;
            seat.isSpeaking = false;
          } else if (op === "speaking") {
            for (const s of seats) {
              if (s.occupantUid === uid) s.isSpeaking = Boolean(body.speaking) && !s.isMuted;
            }
          }

          room.seats = seats;
          const saved = await this._putRoom(room);
          return jsonRes({ ok: true, room: this._hydrateRoom(saved) });
        }

        if (action === "message") {
          const msg = {
            id: `msg_${Date.now()}_${Math.random()}`,
            senderUid: String(body.senderUid || ""),
            senderName: String(body.senderName || "User"),
            senderPhotoUrl: body.senderPhotoUrl || null,
            text: String(body.text || "").trim(),
            bubbleId: body.bubbleId || null,
            bubbleUrl: body.bubbleUrl || null,
            bubbleNineSlice: body.bubbleNineSlice || null,
            isSystem: Boolean(body.isSystem),
            ts: Date.now(),
          };
          if (!msg.text) return jsonRes({ ok: false, error: "Empty message" }, 400);
          room.messages = [...(room.messages || []).slice(-79), msg];
          const saved = await this._putRoom(room);
          return jsonRes({ ok: true, room: this._hydrateRoom(saved) });
        }

        if (action === "gift") {
          room.latestEvent = {
            type: "gift",
            id: `gift_${Date.now()}`,
            senderUid: String(body.senderUid || ""),
            senderName: String(body.senderName || ""),
            recipientName: String(body.recipientName || ""),
            giftId: String(body.giftId || ""),
            giftName: String(body.giftName || ""),
            mediaUrl: body.mediaUrl || null,
            mediaType: body.mediaType || "image",
            price: Number(body.price || 0),
            ts: Date.now(),
          };
          room.messages = [
            ...(room.messages || []).slice(-79),
            {
              id: `gmsg_${Date.now()}`,
              senderUid: String(body.senderUid || ""),
              senderName: String(body.senderName || ""),
              text: `ne ${body.recipientName || "host"} ko ${body.giftName || "Gift"} bheja`,
              isSystem: false,
              ts: Date.now(),
            },
          ];
          const saved = await this._putRoom(room);
          return jsonRes({ ok: true, room: this._hydrateRoom(saved) });
        }

        if (action === "wallpaper" || action === "settings") {
          if (body.themeIndex !== undefined) room.themeIndex = Number(body.themeIndex);
          if (body.wallpaperUrl !== undefined) room.wallpaperUrl = body.wallpaperUrl || null;
          if (body.wallpaperMediaType !== undefined) {
            room.wallpaperMediaType = body.wallpaperMediaType || null;
          }
          if (body.title !== undefined) room.title = String(body.title);
          if (body.announcement !== undefined) room.announcement = String(body.announcement);
          if (body.photoUrl !== undefined) room.photoUrl = body.photoUrl || null;
          const saved = await this._putRoom(room);
          return jsonRes({ ok: true, room: this._hydrateRoom(saved) });
        }

        if (action === "music") {
          room.music = {
            title: String(body.title || ""),
            isPlaying: Boolean(body.isPlaying),
            djUid: String(body.djUid || ""),
            djName: String(body.djName || ""),
            positionMs: Number(body.positionMs || 0),
            durationMs: Number(body.durationMs || 0),
            updatedAt: Date.now(),
          };
          const saved = await this._putRoom(room);
          return jsonRes({ ok: true, room: this._hydrateRoom(saved) });
        }
      }
    }

    if (path === "/moments" && request.method === "GET") {
      const rows = this.ctx.storage.sql
        .exec("SELECT data FROM moments ORDER BY created_at DESC LIMIT 60")
        .toArray();
      return jsonRes({ ok: true, moments: rows.map((r) => JSON.parse(r.data)) });
    }

    if (path === "/moments" && request.method === "POST") {
      const body = await request.json();
      const id = String(body.id || `mom_${Date.now()}`);
      const m = {
        id,
        authorUid: String(body.authorUid || ""),
        authorName: String(body.authorName || "User"),
        authorPhotoUrl: body.authorPhotoUrl || null,
        authorFrameId: body.authorFrameId || null,
        caption: String(body.caption || ""),
        mediaUrl: body.mediaUrl || null,
        mediaType: body.mediaType || "image",
        likedUids: [],
        createdAt: Date.now(),
      };
      this.ctx.storage.sql.exec(
        "INSERT OR REPLACE INTO moments (id, data, created_at) VALUES (?, ?, ?)",
        id,
        JSON.stringify(m),
        m.createdAt
      );
      return jsonRes({ ok: true, moment: m });
    }

    if (path.startsWith("/moments/") && path.endsWith("/like") && request.method === "POST") {
      const id = decodeURIComponent(path.split("/")[2] || "");
      const body = await request.json();
      const uid = String(body.uid || "");
      const rows = this.ctx.storage.sql
        .exec("SELECT data FROM moments WHERE id = ?", id)
        .toArray();
      if (!rows.length) return jsonRes({ ok: false, error: "Not found" }, 404);
      const m = JSON.parse(rows[0].data);
      const set = new Set(m.likedUids || []);
      if (set.has(uid)) set.delete(uid);
      else set.add(uid);
      m.likedUids = Array.from(set);
      this.ctx.storage.sql.exec(
        "UPDATE moments SET data = ? WHERE id = ?",
        JSON.stringify(m),
        id
      );
      return jsonRes({ ok: true, moment: m });
    }

    if (path === "/dms" && request.method === "GET") {
      const uid = url.searchParams.get("uid") || "";
      const rows = this.ctx.storage.sql.exec("SELECT pair_key, data FROM dms").toArray();
      const threads = rows
        .map((r) => JSON.parse(r.data))
        .filter((t) => Array.isArray(t.participants) && t.participants.includes(uid))
        .sort((a, b) => (b.updatedAt || 0) - (a.updatedAt || 0));
      return jsonRes({ ok: true, threads });
    }

    if (path === "/dms" && request.method === "POST") {
      const body = await request.json();
      const fromUid = String(body.fromUid || "");
      const toUid = String(body.toUid || "");
      if (!fromUid || !toUid) return jsonRes({ ok: false, error: "fromUid/toUid required" }, 400);
      const pairKey = [fromUid, toUid].sort().join("__");
      const rows = this.ctx.storage.sql
        .exec("SELECT data FROM dms WHERE pair_key = ?", pairKey)
        .toArray();
      const thread = rows.length
        ? JSON.parse(rows[0].data)
        : { pairKey, participants: [fromUid, toUid], messages: [], updatedAt: Date.now() };
      thread.messages.push({
        id: `dm_${Date.now()}`,
        fromUid,
        fromName: body.fromName || "User",
        text: String(body.text || "").trim(),
        ts: Date.now(),
      });
      thread.updatedAt = Date.now();
      this.ctx.storage.sql.exec(
        "INSERT OR REPLACE INTO dms (pair_key, data, updated_at) VALUES (?, ?, ?)",
        pairKey,
        JSON.stringify(thread),
        thread.updatedAt
      );
      return jsonRes({ ok: true, thread });
    }

    return jsonRes({ ok: false, error: "Not found" }, 404);
  }
}

// ============================================================================
// Worker Entrypoint
// ============================================================================
export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: CORS_HEADERS });
    }

    const url = new URL(request.url);
    const path = url.pathname;
    const origin = url.origin;

    if (path === "/health") {
      return jsonRes({
        ok: true,
        worker: "ora-live-worker",
        r2Bound: Boolean(env.MEDIA_BUCKET),
        durableObjectBound: Boolean(env.ORA_HUB),
        agoraTokenConfigured: Boolean(env.AGORA_APP_ID && env.AGORA_APP_CERTIFICATE),
      });
    }

    // Agora RTC AccessToken2 ("007")
    if (path === "/agora-token" && (request.method === "GET" || request.method === "POST")) {
      let channel = (url.searchParams.get("channel") || url.searchParams.get("channelName") || "").trim();
      let uidParam = url.searchParams.get("uid") || "0";
      let roleParam = (url.searchParams.get("role") || "publisher").toLowerCase();
      if (request.method === "POST") {
        try {
          const b = await request.json();
          if (b && typeof b === "object") {
            channel = String(b.channel || b.channelName || channel).trim();
            if (b.uid != null) uidParam = String(b.uid);
            if (b.role) roleParam = String(b.role).toLowerCase();
          }
        } catch {}
      }
      if (!channel) {
        return jsonRes({ ok: false, error: "channel query parameter required" }, 400);
      }
      if (!env.AGORA_APP_ID || !env.AGORA_APP_CERTIFICATE) {
        return jsonRes({ ok: false, error: "Agora secrets not configured" }, 500);
      }
      try {
        const numericUid = /^\d+$/.test(uidParam) ? Number(uidParam) : 0;
        const role = roleParam === "subscriber" ? 2 : 1;
        const { token, expiresAt } = await buildRtcToken007({
          appId: env.AGORA_APP_ID,
          appCertificate: env.AGORA_APP_CERTIFICATE,
          channelName: channel,
          uid: numericUid > 0 ? numericUid : uidParam,
          role,
        });
        return jsonRes({
          ok: true,
          appId: env.AGORA_APP_ID,
          channel,
          uid: numericUid > 0 ? numericUid : uidParam,
          role: role === 1 ? "publisher" : "subscriber",
          token,
          expiresAt,
          expireAt: expiresAt,
        });
      } catch (e) {
        return jsonRes({ ok: false, error: String(e) }, 500);
      }
    }

    // Agora Signaling RTM 2.x AccessToken2 ("007")
    if (path === "/rtm-token" && (request.method === "GET" || request.method === "POST")) {
      let userId = (url.searchParams.get("userId") || url.searchParams.get("uid") || "").trim();
      if (request.method === "POST") {
        try {
          const b = await request.json();
          if (b && typeof b === "object") {
            userId = String(b.userId || b.uid || userId).trim();
          }
        } catch {}
      }
      if (!userId || userId.length > 64) {
        return jsonRes({ ok: false, error: "Valid userId (1-64 chars) required" }, 400);
      }
      if (!env.AGORA_APP_ID || !env.AGORA_APP_CERTIFICATE) {
        return jsonRes({ ok: false, error: "Agora secrets not configured" }, 500);
      }
      try {
        const { token, expiresAt } = await buildRtmToken007({
          appId: env.AGORA_APP_ID,
          appCertificate: env.AGORA_APP_CERTIFICATE,
          userId,
        });
        return jsonRes({
          ok: true,
          appId: env.AGORA_APP_ID,
          userId,
          token,
          expiresAt,
          expireAt: expiresAt,
        });
      } catch (e) {
        return jsonRes({ ok: false, error: String(e) }, 500);
      }
    }

    // Stream media from R2 with Range support (video/audio seeking & caching)
    if (path.startsWith("/media/") && (request.method === "GET" || request.method === "HEAD")) {
      const rawKey = decodeURIComponent(path.slice("/media/".length));
      const key = sanitizeKey(rawKey);
      if (!key) return jsonRes({ ok: false, error: "Invalid key" }, 400);

      const rangeHeader = request.headers.get("Range");
      const object = await env.MEDIA_BUCKET.get(
        key,
        rangeHeader ? { range: request.headers } : undefined
      );
      if (!object) return jsonRes({ ok: false, error: "Media not found" }, 404);

      const headers = new Headers(CORS_HEADERS);
      object.writeHttpMetadata(headers);
      if (!headers.get("Content-Type")) {
        headers.set("Content-Type", detectMime(key));
      }
      headers.set("Accept-Ranges", "bytes");
      headers.set("Cache-Control", "public, max-age=3600");

      if (rangeHeader && object.range) {
        const offset = object.range.offset ?? 0;
        const len = object.range.length ?? object.size - offset;
        headers.set("Content-Range", `bytes ${offset}-${offset + len - 1}/${object.size}`);
        headers.set("Content-Length", String(len));
        return new Response(request.method === "HEAD" ? null : object.body, {
          status: 206,
          headers,
        });
      }

      headers.set("Content-Length", String(object.size));
      return new Response(request.method === "HEAD" ? null : object.body, {
        status: 200,
        headers,
      });
    }

    // Clean HTTPS origin page for in-app YouTube IFrame playback (fixes YouTube embed Error 152-4 / 153)
    if (path === "/yt-embed" && (request.method === "GET" || request.method === "HEAD")) {
      const vid = String(url.searchParams.get("v") || "").trim();
      if (!/^[a-zA-Z0-9_-]{11}$/.test(vid)) {
        return jsonRes({ ok: false, error: "Invalid YouTube video ID" }, 400);
      }
      const safeOrigin = encodeURIComponent(origin);
      const html = `<!DOCTYPE html>
<html>
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
  <meta name="referrer" content="strict-origin-when-cross-origin">
  <style>
    html,body { margin:0; padding:0; width:100%; height:100%; overflow:hidden; background:#000; }
    #yt-player, iframe { position:absolute; top:0; left:0; width:100%; height:100%; border:0; }
  </style>
</head>
<body>
  <div id="yt-player"></div>
  <script src="https://www.youtube.com/iframe_api"></script>
  <script>
    function onYouTubeIframeAPIReady() {
      new YT.Player('yt-player', {
        videoId: '${vid}',
        playerVars: {
          autoplay: 1,
          playsinline: 1,
          rel: 0,
          modestbranding: 1,
          iv_load_policy: 3,
          fs: 0,
          controls: 1,
          origin: '${origin}'
        },
        events: {
          onReady: function(e) { try { e.target.playVideo(); } catch (_) {} },
          onError: function(e) { console.log('ORALIVE_YT_ERR:' + e.data); }
        }
      });
    }
    setTimeout(function() {
      var frame = document.querySelector('iframe');
      if (!frame) console.log('ORALIVE_YT_ERR:no_iframe');
    }, 5000);
  </script>
</body>
</html>`;
      return new Response(request.method === "HEAD" ? null : html, {
        status: 200,
        headers: {
          "Content-Type": "text/html; charset=utf-8",
          "Referrer-Policy": "strict-origin-when-cross-origin",
          "Cache-Control": "public, max-age=300",
          ...CORS_HEADERS,
        },
      });
    }

    // Room Wallpapers endpoint (R2 wallpapers/ folder only)
    if (path === "/wallpapers" && (request.method === "GET" || request.method === "HEAD")) {
      const items = await scanCatalog(env, origin, { includeHidden: false });
      const wallpapers = items.filter((it) => it.category === "wallpaper");
      return jsonRes({ ok: true, count: wallpapers.length, wallpapers });
    }

    // Room Profile Emojis endpoint (R2 emojis/ or emoji/ folder)
    if (path === "/emojis" && (request.method === "GET" || request.method === "HEAD")) {
      const items = await scanCatalog(env, origin, { includeHidden: false });
      const emojis = items.filter((it) => it.category === "emoji");
      return jsonRes({ ok: true, count: emojis.length, emojis });
    }

    // Wealth Level assets endpoint (R2 level/level icon/ and level/entry show/)
    if (path === "/levels" && (request.method === "GET" || request.method === "HEAD")) {
      const items = await scanCatalog(env, origin, { includeHidden: false });
      const levelIcons = items.filter((it) => it.category === "level_icon");
      const entryShows = items.filter((it) => it.category === "level_entry_show");
      return jsonRes({ ok: true, levelIcons, entryShows });
    }

    // Dynamic App Icons endpoint (R2 app icon/ folder)
    if (path === "/app-icons" && (request.method === "GET" || request.method === "HEAD")) {
      const items = await scanCatalog(env, origin, { includeHidden: false });
      const icons = items.filter((it) => it.category === "app_icon");
      return jsonRes({ ok: true, count: icons.length, icons });
    }

    // VIP tier assets endpoint (R2 vip/{vip title, frame, chat bubble, entry show, gift animation, profile card}/)
    if (path === "/vip" && (request.method === "GET" || request.method === "HEAD")) {
      const items = await scanCatalog(env, origin, { includeHidden: false });
      return jsonRes({
        ok: true,
        vipTitles: items.filter((it) => it.category === "vip_title"),
        frames: items.filter((it) => it.category === "vip_frame"),
        chatBubbles: items.filter((it) => it.category === "vip_bubble"),
        entryShows: items.filter((it) => it.category === "vip_entry_show"),
        giftAnimations: items.filter((it) => it.category === "vip_gift_animation"),
        profileCards: items.filter((it) => it.category === "vip_profile_card"),
      });
    }

    // Dynamic R2 asset catalog (frames, entries, chat-bubbles, gifts, wallpapers, vip-badges, emojis + hidden items)
    if (path === "/catalog" && request.method === "GET") {
      const includeHidden = url.searchParams.get("includeHidden") === "1";
      const unlockRaw = url.searchParams.get("unlockIds") || "";
      const unlockIds = new Set(
        unlockRaw
          .split(",")
          .map((s) => s.trim())
          .filter(Boolean)
      );
      const all = await scanCatalog(env, origin, { includeHidden: true, unlockIds });
      const publicItems = all.filter((it) => !it.hidden && it.category !== "emoji");
      const hiddenItems = all.filter((it) => it.hidden);
      const itemsOut = includeHidden ? all : publicItems;
      return jsonRes({ ok: true, items: itemsOut, hiddenItems });
    }

    // Upload media to R2 (users/<uid>/profile/*, users/<uid>/rooms/*, moments/*)
    if (path === "/upload" && (request.method === "POST" || request.method === "PUT")) {
      let key = sanitizeKey(url.searchParams.get("key") || "");
      let bytes = null;
      let contentType = request.headers.get("Content-Type") || "";

      if (contentType.includes("application/json")) {
        const body = await request.json();
        key = sanitizeKey(body.key || key);
        contentType = body.contentType || detectMime(key);
        const rawB64 = String(body.base64 || "").split(",").pop();
        const binStr = atob(rawB64);
        bytes = new Uint8Array(binStr.length);
        for (let i = 0; i < binStr.length; i++) bytes[i] = binStr.charCodeAt(i);
      } else if (contentType.includes("multipart/form-data")) {
        const form = await request.formData();
        key = sanitizeKey(form.get("key") || form.get("name") || key);
        const file = form.get("file");
        if (!file || typeof file === "string") {
          return jsonRes({ ok: false, error: "file required" }, 400);
        }
        contentType = file.type || detectMime(key);
        bytes = await file.arrayBuffer();
      } else {
        contentType = contentType || detectMime(key);
        bytes = await request.arrayBuffer();
      }

      if (!key || !bytes) {
        return jsonRes({ ok: false, error: "key and file data required" }, 400);
      }
      const allowedRoot =
        key.startsWith("users/") ||
        key.startsWith("moments/") ||
        key.startsWith("rooms/") ||
        key.startsWith("family/");
      if (!allowedRoot) {
        return jsonRes(
          { ok: false, error: "Uploads only allowed in users/, rooms/, moments/, family/" },
          403
        );
      }

      await env.MEDIA_BUCKET.put(key, bytes, {
        httpMetadata: { contentType },
      });
      return jsonRes({
        ok: true,
        key,
        url: `${origin}/media/${encodeMediaKey(key)}`,
      });
    }

    // Forward realtime state & WebSocket to global OraLiveHub Durable Object
    const stubId = env.ORA_HUB.idFromName("global-ora-live-v1");
    const stub = env.ORA_HUB.get(stubId);
    return stub.fetch(request);
  },
};
