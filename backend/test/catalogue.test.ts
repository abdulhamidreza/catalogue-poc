import path from "node:path";
import { fileURLToPath } from "node:url";
import request from "supertest";
import { describe, expect, it } from "vitest";
import { createApp } from "../src/app.js";
import { configFromEnv } from "../src/config.js";
import { categoryView, featuredProducts, searchProducts } from "../src/catalogue/catalogueService.js";
import { FakeStoreSource } from "../src/sources/FakeStoreSource.js";
import { FixtureSource } from "../src/sources/FixtureSource.js";
import { ResilientProductSource } from "../src/sources/ResilientProductSource.js";
import type { MailSender } from "../src/enquiry/MailSender.js";
import type { Product } from "../src/types.js";

const fixturePath = path.join(
  path.dirname(fileURLToPath(import.meta.url)),
  "../data/products.json",
);

const featuredIds = [11, 12, 3, 18, 5];

function testConfig(overrides: Partial<ReturnType<typeof configFromEnv>> = {}) {
  return {
    ...configFromEnv({ FEATURED_PRODUCT_IDS: featuredIds.join(",") }),
    ...overrides,
  };
}

function recordingMail(): MailSender & { sent: number } {
  const recorder = {
    sent: 0,
    async send() {
      recorder.sent += 1;
    },
  };
  return recorder;
}

describe("catalogue", () => {
  it("returns the five chosen products in configured order from the fixture", async () => {
    const live = {
      name: "live" as const,
      listProducts: async (): Promise<Product[]> => {
        throw new Error("offline");
      },
    };
    const source = new ResilientProductSource(live, new FixtureSource(fixturePath));
    const products = await source.listProducts();
    expect(source.name).toBe("fixture");
    const featured = featuredProducts(products, featuredIds);
    expect(featured.map((product) => product.id)).toEqual(featuredIds);

    const response = await request(
      createApp({ config: testConfig(), products: source, mail: recordingMail() }),
    ).get("/api/products/featured");
    expect(response.status).toBe(200);
    expect(response.body.source).toBe("fixture");
    expect(response.body.products.map((product: Product) => product.id)).toEqual(featuredIds);
    expect(response.body.products[0].image).toBe("/api/products/11/image");
  });

  it("splits a category into top rated and additional", async () => {
    const products = await new FixtureSource(fixturePath).listProducts();
    const view = categoryView(products, "electronics");
    expect(view).not.toBeNull();
    expect(view!.topRated.length).toBeLessThanOrEqual(3);
    expect(view!.topRated.map((product) => product.id)).toEqual([11, 12, 9]);
    expect(view!.additional.map((product) => product.id)).toContain(10);
    for (const product of [...view!.topRated, ...view!.additional]) {
      expect(product.category).toBe("electronics");
    }
    const lowestTop = Math.min(...view!.topRated.map((product) => product.rating.rate));
    const highestAdditional = Math.max(...view!.additional.map((product) => product.rating.rate));
    expect(lowestTop).toBeGreaterThanOrEqual(highestAdditional);

    const response = await request(
      createApp({
        config: testConfig(),
        products: new FixtureSource(fixturePath),
        mail: recordingMail(),
      }),
    ).get("/api/categories/electronics/products");
    expect(response.status).toBe(200);
    expect(response.body.topRated).toHaveLength(3);
    expect(response.body.additional.length).toBeGreaterThan(0);
  });

  it("matches search text without case and rejects an empty term", async () => {
    const products = await new FixtureSource(fixturePath).listProducts();
    expect(searchProducts(products, "BACKPACK").map((product) => product.id)).toEqual([1]);
    const app = createApp({
      config: testConfig(),
      products: new FixtureSource(fixturePath),
      mail: recordingMail(),
    });
    const found = await request(app).get("/api/products/search").query({ q: "Playstation" });
    expect(found.status).toBe(200);
    expect(found.body.products.map((product: Product) => product.id)).toEqual([12]);
    const empty = await request(app).get("/api/products/search").query({ q: " " });
    expect(empty.status).toBe(400);
  });

  it("returns one product and 404 for an unknown id", async () => {
    const app = createApp({
      config: testConfig(),
      products: new FixtureSource(fixturePath),
      mail: recordingMail(),
    });
    const found = await request(app).get("/api/products/3");
    expect(found.status).toBe(200);
    expect(found.body.product.title).toContain("Jacket");
    const missing = await request(app).get("/api/products/999");
    expect(missing.status).toBe(404);
  });

  it("parses a live Fake Store payload", async () => {
    const source = new FakeStoreSource("https://fakestoreapi.com", async () => {
      return new Response(JSON.stringify([{ id: 3, title: "Jacket", price: 1, description: "Warm", category: "men's clothing", image: "http://img", rating: { rate: 4.7, count: 2 } }]), { status: 200 });
    });
    const products = await source.listProducts();
    expect(products[0]?.id).toBe(3);
  });
});
