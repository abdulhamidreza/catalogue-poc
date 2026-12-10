import { describe, expect, it } from "vitest";
import { fetchableUrl, ImageCache } from "../src/images/ImageCache.js";

function countingFetch(respond: () => Promise<Response>) {
  const calls: RequestInit[] = [];
  const fetchImage = (async (_url: string, init?: RequestInit) => {
    calls.push(init ?? {});
    return respond();
  }) as typeof fetch;
  return { fetchImage, calls };
}

const jpeg = () =>
  Promise.resolve(new Response(new Uint8Array([1, 2, 3]), { status: 200, headers: { "content-type": "image/jpeg" } }));

describe("image cache", () => {
  it("fetches an image once and serves later requests from memory", async () => {
    const { fetchImage, calls } = countingFetch(jpeg);
    const cache = new ImageCache(fetchImage);
    const [first, second] = await Promise.all([cache.get("https://img/1"), cache.get("https://img/1")]);
    const third = await cache.get("https://img/1");
    expect(calls).toHaveLength(1);
    expect(first?.type).toBe("image/jpeg");
    expect(second).toBe(first);
    expect(third).toBe(first);
    expect(new Headers(calls[0]?.headers).get("user-agent")).toContain("Mozilla");
  });

  it("encodes plus signs in Fake Store image paths", () => {
    expect(fetchableUrl("https://fakestoreapi.com/img/71kWymZ+c+L._AC_SX679_t.png")).toBe(
      "https://fakestoreapi.com/img/71kWymZ%2Bc%2BL._AC_SX679_t.png",
    );
  });

  it("backs off after a failure and retries once the back-off has passed", async () => {
    let clock = 0;
    let fail = true;
    const { fetchImage, calls } = countingFetch(() => (fail ? Promise.reject(new Error("slow host")) : jpeg()));
    const cache = new ImageCache(fetchImage, 20_000, 60_000, 200, () => clock);
    expect(await cache.get("https://img/2")).toBeNull();
    expect(await cache.get("https://img/2")).toBeNull();
    expect(calls).toHaveLength(1);
    clock = 61_000;
    fail = false;
    expect(await cache.get("https://img/2")).not.toBeNull();
    expect(calls).toHaveLength(2);
  });
});
