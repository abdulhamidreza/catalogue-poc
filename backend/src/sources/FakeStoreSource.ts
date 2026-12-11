import type { Product } from "../types.js";
import type { ProductSource } from "./ProductSource.js";

export class FakeStoreSource implements ProductSource {
  readonly name = "live" as const;

  constructor(
    private readonly baseUrl: string,
    private readonly fetchImpl: typeof fetch = fetch,
  ) {}

  async listProducts(): Promise<Product[]> {
    const response = await this.fetchImpl(`${this.baseUrl.replace(/\/$/, "")}/products`, {
      signal: AbortSignal.timeout(5_000),
    });
    if (!response.ok) {
      throw new Error(`Fake Store responded ${response.status}`);
    }
    const body: unknown = await response.json();
    if (!Array.isArray(body) || body.length === 0) {
      throw new Error("Fake Store returned no products");
    }
    return body.map(parseProduct);
  }
}

function parseProduct(value: unknown): Product {
  if (typeof value !== "object" || value === null) {
    throw new Error("Product was not an object");
  }
  const record = value as Record<string, unknown>;
  const rating = record.rating as Record<string, unknown> | undefined;
  const id = Number(record.id);
  if (!Number.isInteger(id)) {
    throw new Error("Product id was missing");
  }
  return {
    id,
    title: String(record.title ?? ""),
    price: Number(record.price ?? 0),
    description: String(record.description ?? ""),
    category: String(record.category ?? ""),
    image: String(record.image ?? ""),
    rating: {
      rate: Number(rating?.rate ?? 0),
      count: Number(rating?.count ?? 0),
    },
  };
}
