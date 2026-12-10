import path from "node:path";
import { fileURLToPath } from "node:url";
import request from "supertest";
import { describe, expect, it } from "vitest";
import { createApp } from "../src/app.js";
import { configFromEnv } from "../src/config.js";
import { FixtureSource } from "../src/sources/FixtureSource.js";

const fixturePath = path.join(
  path.dirname(fileURLToPath(import.meta.url)),
  "../data/products.json",
);

describe("rate limit", () => {
  it("returns 429 after the configured limit", async () => {
    const app = createApp({
      config: {
        ...configFromEnv({}),
        rateLimitMax: 2,
        rateLimitWindowMs: 60_000,
      },
      products: new FixtureSource(fixturePath),
      mail: { async send() {} },
    });
    const first = await request(app).get("/api/products/featured");
    const second = await request(app).get("/api/products/featured");
    const third = await request(app).get("/api/products/featured");
    expect(first.status).toBe(200);
    expect(second.status).toBe(200);
    expect(third.status).toBe(429);
  });

  it("does not count the health check against the router limit", async () => {
    const app = createApp({
      config: {
        ...configFromEnv({}),
        rateLimitMax: 1,
        rateLimitWindowMs: 60_000,
      },
      products: new FixtureSource(fixturePath),
      mail: { async send() {} },
    });
    expect((await request(app).get("/health")).status).toBe(200);
    expect((await request(app).get("/api/products/featured")).status).toBe(200);
    expect((await request(app).get("/api/products/featured")).status).toBe(429);
  });
});
