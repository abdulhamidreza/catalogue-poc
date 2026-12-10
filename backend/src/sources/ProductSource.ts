import type { Product, ProductSourceName } from "../types.js";

export interface ProductSource {
  readonly name: ProductSourceName;
  listProducts(): Promise<Product[]>;
}
